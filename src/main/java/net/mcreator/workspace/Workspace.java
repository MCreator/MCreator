/*
 * MCreator (https://mcreator.net/)
 * Copyright (C) 2020 Pylo and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package net.mcreator.workspace;

import com.google.common.annotations.VisibleForTesting;
import com.google.gson.*;
import net.mcreator.Launcher;
import net.mcreator.element.ModElementType;
import net.mcreator.generator.*;
import net.mcreator.generator.io.GradleTrackingFileIO;
import net.mcreator.generator.setup.WorkspaceGeneratorSetup;
import net.mcreator.gradle.GradleCacheImportFailedException;
import net.mcreator.io.FileIO;
import net.mcreator.ui.component.util.ThreadUtil;
import net.mcreator.ui.dialogs.workspace.GeneratorSelector;
import net.mcreator.ui.dialogs.workspace.WorkspaceDialogs;
import net.mcreator.ui.init.L10N;
import net.mcreator.workspace.elements.*;
import net.mcreator.workspace.localhistory.HistoryManager;
import net.mcreator.workspace.misc.CreativeTabsOrder;
import net.mcreator.workspace.misc.WorkspaceInfo;
import net.mcreator.workspace.resources.ModelManager;
import net.mcreator.workspace.settings.WorkspaceSettings;
import net.mcreator.workspace.settings.user.WorkspaceUserSettings;
import net.mcreator.workspace.settings.user.WorkspaceUserSettingsManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.swing.*;
import java.awt.*;
import java.io.Closeable;
import java.io.File;
import java.io.FileNotFoundException;
import java.lang.reflect.Type;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

public class Workspace implements Closeable, IGeneratorProvider {

	private static final Logger LOG = LogManager.getLogger("Workspace");

	private ModElementList mod_elements = new ModElementList();
	private LinkedHashSet<VariableElement> variable_elements = new LinkedHashSet<>(0);
	private LinkedHashSet<MCSoundElement<?>> sound_elements = new LinkedHashSet<>(0);
	private LinkedHashMap<TagElement, ArrayList<TagElement.Entry>> tag_elements = new LinkedHashMap<>();
	private CreativeTabsOrder tab_element_order = new CreativeTabsOrder();
	private LinkedHashMap<String, LinkedHashMap<String, String>> language_map = new LinkedHashMap<>() {{
		put("en_us", new LinkedHashMap<>());
	}};

	@Nullable private LinkedHashMap<String, Object> metadata = null;

	protected FolderElement foldersRoot = FolderElement.ROOT;

	private WorkspaceSettings workspaceSettings;
	private long mcreatorVersion;

	// transient fields
	private transient boolean changed = false;
	protected transient WorkspaceFileManager fileManager;
	private transient WorkspaceUserSettingsManager userSettingsManager;
	private transient HistoryManager historyManager;
	protected transient Generator generator;
	private transient boolean regenerateRequired = false;
	private transient boolean failingGradleDependencies = false;

	@Nonnull private final transient WorkspaceInfo workspaceInfo;

	protected Workspace(WorkspaceSettings workspaceSettings) {
		this();
		this.workspaceSettings = workspaceSettings;
	}

	private Workspace() {
		this.workspaceInfo = new WorkspaceInfo(this);
	}

	@Override public WorkspaceSettings getWorkspaceSettings() {
		return workspaceSettings;
	}

	public void setWorkspaceSettings(WorkspaceSettings workspaceSettings) {
		this.workspaceSettings = workspaceSettings;
		markDirty();
	}

	/**
	 * @return UNMODIFIABLE! collection of mod elements
	 */
	public Collection<ModElement> getModElements() {
		return List.copyOf(mod_elements);
	}

	/**
	 * @return UNMODIFIABLE! collection of variable elements
	 */
	public Collection<VariableElement> getVariableElements() {
		return Collections.unmodifiableSet(variable_elements);
	}

	/**
	 * @return UNMODIFIABLE! collection of sound elements
	 */
	public Collection<MCSoundElement<?>> getSoundElements() {
		return Collections.unmodifiableSet(sound_elements);
	}

	public CreativeTabsOrder getCreativeTabsOrder() {
		return tab_element_order;
	}

	public Map<TagElement, ArrayList<TagElement.Entry>> getTagElements() {
		return tag_elements;
	}

	public Map<String, LinkedHashMap<String, String>> getLanguageMap() {
		return language_map;
	}

	public FolderElement getFoldersRoot() {
		return foldersRoot;
	}

	@Override @Nonnull public WorkspaceInfo getWorkspaceInfo() {
		return workspaceInfo;
	}

	public boolean containsModElement(String elementName) {
		return mod_elements.containsName(elementName);
	}

	public boolean containsType(ModElementType<?> type) {
		return mod_elements.containsType(type);
	}

	@Nullable public ModElement getModElementByName(String elementName) {
		return mod_elements.getByName(elementName);
	}

	public Collection<ModElement> getModElementsByType(ModElementType<?> type) {
		return mod_elements.getByType(type);
	}

	@Nullable public VariableElement getVariableElementByName(String elementName) {
		for (VariableElement element : variable_elements) {
			if (element.getName().equals(elementName))
				return element;
		}
		return null;
	}

	public void resetModElementCompilesStatus() {
		for (ModElement el : mod_elements) {
			el.setCompiles(true);
		}
		markDirty();
	}

	public void addLanguage(String language, LinkedHashMap<String, String> data) {
		language_map.putIfAbsent(language, new LinkedHashMap<>(data)); // deep copy
		historyManager.checkpoint("language_added", language);
		markDirty();
	}

	public void updateLanguage(String language, LinkedHashMap<String, String> data) {
		language_map.put(language, data);
		markDirty();
	}

	public void setLocalization(String key, String value) {
		// we always update default localization
		language_map.get("en_us").put(key, value);

		// add localization to others if existing if there is not existing definition present
		for (Map.Entry<String, LinkedHashMap<String, String>> entry : language_map.entrySet())
			entry.getValue().putIfAbsent(key, value);
		markDirty();
	}

	public void removeLocalizationEntryByKey(String key) {
		for (Map.Entry<String, LinkedHashMap<String, String>> entry : language_map.entrySet())
			entry.getValue().remove(key);

		markDirty();
	}

	public void removeLocalizationLanguage(String language) {
		if (language.equals("en_us"))
			return;
		language_map.remove(language);
		markDirty();
	}

	public void addModElement(ModElement element) {
		if (!mod_elements.contains(element)) { // only add this mod element if it is not already added
			element.reinit(this); // if it is new element, it now probably has icons so we reinit modicons
			mod_elements.add(element);
			markDirty();
		} else {
			LOG.warn("Trying to add existing mod element: {} of type {}", element.getName(), element.getTypeString());
		}
	}

	public void addVariableElement(VariableElement element) {
		if (!variable_elements.contains(element)) {
			variable_elements.add(element);

			markDirty();
		} else {
			LOG.warn("Trying to add existing variable element: {}", element.getName());
		}
	}

	public void addTagElement(TagElement element) {
		if (!tag_elements.containsKey(element)) {
			tag_elements.put(element, new ArrayList<>());
			markDirty();
		} else {
			LOG.warn("Trying to add existing tag element: {}", element.getName());
		}
	}

	public void addSoundElement(MCSoundElement<?> element) {
		if (!sound_elements.contains(element)) {
			sound_elements.add(element);
			markDirty();
		} else {
			LOG.warn("Trying to add existing sound element: {}", element.getName());
		}
	}

	public void removeModElement(ModElement element) {
		// first, we delete all associated files, in case generator later fails to do so
		element.getAssociatedFiles().forEach(f -> GradleTrackingFileIO.deleteFile(this, f));

		if (!mod_elements.contains(element)) // skip if it is not present on the list already
			return;

		fileManager.getModElementManager().removeModElement(element);

		// finally remove element form the list
		mod_elements.remove(element);

		markDirty();
	}

	public void removeVariableElement(VariableElement element) {
		variable_elements.remove(element);
		markDirty();
	}

	public void removeTagElement(TagElement element) {
		tag_elements.remove(element);

		File tagFile = TagsUtils.getTagFileFor(this, element);
		if (tagFile != null) {
			GradleTrackingFileIO.deleteFile(this, tagFile);
		}

		markDirty();
	}

	public void removeSoundElement(MCSoundElement<?> element) {
		element.getFiles().forEach(file -> GradleTrackingFileIO.deleteFile(this,
				new File(fileManager.getFolderManager().getSoundsDir(), file + ".ogg")));
		sound_elements.remove(element);
		markDirty();
	}

	public void putMetadata(String key, @Nullable Object data) {
		if (metadata == null)
			metadata = new LinkedHashMap<>();
		metadata.put(key, data);
	}

	@Nullable public Object getMetadata(String key) {
		if (metadata == null)
			return null;
		return metadata.get(key);
	}

	public void setMCreatorVersion(long mcreatorVersion) {
		this.mcreatorVersion = mcreatorVersion;
		markDirty();
	}

	public long getMCreatorVersion() {
		return mcreatorVersion;
	}

	@Override public WorkspaceFileManager getFileManager() {
		return fileManager;
	}

	@Override public WorkspaceFolderManager getFolderManager() {
		return fileManager.getFolderManager();
	}

	@Override public HistoryManager getHistoryManager() {
		return historyManager;
	}

	@Override public WorkspaceUserSettings getWorkspaceUserSettings() {
		return userSettingsManager.getUserSettings();
	}

	@Override public Generator getGenerator() {
		return generator;
	}

	@Override public ModElementManager getModElementManager() {
		return fileManager.getModElementManager();
	}

	public ModelManager getModelManager() {
		return fileManager.getModelManager();
	}

	private transient volatile boolean isClosing = false;

	@Override public void close() {
		if (!isClosing) {
			isClosing = true;

			LOG.info("Closing workspace");

			generator.close();
			fileManager.close();
			userSettingsManager.close();
			historyManager.close();
		}
	}

	public boolean isClosing() {
		return isClosing;
	}

	@Override public boolean equals(Object o) {
		if (this == o)
			return true;

		if (o instanceof Workspace other) {
			try {
				return getWorkspaceFolder().getCanonicalPath().equals(other.getWorkspaceFolder().getCanonicalPath());
			} catch (Exception ignored) {
				return getWorkspaceFolder().getAbsolutePath().equals(other.getWorkspaceFolder().getAbsolutePath());
			}
		}

		return false;
	}

	@Override public int hashCode() {
		try {
			return getWorkspaceFolder().getCanonicalPath().hashCode();
		} catch (Exception ignored) {
			return getWorkspaceFolder().getAbsolutePath().hashCode();
		}
	}

	@Override public String toString() {
		return workspaceSettings.getModID();
	}

	public void markDirty() {
		changed = true;
	}

	void markClean() {
		changed = false;
	}

	boolean isDirty() {
		return changed;
	}

	/**
	 * @apiNote This method performs sensitive operations on this workspace. Avoid using it!
	 */
	public void reloadModElements() {
		// While reiniting, list may change due to converters, so we need to copy it
		for (ModElement modElement : this.getModElements()) {
			modElement.reinit(this);
		}
	}

	/**
	 * @apiNote This method performs sensitive operations on this workspace. Avoid using it!
	 */
	public void reloadFolderStructure() {
		this.foldersRoot.updateStructure();

		Set<String> validPaths = foldersRoot.getRecursiveFolderChildren().stream().map(FolderElement::getPath)
				.collect(Collectors.toSet());

		for (ModElement modElement : mod_elements) {
			if (modElement.getFolderPath() != null && !modElement.getFolderPath()
					.equals(FolderElement.ROOT.getName())) {
				if (!validPaths.contains(modElement.getFolderPath())) {
					LOG.warn("Mod element: {} has invalid path: {}", modElement.getName(), modElement.getFolderPath());
					// reset orphaned elements to root
					modElement.setParentFolder(null);
				}
			}
		}
	}

	public void switchGenerator(String generatorName) {
		this.getWorkspaceSettings().setCurrentGenerator(generatorName);

		this.generator.close();
		this.generator = new Generator(this); // reload generator

		// mod element caches can depend on the generator, so we invalidate them
		this.getModElements().forEach(ModElement::invalidateCache);
	}

	public void bindToNewWorkspaceFile(File newWorkspaceFile) {
		File currentWorkspaceFile = this.getFileManager().getWorkspaceFile();
		this.fileManager.close(); // first close current workspace file
		this.fileManager = null; // reset reference
		currentWorkspaceFile.delete(); // delete old workspace file
		this.fileManager = new WorkspaceFileManager(newWorkspaceFile,
				this); // new file manager instance for the new file
		this.userSettingsManager = new WorkspaceUserSettingsManager(this, this.getFolderManager());
	}

	public void resetLocalHistory() {
		this.historyManager.close();
		FileIO.deleteDir(HistoryManager.getLocalHistoryRoot(this.getWorkspaceFolder()));
		this.historyManager = new HistoryManager(this);
	}

	public void markFailingGradleDependencies() {
		this.failingGradleDependencies = true;
		LOG.error("Detected failing Gradle dependencies. Will try to recover on next build.");
	}

	public boolean checkFailingGradleDependenciesAndClear() {
		boolean retval = failingGradleDependencies;
		if (retval)
			LOG.warn("Reported failing Gradle dependencies in the workspace");

		this.failingGradleDependencies = false;
		return retval;
	}

	@Override public @Nonnull Workspace getWorkspace() {
		return this;
	}

	public static Workspace readFromFS(File workspaceFile, @Nullable Window ui)
			throws UnsupportedGeneratorException, CorruptedWorkspaceFileException, FileNotFoundException,
			MissingGeneratorFeaturesException {
		if (workspaceFile.isFile()) {
			String workspace_string = FileIO.readFileToString(workspaceFile);
			Workspace retval;
			try {
				retval = WorkspaceFileManager.gson.fromJson(workspace_string, Workspace.class);
				retval.fileManager = new WorkspaceFileManager(workspaceFile, retval);
				retval.userSettingsManager = new WorkspaceUserSettingsManager(retval, retval.getFolderManager());
				retval.historyManager = new HistoryManager(retval);
			} catch (Exception e) {
				throw new CorruptedWorkspaceFileException(e);
			}

			retval.getWorkspaceSettings().setWorkspace(retval);

			if (Generator.GENERATOR_CACHE.get(retval.getWorkspaceSettings().getCurrentGenerator()) == null) {
				if (ui == null) {
					throw new UnsupportedGeneratorException(retval.getWorkspaceSettings().getCurrentGenerator());
				} else {
					String currentGenerator = retval.getWorkspaceSettings().getCurrentGenerator();
					GeneratorFlavor currentFlavor = GeneratorFlavor.valueOf(
							currentGenerator.split("-")[0].toUpperCase(Locale.ENGLISH));

					AtomicReference<GeneratorConfiguration> generatorConfiguration = new AtomicReference<>();
					ThreadUtil.runOnSwingThreadAndWait(() -> {
						JOptionPane.showMessageDialog(ui,
								L10N.t("dialog.workspace.unknown_generator_message", currentGenerator),
								L10N.t("dialog.workspace.unknown_generator_title"), JOptionPane.WARNING_MESSAGE);

						// If the current generator is forge, we can offer NeoForge as well
						GeneratorFlavor[] options = new GeneratorFlavor[] { currentFlavor };
						if (currentFlavor == GeneratorFlavor.FORGE)
							options = new GeneratorFlavor[] { currentFlavor, GeneratorFlavor.NEOFORGE };

						GeneratorConfiguration recommendedGenerator = GeneratorConfiguration.getRecommendedGeneratorForFlavor(
								Generator.GENERATOR_CACHE.values(), options);
						generatorConfiguration.set(
								GeneratorSelector.getGeneratorSelector(ui, recommendedGenerator, currentFlavor, false));
					});
					GeneratorConfiguration selectedGenerator = generatorConfiguration.get();
					if (selectedGenerator != null) {
						// Check if the workspace is compatible with the selected generator
						// and if not, exception will be thrown at this point
						WorkspaceDialogs.verifyWorkspaceForCompatibilityWithGeneratorAndPlugins(ui, retval,
								selectedGenerator);

						// Call generator cleanup for switch before new generator is set for the workspace
						WorkspaceGeneratorSetup.cleanupGeneratorForSwitchTo(retval,
								Generator.GENERATOR_CACHE.get(selectedGenerator.getGeneratorName()));

						retval.getWorkspaceSettings().setCurrentGenerator(selectedGenerator.getGeneratorName());

						retval.generator = new Generator(retval);
						retval.requireRegenerate();

						WorkspaceGeneratorSetup.requestSetup(retval);
					} else {
						throw new UnsupportedGeneratorException(currentGenerator);
					}
				}
			} else {
				retval.generator = new Generator(retval);
				try {
					retval.generator.loadOrCreateGradleCaches();
				} catch (GradleCacheImportFailedException e) {
					LOG.warn("Failed to import caches when opening a workspace", e);

					// Gradle is missing libs, rerun the setup to fix this
					WorkspaceGeneratorSetup.requestSetup(retval);
				}
			}

			// Handle corrupted mod elements
			List<ModElement> corruptedElements = new ArrayList<>();
			for (ModElement element : retval.getModElements()) {
				if (element.getName() == null || element.getTypeString() == null) {
					corruptedElements.add(element);
					// this is handled by a converter later, if there is one
				}
			}

			for (ModElement corrupted : corruptedElements) {
				retval.removeModElement(corrupted);
				LOG.warn("Detected corrupted mod element while deserializing. Element: {}", corrupted);
			}

			// Detect plugin requirements
			WorkspaceDialogs.verifyWorkspaceForCompatibilityWithGeneratorAndPlugins(ui, retval,
					retval.getGeneratorConfiguration());

			retval.reloadModElements(); // reload mod element icons and register reference to this workspace for all of them
			retval.reloadFolderStructure(); // assign parents to the folders
			LOG.info("Loaded workspace file {}", workspaceFile);
			return retval;
		} else {
			throw new FileNotFoundException();
		}
	}

	/**
	 * Unsafe version of readFromFS with supported generator type checks omitted. Only intended to be used by tests.
	 * Instead of checking for supported generator, it will force the generator specified by generatorConfiguration.
	 *
	 * @param workspaceFile          File containing the output workspace definition.
	 * @param generatorConfiguration If same as workspace, nothing is done, otherwise regenerateRequired is set to true.
	 * @return Workspace object for the given file
	 */
	@VisibleForTesting public static Workspace readFromFSUnsafe(File workspaceFile,
			GeneratorConfiguration generatorConfiguration) throws MissingGeneratorFeaturesException {
		Workspace retval = WorkspaceFileManager.gson.fromJson(FileIO.readFileToString(workspaceFile), Workspace.class);
		retval.fileManager = new WorkspaceFileManager(workspaceFile, retval);
		retval.userSettingsManager = new WorkspaceUserSettingsManager(retval, retval.getFolderManager());
		retval.historyManager = new HistoryManager(retval);

		if (Generator.GENERATOR_CACHE.get(retval.getWorkspaceSettings().getCurrentGenerator())
				!= generatorConfiguration) {
			// Call generator cleanup for switch before new generator is set for the workspace
			WorkspaceGeneratorSetup.cleanupGeneratorForSwitchTo(retval, generatorConfiguration);

			retval.getWorkspaceSettings().setCurrentGenerator(generatorConfiguration.getGeneratorName());

			retval.generator = new Generator(retval);
			retval.requireRegenerate();

			WorkspaceGeneratorSetup.requestSetup(retval);
		} else {
			retval.generator = new Generator(retval);
		}

		retval.getWorkspaceSettings().setWorkspace(retval);

		WorkspaceUtils.verifyPluginRequirements(retval, retval.getGeneratorConfiguration());

		retval.reloadModElements(); // reload mod element icons and register reference to this workspace for all of them
		retval.reloadFolderStructure(); // assign parents to the folders
		LOG.info("Loaded workspace file {}", workspaceFile);
		return retval;
	}

	public static Workspace createWorkspace(File workspaceFile, WorkspaceSettings workspaceSettings) {
		Workspace retval = new Workspace(workspaceSettings);
		workspaceFile.getParentFile().mkdirs();
		retval.setMCreatorVersion(Launcher.version.versionlong);
		retval.fileManager = new WorkspaceFileManager(workspaceFile, retval);
		retval.userSettingsManager = new WorkspaceUserSettingsManager(retval, retval.getFolderManager());
		retval.historyManager = new HistoryManager(retval);
		retval.generator = new Generator(retval);
		retval.fileManager.saveWorkspaceDirectlyAndWait();
		retval.getWorkspaceSettings().setWorkspace(retval);
		LOG.info("Created new workspace with workspace file {}, modid: {}, generator: {}", workspaceFile,
				workspaceSettings.getModID(), workspaceSettings.getCurrentGenerator());
		return retval;
	}

	public void requireRegenerate() {
		this.regenerateRequired = true;
	}

	public boolean isRegenerateRequired() {
		return regenerateRequired;
	}

	public void reloadFromFileSystem() {
		String modIDBeforeReload = this.getWorkspaceSettings().getModID();
		File workspaceFileToRead = this.getFileManager().getWorkspaceFile();
		boolean workspaceFileChanged = false;
		if (!workspaceFileToRead.isFile()) { // Workspace modid may have changed and file name is different
			workspaceFileToRead = WorkspaceUtils.getWorkspaceFileForWorkspaceFolder(this.getWorkspaceFolder());
			workspaceFileChanged = true;
		}

		// Read new workspace definition from the file
		loadStoredDataFrom(
				WorkspaceFileManager.gson.fromJson(FileIO.readFileToString(workspaceFileToRead), Workspace.class));

		// If the modid or workspace file changed, we need to bind to the new workspace file
		String modIdAfterReload = this.getWorkspaceSettings().getModID();
		if (workspaceFileChanged || !modIDBeforeReload.equals(modIdAfterReload)) {
			File correctWorkspaceFile = new File(getWorkspaceFolder(), modIdAfterReload + ".mcreator");
			LOG.debug("Workspace file changed during reload, binding to new workspace file {}", correctWorkspaceFile);
			this.bindToNewWorkspaceFile(correctWorkspaceFile);
		}

		// Reload structures and caches
		this.getModElementManager().invalidateCache();
		this.getModelManager().invalidateCache();
		this.reloadModElements();
		this.reloadFolderStructure();

		LOG.info("Reloaded current workspace from the workspace file");
	}

	/**
	 * @param other The workspace to copy elements and settings from.
	 */
	public void loadStoredDataFrom(Workspace other) {
		this.mod_elements = other.mod_elements;
		this.variable_elements = other.variable_elements;
		this.sound_elements = other.sound_elements;
		this.tab_element_order = other.tab_element_order;
		this.tag_elements = other.tag_elements;
		this.language_map = other.language_map;
		this.foldersRoot = other.foldersRoot;
		this.metadata = other.metadata;
		this.mcreatorVersion = other.mcreatorVersion;
		this.workspaceSettings = other.workspaceSettings;
		this.workspaceSettings.setWorkspace(this);
	}

	/**
	 * Deserializer for Workspace objects that determines the generator flavor of the workspace being
	 * deserialized from the workspace JSON itself and delegates the actual deserialization to a Gson instance
	 * aware of this generator flavor. This way adapters of objects used by the workspace can behave
	 * based on the generator flavor of the workspace they belong to.
	 */
	public static class WorkspaceDeserializer implements JsonDeserializer<Workspace> {

		private static final Map<GeneratorConfiguration, Gson> GSON_CACHE = new ConcurrentHashMap<>();

		private static final Gson GENERIC_GSON = WorkspaceFileManager.createGsonBuilder(null).create();

		@Override public Workspace deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
				throws JsonParseException {
			GeneratorConfiguration generatorConfiguration = null;
			if (json.isJsonObject() && json.getAsJsonObject().get("workspaceSettings") instanceof JsonObject settings
					&& settings.get("currentGenerator") instanceof JsonPrimitive generatorName) {
				generatorConfiguration = Generator.GENERATOR_CACHE.get(
						WorkspaceSettings.normalizeGeneratorName(generatorName.getAsString()));
			}

			Gson gson = generatorConfiguration == null ?
					GENERIC_GSON :
					GSON_CACHE.computeIfAbsent(generatorConfiguration,
							configuration -> WorkspaceFileManager.createGsonBuilder(configuration.getGeneratorFlavor())
									.create());
			return gson.fromJson(json, Workspace.class);
		}

	}

}
