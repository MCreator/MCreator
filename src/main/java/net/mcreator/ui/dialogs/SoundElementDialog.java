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

package net.mcreator.ui.dialogs;

import net.mcreator.generator.GeneratorFlavor;
import net.mcreator.java.JavaConventions;
import net.mcreator.minecraft.RegistryNameFixer;
import net.mcreator.ui.MCreator;
import net.mcreator.ui.init.L10N;
import net.mcreator.ui.init.UIRES;
import net.mcreator.ui.laf.themes.Theme;
import net.mcreator.ui.validation.ValidationResult;
import net.mcreator.ui.validation.Validator;
import net.mcreator.ui.validation.component.VTextField;
import net.mcreator.ui.validation.optionpane.OptionPaneValidator;
import net.mcreator.ui.validation.optionpane.VOptionPane;
import net.mcreator.ui.validation.validators.ModElementNameValidator;
import net.mcreator.ui.validation.validators.ResourceNameValidator;
import net.mcreator.ui.validation.validators.UniqueNameValidator;
import net.mcreator.ui.views.BESoundView;
import net.mcreator.ui.views.SoundView;
import net.mcreator.workspace.elements.BedrockSoundElement;
import net.mcreator.workspace.elements.SoundElement;

import javax.annotation.Nullable;
import javax.swing.*;
import java.io.File;
import java.util.function.Consumer;

public class SoundElementDialog {

	@SuppressWarnings("unchecked")
	public static void soundDialog(MCreator mcreator, Consumer<? extends SoundElement> afterFinish,
			@Nullable SoundElement element, @Nullable File[] files) {
		if (element == null) {
			JLabel regName = L10N.label("dialog.new_modelement.registry_name",
					L10N.t("dialog.new_modelement.registry_name.empty"));
			regName.setForeground(Theme.current().getAltForegroundColor());
			regName.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

			String modName = VOptionPane.showInputDialog(mcreator,
					L10N.t("dialog.new_modelement.desc", L10N.t("elementgui.living_entity.page_sound")),
					L10N.t("dialog.new_modelement.title_window", L10N.t("elementgui.living_entity.page_sound")),
					UIRES.get("note"), new OptionPaneValidator.Cached() {
						@Override public ValidationResult validate(JComponent component) {
							String regNameString = RegistryNameFixer.fromCamelCase(((VTextField) component).getText());
							regName.setText(L10N.t("dialog.new_modelement.registry_name",
									regNameString == null || regNameString.isEmpty() ?
											L10N.t("dialog.new_modelement.registry_name.empty") :
											regNameString));
							return super.validate(component);
						}

						@Override public Validator createValidator(JComponent component) {
							return new UniqueNameValidator(L10N.t("dialog.sounds.name"), () -> RegistryNameFixer.fix(((VTextField) component).getText()),
									() -> mcreator.getWorkspace().getSoundElements().stream().map(SoundElement::getName),
									new ResourceNameValidator((VTextField) component, L10N.t("dialog.sounds.name"))).setIsPresentOnList(
									false);
						}
					}, L10N.t("dialog.new_modelement.create_new", L10N.t("elementgui.living_entity.page_sound")),
					UIManager.getString("OptionPane.cancelButtonText"), null, null, regName);

			if (modName != null && !modName.isEmpty()) {
				modName = JavaConventions.convertToValidClassName(modName);

				if (mcreator.getWorkspace().getGenerator().getGeneratorConfiguration().getGeneratorFlavor()
						== GeneratorFlavor.ADDON)
					new BESoundView(mcreator, (Consumer<BedrockSoundElement>) afterFinish,
							(BedrockSoundElement) element, files).setSoundName(modName).showView();
				else
					new SoundView(mcreator, (Consumer<SoundElement>) afterFinish, element, files).setSoundName(modName)
							.showView();
			}
			return;
		}

		if (mcreator.getWorkspace().getGenerator().getGeneratorConfiguration().getGeneratorFlavor()
				== GeneratorFlavor.ADDON)
			new BESoundView(mcreator, (Consumer<BedrockSoundElement>) afterFinish, (BedrockSoundElement) element,
					files).showView();
		else
			new SoundView(mcreator, (Consumer<SoundElement>) afterFinish, element, files).showView();
	}

	public static void importSound(MCreator mcreator, File... musics) {
		soundDialog(mcreator, (sound) -> {
			mcreator.getWorkspace().addSoundElement(sound);
			mcreator.reloadWorkspaceTabContents();
		}, null, musics);
	}

}
