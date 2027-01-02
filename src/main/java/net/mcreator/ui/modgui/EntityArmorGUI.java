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

package net.mcreator.ui.modgui;

import net.mcreator.blockly.data.Dependency;
import net.mcreator.element.parts.TabEntry;
import net.mcreator.element.types.EntityArmor;
import net.mcreator.ui.MCreator;
import net.mcreator.ui.MCreatorApplication;
import net.mcreator.ui.component.util.PanelUtils;
import net.mcreator.ui.help.HelpUtils;
import net.mcreator.ui.init.L10N;
import net.mcreator.ui.minecraft.SoundSelector;
import net.mcreator.ui.minecraft.TabListField;
import net.mcreator.ui.minecraft.TextureComboBox;
import net.mcreator.ui.minecraft.TextureSelectionButton;
import net.mcreator.ui.modgui.util.ComponentFromAnnotation;
import net.mcreator.ui.procedure.AbstractProcedureSelector;
import net.mcreator.ui.procedure.ProcedureSelector;
import net.mcreator.ui.validation.ValidationGroup;
import net.mcreator.ui.validation.component.VTextField;
import net.mcreator.ui.workspace.resources.TextureType;
import net.mcreator.util.StringUtils;
import net.mcreator.workspace.elements.ModElement;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

public class EntityArmorGUI extends ModElementGUI<EntityArmor> {

	private final VTextField entityArmorName = new VTextField().requireValue("elementgui.entityarmor.entity_armor_needs_name").enableRealtimeValidation();

	private TextureComboBox entityArmorTexture;

	private TextureSelectionButton itemTexture;

	private final JComboBox<String> entityArmorType = ComponentFromAnnotation.options(EntityArmor.class, "entityArmorType");

	public JSpinner damageValueBody = ComponentFromAnnotation.spinner(EntityArmor.class, "damageValueBody");
	public JSpinner enchantability = ComponentFromAnnotation.spinner(EntityArmor.class, "enchantability");
	public JSpinner toughness = ComponentFromAnnotation.spinner(EntityArmor.class, "toughness");
	public JSpinner knockbackResistance = ComponentFromAnnotation.spinner(EntityArmor.class, "knockbackResistance");

	public SoundSelector equipSound = new SoundSelector(mcreator);

	private final TabListField creativeTabs = new TabListField(mcreator);

	private ProcedureSelector onAnimalArmorTick;

	private final ValidationGroup page1group = new ValidationGroup();

	public EntityArmorGUI(MCreator mcreator, @Nonnull ModElement modElement, boolean editingMode) {
		super(mcreator, modElement, editingMode);
		this.initGUI();
		super.finalizeGUI();
	}

	@Override protected void initGUI() {
		itemTexture = new TextureSelectionButton(mcreator, TextureType.ITEM, 32).requireValue("elementgui.entityarmor.entity_armor_item_needs_texture");
		entityArmorTexture = new TextureComboBox(mcreator, TextureType.ENTITY, true).setAddPNGExtension(false)
				.requireValue("elementgui.entityarmor.entity_armor_needs_texture");
		onAnimalArmorTick = new ProcedureSelector(this.withEntry("entityarmor/on_animal_armor_tick"), mcreator,
				L10N.t("elementgui.entityarmor.event_animal_armor_tick"),
				Dependency.fromString("x:number/y:number/z:number/itemstack:itemstack/world:world/entity:entity"));

		JPanel propertiesPanel = new JPanel(new GridLayout(10, 2, 5, 5));

		propertiesPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("common/gui_name"),
				L10N.label("elementgui.entityarmor.entity_armor_name")));
		propertiesPanel.add(entityArmorName);

		propertiesPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("entityarmor/entity_armor_texture"),
				L10N.label("elementgui.entityarmor.entity_armor_texture")));
		propertiesPanel.add(entityArmorTexture);

		propertiesPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("entityarmor/entity_armor_type"),
				L10N.label("elementgui.entityarmor.entity_armor_type")));
		propertiesPanel.add(entityArmorType);

		propertiesPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("entityarmor/item_texture"),
				L10N.label("elementgui.entityarmor.item_texture")));
		propertiesPanel.add(PanelUtils.centerInPanel(itemTexture));

		propertiesPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("common/creative_tabs"),
				L10N.label("elementgui.common.creative_tabs")));
		propertiesPanel.add(creativeTabs);

		propertiesPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("entityarmor/equip_sound"),
				L10N.label("elementgui.entityarmor.equip_sound")));
		propertiesPanel.add(equipSound);

		propertiesPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("entityarmor/damage_value_body"),
				L10N.label("elementgui.entityarmor.body_damage_value")));
		propertiesPanel.add(damageValueBody);

		propertiesPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("entityarmor/enchantability"),
				L10N.label("elementgui.entityarmor.enchantability")));
		propertiesPanel.add(enchantability);

		propertiesPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("entityarmor/toughness"),
				L10N.label("elementgui.entityarmor.toughness")));
		propertiesPanel.add(toughness);

		propertiesPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("entityarmor/knockback_resistance"),
				L10N.label("elementgui.entityarmor.knockback_resistance")));
		propertiesPanel.add(knockbackResistance);

		propertiesPanel.setOpaque(false);

		JPanel triggersPanel = new JPanel(new GridLayout(1, 1));

		triggersPanel.add(onAnimalArmorTick);

		triggersPanel.setOpaque(false);

		page1group.addValidationElement(entityArmorName);
		page1group.addValidationElement(entityArmorTexture);
		page1group.addValidationElement(itemTexture);

		addPage(L10N.t("elementgui.entityarmor.page_properties"), PanelUtils.totalCenterInPanel(propertiesPanel)).validate(page1group);
		addPage(L10N.t("elementgui.entityarmor.page_triggers"), PanelUtils.totalCenterInPanel(triggersPanel));

		if (!isEditingMode()) {
			entityArmorName.setText(StringUtils.machineToReadableName(modElement.getName()));
			creativeTabs.setListElements(List.of(new TabEntry(mcreator.getWorkspace(), "COMBAT")));
		}
	}

	@Override protected void openInEditingMode(EntityArmor entityArmor) {
		entityArmorName.setText(entityArmor.entityArmorName);
		entityArmorTexture.setTexture(entityArmor.entityArmorTexture);
		itemTexture.setTexture(entityArmor.itemTexture);
		entityArmorType.setSelectedItem(entityArmor.entityArmorType);
		damageValueBody.setValue(entityArmor.damageValueBody);
		enchantability.setValue(entityArmor.enchantability);
		equipSound.setSound(entityArmor.equipSound);
		toughness.setValue(entityArmor.toughness);
		knockbackResistance.setValue(entityArmor.knockbackResistance);
		onAnimalArmorTick.setSelectedProcedure(entityArmor.onAnimalArmorTick);
		creativeTabs.setListElements(entityArmor.creativeTabs);
	}

	@Override public void reloadDataLists() {
		super.reloadDataLists();

		AbstractProcedureSelector.ReloadContext context = AbstractProcedureSelector.ReloadContext.create(
				mcreator.getWorkspace());

		onAnimalArmorTick.refreshListKeepSelected(context);
	}

	@Override public EntityArmor getElementFromGUI() {
		EntityArmor entityArmor = new EntityArmor(modElement);
		entityArmor.entityArmorName = entityArmorName.getText();
		entityArmor.entityArmorTexture = entityArmorTexture.getTextureHolder();
		entityArmor.itemTexture = itemTexture.getTextureHolder();
		entityArmor.entityArmorType = (String) entityArmorType.getSelectedItem();
		entityArmor.damageValueBody = (int) damageValueBody.getValue();
		entityArmor.enchantability = (int) enchantability.getValue();
		entityArmor.equipSound = equipSound.getSound();
		entityArmor.toughness = (double) toughness.getValue();
		entityArmor.knockbackResistance = (double) knockbackResistance.getValue();
		entityArmor.onAnimalArmorTick = onAnimalArmorTick.getSelectedProcedure();
		entityArmor.creativeTabs = creativeTabs.getListElements();
		return entityArmor;
	}

	@Override @Nullable public URI contextURL() throws URISyntaxException {
		return new URI(MCreatorApplication.SERVER_DOMAIN + "/wiki/how-make-entity-armor");
	}
}
