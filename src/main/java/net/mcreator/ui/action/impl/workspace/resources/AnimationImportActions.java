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

/*
 * Additional permission under GNU GPL version 3 section 7
 *
 * If you modify this Program, or any covered work, by linking or combining
 * it with JBoss Forge (or a modified version of that library), containing
 * parts covered by the terms of Eclipse Public License, the licensors of
 * this Program grant you additional permission to convey the resulting work.
 */

package net.mcreator.ui.action.impl.workspace.resources;

import net.mcreator.io.FileIO;
import net.mcreator.java.JavaConventions;
import net.mcreator.ui.MCreator;
import net.mcreator.ui.action.ActionRegistry;
import net.mcreator.ui.action.BasicAction;
import net.mcreator.ui.dialogs.file.FileDialogs;
import net.mcreator.ui.init.L10N;
import net.mcreator.ui.init.UIRES;
import net.mcreator.ui.modgui.ModElementGUI;
import net.mcreator.workspace.Workspace;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jboss.forge.roaster.ParserException;
import org.jboss.forge.roaster.Roaster;
import org.jboss.forge.roaster.model.source.Import;
import org.jboss.forge.roaster.model.source.JavaClassSource;

import javax.annotation.Nullable;
import javax.swing.*;
import java.io.File;
import java.util.List;

public class AnimationImportActions {

	private static final Logger LOG = LogManager.getLogger("Animation import actions");

	public static class JAVA extends BasicAction {
		public JAVA(ActionRegistry actionRegistry) {
			super(actionRegistry, L10N.t("action.workspace.resources.import_java_animation"), _ -> {
				File file = FileDialogs.getOpenDialog(actionRegistry.getMCreator(), new String[] { ".java" });
				if (file != null)
					importJavaModelAnimation(actionRegistry.getMCreator(), actionRegistry.getMCreator().getWorkspace(),
							FileIO.readFileToString(file));
			});
			setIcon(UIRES.get("16px.importjavamodelanimation"));
		}

		@Override public boolean isEnabled() {
			return actionRegistry.getMCreator().getGeneratorStats().hasBaseCoverage("model_animations_java");
		}
	}

	/**
	 * @return name of the imported animation or null if the import was not performed
	 */
	@Nullable public static String importJavaModelAnimation(@Nullable MCreator mcreator, Workspace workspace,
			String origCode) {
		JavaClassSource classJavaSource;
		String className;

		try {
			classJavaSource = (JavaClassSource) Roaster.parse(origCode);
			classJavaSource.toString();

			if (!origCode.contains("AnimationDefinition") || !origCode.contains("AnimationChannel")) {
				throw new ParserException("Not a valid animation code");
			}

			className = origCode.split("(?= class\\s+" + classJavaSource.getName() + ")")[1].replaceAll("class\\s+", "")
					.split("\\s+?\\{")[0].trim();
		} catch (Exception err) {
			LOG.error("Failed to load Java model animation", err);
			if (mcreator == null)
				throw new RuntimeException("Failed to parse animation code: " + err.getMessage());
			else
				JOptionPane.showMessageDialog(mcreator,
						L10N.t("dialog.workspace.resources.import_java_animation.invalid_animation_format.message"),
						L10N.t("dialog.workspace.resources.import_java_animation.invalid_animation_format.title"),
						JOptionPane.ERROR_MESSAGE);
			return null;
		}

		if (!JavaConventions.isValidJavaIdentifier(className)) {
			if (mcreator == null)
				throw new RuntimeException("Invalid animation class name: " + className);
			else
				JOptionPane.showMessageDialog(mcreator,
						L10N.t("dialog.workspace.resources.import_java_animation.invalid_animation_name.message",
								className),
						L10N.t("dialog.workspace.resources.import_java_animation.invalid_animation_name.title"),
						JOptionPane.ERROR_MESSAGE);
			return null;
		}

		List<Import> imports = classJavaSource.getImports();
		for (Import imprt : imports) {
			classJavaSource.removeImport(imprt);
		}

		classJavaSource.setDefaultPackage();

		if (!classJavaSource.getName().contains("Animation"))
			classJavaSource.setName("Animations" + classJavaSource.getName());

		if (new File(workspace.getFolderManager().getModelAnimationsDir(),
				classJavaSource.getName() + ".java").exists()) {
			if (mcreator == null)
				throw new RuntimeException("Animation " + classJavaSource.getName() + " already exists");
			else
				JOptionPane.showMessageDialog(mcreator,
						L10N.t("dialog.workspace.resources.import_java_animation.animation_already_exists.message",
								classJavaSource.getName()),
						L10N.t("dialog.workspace.resources.import_java_animation.animation_already_exists.title"),
						JOptionPane.WARNING_MESSAGE);
			return null;
		}

		FileIO.writeStringToFile(classJavaSource.toString(),
				new File(workspace.getFolderManager().getModelAnimationsDir(), classJavaSource.getName() + ".java"));

		if (mcreator != null) {
			mcreator.reloadWorkspaceTabContents();
			if (mcreator.getTabs().getCurrentTab().getContent() instanceof ModElementGUI)
				((ModElementGUI<?>) mcreator.getTabs().getCurrentTab().getContent()).reloadDataLists();
		}

		return classJavaSource.getName();
	}

}
