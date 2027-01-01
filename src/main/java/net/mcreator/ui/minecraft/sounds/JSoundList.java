package net.mcreator.ui.minecraft.sounds;

import net.mcreator.generator.GeneratorFlavor;
import net.mcreator.ui.MCreator;
import net.mcreator.ui.component.SingleFileField;
import net.mcreator.ui.component.entries.JSimpleEntriesList;
import net.mcreator.ui.component.util.ComponentUtils;
import net.mcreator.ui.help.IHelpContext;
import net.mcreator.ui.init.L10N;
import net.mcreator.util.FilenameUtilsPatched;
import net.mcreator.workspace.elements.BESoundElement;
import net.mcreator.workspace.elements.MCSound;
import net.mcreator.workspace.elements.SoundElement;

import javax.swing.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class JSoundList<T extends MCSound> extends JSimpleEntriesList<JSoundListEntry<T>, T> {
	private final boolean isBedrock;

	public JSoundList(MCreator mcreator, IHelpContext gui) {
		super(mcreator, gui, false);

		isBedrock = mcreator.getWorkspace().getGenerator().getGeneratorConfiguration().getGeneratorFlavor()
				== GeneratorFlavor.ADDON;

		add.setText(L10N.t("dialog.sounds.add_entry"));

		ComponentUtils.makeSection(this, L10N.t("dialog.sounds.spawn_entries"));
	}

	@Override
	protected JSoundListEntry<T> newEntry(JPanel parent, List<JSoundListEntry<T>> entryList, boolean userAction) {
		return new JSoundListEntry<>(mcreator, gui, parent, entryList, isBedrock);
	}

	public List<T> getNewEntries() {
		return entryList.stream().map(e -> e.getSingleFileField().isEnabled() ? e.getEntry() : null)
				.filter(Objects::nonNull).toList();
	}

	@SuppressWarnings("unchecked") public void addNewFiles(List<File> files) {
		List<T> sounds = new ArrayList<>();
		files.forEach(file -> {
			String name = FilenameUtilsPatched.removeExtension(file.getName());
			MCSound sound = isBedrock ? new BESoundElement.BESound(name) : new SoundElement.JavaSound(name);
			sounds.add((T) sound);
		});
		setEntries(sounds);
		for (int i = 0; i < entryList.size(); i++) {
			SingleFileField singleFileField = entryList.get(i).getSingleFileField();

			singleFileField.setEnabled(true);
			singleFileField.setEntry(files.get(i));
		}
	}

	public void blockNewFiles() {
		for (JSoundListEntry<T> jSoundListEntry : entryList)
			jSoundListEntry.getSingleFileField().setEnabled(false);
	}

	public boolean areNewEntriesValid() {
		if (entryList.isEmpty())
			return false;

		for (JSoundListEntry<T> entry : entryList) {
			if (entry.getSingleFileField().isEnabled() && entry.getSingleFileField().isEmpty())
				return false;
		}

		List<String> newSoundNames = entryList.stream().filter(e -> e.getSingleFileField().isEnabled())
				.map(e -> e.getSingleFileField().getEntry().getName().toLowerCase()).toList();
		return newSoundNames.stream().distinct().count() == newSoundNames.size();
	}

	public List<SingleFileField> getNewFiles() {
		return entryList.stream().map(e -> e.getSingleFileField().isEnabled() ? e.getSingleFileField() : null)
				.filter(Objects::nonNull).toList();
	}
}