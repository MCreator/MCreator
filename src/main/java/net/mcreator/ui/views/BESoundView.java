/*
 * MCreator (https://mcreator.net/)
 * Copyright (C) 2012-2020, Pylo
 * Copyright (C) 2020-2026, Pylo, opensource contributors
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

package net.mcreator.ui.views;

import net.mcreator.io.FileIO;
import net.mcreator.minecraft.ElementUtil;
import net.mcreator.minecraft.RegistryNameFixer;
import net.mcreator.ui.MCreator;
import net.mcreator.ui.component.JEmptyBox;
import net.mcreator.ui.component.JMinMaxSpinner;
import net.mcreator.ui.component.JSingleEntrySelector;
import net.mcreator.ui.component.util.ComponentUtils;
import net.mcreator.ui.component.util.PanelUtils;
import net.mcreator.ui.help.HelpUtils;
import net.mcreator.ui.help.IHelpContext;
import net.mcreator.ui.init.L10N;
import net.mcreator.ui.init.UIRES;
import net.mcreator.ui.laf.themes.Theme;
import net.mcreator.ui.minecraft.sounds.JSoundList;
import net.mcreator.ui.validation.ValidationResult;
import net.mcreator.ui.validation.component.VTextField;
import net.mcreator.ui.validation.validators.ResourceNameValidator;
import net.mcreator.ui.validation.validators.UniqueNameValidator;
import net.mcreator.util.FilenameUtilsPatched;
import net.mcreator.workspace.elements.BESoundElement;
import net.mcreator.workspace.elements.MCSoundElement;

import javax.annotation.Nullable;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class BESoundView extends ViewBase {
	private BESoundElement sound;
	private final VTextField soundName = new VTextField(26);

	private final JLabel ar1 = new JLabel();
	private final JLabel ar2 = new JLabel();

	public BESoundView(MCreator mcreator, Consumer<BESoundElement> soundElementConsumer,
			@Nullable BESoundElement element, @Nullable File[] files) {
		super(mcreator);

		sound = element;

		JPanel ui = new JPanel(new GridLayout(4, 2, 10, 2));
		ui.setOpaque(false);

		soundName.setValidator(
				new UniqueNameValidator(L10N.t("dialog.sounds.name"), () -> RegistryNameFixer.fix(soundName.getText()),
						() -> mcreator.getWorkspace().getSoundElements().stream().map(MCSoundElement::getName),
						new ResourceNameValidator(soundName, L10N.t("dialog.sounds.name"))).setIsPresentOnList(
						element != null));
		soundName.enableRealtimeValidation();

		ui.add(L10N.label("dialog.sounds.registry_name"));
		ui.add(soundName);

		JTextField subtitle = new JTextField();

		JSoundList<BESoundElement.BESound> soundsEntries = new JSoundList<>(mcreator, IHelpContext.NONE);
		soundsEntries.setPreferredSize(new Dimension((int) (soundsEntries.getPreferredSize().width * 4.1),
				soundsEntries.getPreferredSize().height * 9));

		JComponent component = PanelUtils.northAndCenterElement(L10N.label("dialog.sounds.declarations"),
				soundsEntries);

		component.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 10));

		JPanel pane1 = new JPanel(new BorderLayout());
		pane1.setOpaque(false);
		pane1.add(component, BorderLayout.CENTER);

		if (element == null && files != null)
			soundsEntries.addNewFiles(Arrays.stream(files).filter(Objects::nonNull).toList());

		JComboBox<String> soundCategory = new JComboBox<>(ElementUtil.getDataListAsStringArray("soundcategories"));
		JMinMaxSpinner attenuationDistance = new JMinMaxSpinner(0, 0, 0, 64000.0, 1.0).allowEqualValues();
		soundCategory.addActionListener(
				_ -> attenuationDistance.setEnabled(!soundCategory.getSelectedItem().equals("ui")));

		ui.add(L10N.label("dialog.sounds.category"));
		ui.add(soundCategory);

		ui.add(PanelUtils.join(FlowLayout.LEFT, 0, 0, L10N.label("dialog.sounds.attenuation_distance"),
				PanelUtils.join(FlowLayout.RIGHT,
						HelpUtils.helpButton(IHelpContext.NONE.withEntry("sound/attenuation_distance")))));
		ui.add(attenuationDistance);

		ui.add(L10N.label("dialog.sounds.subtitle"));
		ui.add(subtitle);

		if (element != null) {
			soundName.setText(element.getName());
			soundName.setEnabled(false);
			subtitle.setText(element.getSubtitle());
			soundsEntries.setEntries((List<BESoundElement.BESound>) element.getFiles());
			soundCategory.setSelectedItem(element.getBECategory());
			attenuationDistance.setMinValue(element.getMinAttenuationDistance());
			attenuationDistance.setMaxValue(element.getMaxAttenuationDistance());
		}

		JPanel wrap = PanelUtils.northAndCenterElement(ui, pane1);
		ComponentUtils.makeSection(wrap, L10N.t("dialog.sounds.edit"));

		add("Center", wrap);

		JPanel top = new JPanel();
		top.setOpaque(false);
		top.add(PanelUtils.join(ar1));
		top.add(PanelUtils.join(ar2));

		JPanel spo = new JPanel(new BorderLayout());
		spo.setOpaque(false);

		spo.add("North", PanelUtils.join(top));

		JButton save = L10N.button("dialog.sounds.save");
		save.setMargin(new Insets(1, 40, 1, 40));
		save.setBackground(Theme.current().getInterfaceAccentColor());
		save.setForeground(Theme.current().getSecondAltBackgroundColor());
		save.setFocusPainted(false);
		add("North", ComponentUtils.applyPadding(
				PanelUtils.westAndEastElement(new JEmptyBox(0, 0), PanelUtils.centerInPanelPadding(save, 0, 0)), 5,
				true, true, false, true));
		save.addActionListener(_ -> {
			if (soundName.getValidationStatus().type() == ValidationResult.Type.ERROR) {
				JOptionPane.showMessageDialog(mcreator,
						L10N.t("dialog.sounds.error_validation", soundName.getValidationStatus().message()),
						L10N.t("dialog.sounds.error_validation_title"), JOptionPane.ERROR_MESSAGE);
			} else {
				if (!soundsEntries.areNewEntriesValid()) {
					JOptionPane.showMessageDialog(mcreator, L10N.t("dialog.sounds.error_select_valid_file"),
							L10N.t("dialog.sounds.error_select_valid_file_title"), JOptionPane.ERROR_MESSAGE);
				} else {
					List<BESoundElement.BESound> sounds = soundsEntries.getEntries();

					List<File> listElements = soundsEntries.getNewFiles().stream().map(JSingleEntrySelector::getEntry)
							.toList();
					List<File> targetFiles = soundsEntries.getNewFiles().stream().map(JSingleEntrySelector::getEntry)
							.map(file -> new File(mcreator.getFolderManager().getSoundsDir(),
									RegistryNameFixer.fix(file.getName()))).toList();

					List<String> existingTargetFiles = targetFiles.stream().filter(File::exists)
							.map(f -> FilenameUtilsPatched.removeExtension(f.getName())).toList();
					if (!existingTargetFiles.isEmpty()) {
						JOptionPane.showMessageDialog(mcreator, L10N.t("dialog.sounds.error_file_already_exists",
										String.join(", ", existingTargetFiles)),
								L10N.t("dialog.sounds.error_file_already_exists_title"), JOptionPane.ERROR_MESSAGE);
						return;
					}

					for (int i = 0; i < listElements.size(); i++) {
						File sourceFile = listElements.get(i);
						File targetFile = targetFiles.get(i);
						FileIO.copyFile(sourceFile, targetFile);
					}

					String registryname = RegistryNameFixer.fix(soundName.getText());

					mcreator.getWorkspace().setLocalization("subtitles." + registryname, subtitle.getText());

					if (element != null) {
						element.setSubtitle(subtitle.getText());
						element.setFiles(sounds);
						element.setBECategory((String) soundCategory.getSelectedItem());
						element.setMinAttenuationDistance((float) attenuationDistance.getMinValue());
						element.setMaxAttenuationDistance((float) attenuationDistance.getMaxValue());

						soundElementConsumer.accept(sound = element);
						soundsEntries.blockNewFiles();
						return;
					}

					soundElementConsumer.accept(
							sound = new BESoundElement(registryname, (String) soundCategory.getSelectedItem(), sounds,
									(float) attenuationDistance.getMinValue(),
									(float) attenuationDistance.getMaxValue(), subtitle.getText()));
					soundName.setEnabled(false);
					soundsEntries.blockNewFiles();
				}
			}
		});
	}

	public BESoundView setSoundName(String sound) {
		soundName.setText(sound);
		this.sound = new BESoundElement(sound, null, null);
		return this;
	}

	@Override public String getViewName() {
		return sound != null ? sound.getName() : L10N.t("elementgui.living_entity.page_sound");
	}

	@Override public ImageIcon getViewIcon() {
		return UIRES.get("note");
	}
}
