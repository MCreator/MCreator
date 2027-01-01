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

package net.mcreator.ui.minecraft.sounds;

import net.mcreator.generator.io.GradleTrackingFileIO;
import net.mcreator.minecraft.ElementUtil;
import net.mcreator.ui.MCreator;
import net.mcreator.ui.component.SingleFileField;
import net.mcreator.ui.component.entries.JSimpleListEntry;
import net.mcreator.ui.component.util.ComboBoxUtil;
import net.mcreator.ui.help.HelpUtils;
import net.mcreator.ui.help.IHelpContext;
import net.mcreator.ui.init.L10N;
import net.mcreator.util.FilenameUtilsPatched;
import net.mcreator.workspace.elements.BESoundElement;
import net.mcreator.workspace.elements.MCSound;
import net.mcreator.workspace.elements.SoundElement;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class JSoundListEntry<T extends MCSound> extends JSimpleListEntry<T> {

	private final MCreator mcreator;
	private final boolean isBedrock;

	private final JComboBox<String> soundCategory = new JComboBox<>(
			ElementUtil.getDataListAsStringArray("soundcategories"));
	private final JSpinner volume = new JSpinner(new SpinnerNumberModel(1.0, 0.1, 128000.0, 0.1));
	private final JSpinner pitch = new JSpinner(new SpinnerNumberModel(1.0, 0.1, 128000.0, 0.1));
	private final JSpinner weight = new JSpinner(new SpinnerNumberModel(1, 1, 128000, 1));
	private final JSpinner attenuationDistance = new JSpinner(new SpinnerNumberModel(16, 1, 128000, 1));
	private final SingleFileField singleFileField;

	private final JCheckBox is3D = L10N.checkbox("dialog.sounds.is3D");
	private final JCheckBox interruptible = L10N.checkbox("dialog.sounds.interruptible");

	public JSoundListEntry(MCreator mcreator, IHelpContext gui, JPanel parent, List<JSoundListEntry<T>> entryList,
			boolean isBedrock) {
		super(parent, entryList);

		this.mcreator = mcreator;
		this.isBedrock = isBedrock;
		this.singleFileField = new SingleFileField(mcreator, ".ogg");
		singleFileField.setPreferredSize(
				new Dimension((int) (mcreator.getSize().width * 0.07), getPreferredSize().height));

		JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT));
		line.setOpaque(false);

		JPanel line2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
		line2.setOpaque(false);

		line.add(L10N.label("dialog.sounds.file"));
		line.add(singleFileField);

		if (isBedrock) {
			line.add(HelpUtils.wrapWithHelpButton(gui.withEntry("sound/volume"), L10N.label("dialog.sounds.volume")));
			line.add(volume);

			line.add(HelpUtils.wrapWithHelpButton(gui.withEntry("sound/pitch"), L10N.label("dialog.sounds.pitch")));
			line.add(pitch);

			line2.add(HelpUtils.wrapWithHelpButton(gui.withEntry("sound/weight"), L10N.label("dialog.sounds.weight")));
			line2.add(weight);

			line2.add(HelpUtils.wrapWithHelpButton(gui.withEntry("besound/is3D"), is3D));
			line2.add(HelpUtils.wrapWithHelpButton(gui.withEntry("besound/interruptible"), interruptible));
			is3D.setSelected(true);
			interruptible.setSelected(true);
		} else {
			line.add(L10N.label("dialog.sounds.category"));
			line.add(soundCategory);

			line2.add(HelpUtils.wrapWithHelpButton(gui.withEntry("sound/volume"), L10N.label("dialog.sounds.volume")));
			line2.add(volume);

			line2.add(HelpUtils.wrapWithHelpButton(gui.withEntry("sound/pitch"), L10N.label("dialog.sounds.pitch")));
			line2.add(pitch);

			line.add(HelpUtils.wrapWithHelpButton(gui.withEntry("sound/weight"), L10N.label("dialog.sounds.weight")));
			line.add(weight);

			line2.add(HelpUtils.wrapWithHelpButton(gui.withEntry("sound/attenuation_distance"),
					L10N.label("dialog.sounds.attenuation_distance")));
			line2.add(attenuationDistance);
		}

		add(line);
		add(line2);
	}

	@Override public void reloadDataLists() {
		super.reloadDataLists();

		ComboBoxUtil.updateComboBoxContents(soundCategory,
				Arrays.stream(ElementUtil.getDataListAsStringArray("soundcategories")).collect(Collectors.toList()),
				"neutral");
	}

	@Override protected void setEntryEnabled(boolean enabled) {
		singleFileField.setEnabled(enabled);
		soundCategory.setEnabled(enabled);
		volume.setEnabled(enabled);
		pitch.setEnabled(enabled);
		weight.setEnabled(enabled);
		if (isBedrock) {
			is3D.setEnabled(enabled);
			interruptible.setEnabled(enabled);
		} else {
			attenuationDistance.setEnabled(enabled);
		}
	}

	@SuppressWarnings("unchecked") @Override public T getEntry() {
		String soundName = FilenameUtilsPatched.removeExtension(singleFileField.getEntry().getName());
		T entry;

		if (isBedrock) {
			BESoundElement.BESound beEntry = new BESoundElement.BESound(soundName);
			beEntry.setBEIs3D(is3D.isSelected());
			beEntry.setBEInterruptible(interruptible.isSelected());
			entry = (T) beEntry;
		} else {
			SoundElement.JavaSound javaEntry = new SoundElement.JavaSound(soundName);
			javaEntry.setCategory((String) soundCategory.getSelectedItem());
			javaEntry.setAttenuationDistance((int) attenuationDistance.getValue());
			entry = (T) javaEntry;
		}

		entry.setVolume((double) volume.getValue());
		entry.setPitch((double) pitch.getValue());
		entry.setWeight((int) weight.getValue());
		return entry;
	}

	@Override public void setEntry(T e) {
		singleFileField.setEntry(new File(mcreator.getFolderManager().getSoundsDir(), e.getName() + ".ogg"));
		singleFileField.setEnabled(false);
		volume.setValue(e.getVolume());
		pitch.setValue(e.getPitch());
		weight.setValue(e.getWeight());

		if (e instanceof BESoundElement.BESound beEntry) {
			is3D.setSelected(beEntry.isBEIs3D());
			interruptible.setSelected(beEntry.isBEInterruptible());
		} else if (e instanceof SoundElement.JavaSound javaEntry) {
			soundCategory.setSelectedItem(javaEntry.getCategory());
			attenuationDistance.setValue(javaEntry.getAttenuationDistance());
		}
	}

	public SingleFileField getSingleFileField() {
		return singleFileField;
	}

	@Override protected void entryRemovedByUserHandler() {
		if (singleFileField.isEnabled())
			return;

		GradleTrackingFileIO.deleteFile(mcreator, singleFileField.getEntry());
	}
}
