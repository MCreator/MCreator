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

package net.mcreator.ui.modgui;

import net.mcreator.blockly.data.Dependency;
import net.mcreator.element.parts.TabEntry;
import net.mcreator.element.types.Armor;
import net.mcreator.minecraft.ElementUtil;
import net.mcreator.minecraft.JavaModels;
import net.mcreator.minecraft.MinecraftImageGenerator;
import net.mcreator.ui.MCreator;
import net.mcreator.ui.MCreatorApplication;
import net.mcreator.ui.component.*;
import net.mcreator.ui.component.util.ComboBoxUtil;
import net.mcreator.ui.component.util.ComponentUtils;
import net.mcreator.ui.component.util.PanelUtils;
import net.mcreator.ui.help.HelpUtils;
import net.mcreator.ui.init.L10N;
import net.mcreator.ui.laf.renderer.ModelComboBoxRenderer;
import net.mcreator.ui.laf.themes.Theme;
import net.mcreator.ui.minecraft.*;
import net.mcreator.ui.minecraft.attributemodifiers.JAttributeModifierList;
import net.mcreator.ui.modgui.util.ComponentFromAnnotation;
import net.mcreator.ui.procedure.AbstractProcedureSelector;
import net.mcreator.ui.procedure.LogicProcedureSelector;
import net.mcreator.ui.procedure.ProcedureSelector;
import net.mcreator.ui.procedure.StringListProcedureSelector;
import net.mcreator.ui.validation.ValidationGroup;
import net.mcreator.ui.validation.component.VComboBox;
import net.mcreator.ui.validation.component.VTextField;
import net.mcreator.ui.workspace.resources.TextureType;
import net.mcreator.util.ListUtils;
import net.mcreator.util.StringUtils;
import net.mcreator.util.image.ImageUtils;
import net.mcreator.workspace.elements.ModElement;
import net.mcreator.workspace.resources.Model;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jboss.forge.roaster.Roaster;
import org.jboss.forge.roaster.model.source.JavaClassSource;

import javax.annotation.Nullable;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ArmorGUI extends ModElementGUI<Armor> {

	private static final Logger LOG = LogManager.getLogger("Armor UI");

	private static final int ARMOR_TEXTURE_SIZE_FACTOR = 5;

	private TextureSelectionButton textureHelmet;
	private TextureSelectionButton textureBody;
	private TextureSelectionButton textureLeggings;
	private TextureSelectionButton textureBoots;

	private final VTextField helmetName = new VTextField().requireValue("elementgui.armor.helmet_needs_name")
			.enableRealtimeValidation();
	private final VTextField bodyName = new VTextField().requireValue("elementgui.armor.chestplate_needs_name")
			.enableRealtimeValidation();
	private final VTextField leggingsName = new VTextField().requireValue("elementgui.armor.leggings_need_name")
			.enableRealtimeValidation();
	private final VTextField bootsName = new VTextField().requireValue("elementgui.armor.boots_need_name")
			.enableRealtimeValidation();

	private static final Model defaultModel = new Model.BuiltInModel("Default");
	private final VComboBox<Model> helmetModel = new SearchableComboBox<>(new Model[] { defaultModel });
	private final VComboBox<Model> bodyModel = new SearchableComboBox<>(new Model[] { defaultModel });
	private final VComboBox<Model> leggingsModel = new SearchableComboBox<>(new Model[] { defaultModel });
	private final VComboBox<Model> bootsModel = new SearchableComboBox<>(new Model[] { defaultModel });

	private StringListProcedureSelector helmetSpecialInformation;
	private StringListProcedureSelector bodySpecialInformation;
	private StringListProcedureSelector leggingsSpecialInformation;
	private StringListProcedureSelector bootsSpecialInformation;

	private ActionListener helmetModelListener = null;
	private ActionListener bodyModelListener = null;
	private ActionListener leggingsModelListener = null;
	private ActionListener bootsModelListener = null;

	private final VComboBox<String> helmetModelPart = new SearchableComboBox<>();

	private final VComboBox<String> bodyModelPart = new SearchableComboBox<>();
	private final VComboBox<String> armsModelPartL = new SearchableComboBox<>();
	private final VComboBox<String> armsModelPartR = new SearchableComboBox<>();

	private final VComboBox<String> leggingsModelPartL = new SearchableComboBox<>();
	private final VComboBox<String> leggingsModelPartR = new SearchableComboBox<>();

	private final VComboBox<String> bootsModelPartL = new SearchableComboBox<>();
	private final VComboBox<String> bootsModelPartR = new SearchableComboBox<>();

	private TextureComboBox armorTextureFile;
	private TextureComboBox horseArmorTextureFile;

	private final JCheckBox enableHelmet = L10N.checkbox("elementgui.armor.armor_helmet");
	private final JCheckBox enableBody = L10N.checkbox("elementgui.armor.armor_chestplate");
	private final JCheckBox enableLeggings = L10N.checkbox("elementgui.armor.armor_leggings");
	private final JCheckBox enableBoots = L10N.checkbox("elementgui.armor.armor_boots");

	private TextureComboBox helmetModelTexture;
	private TextureComboBox bodyModelTexture;
	private TextureComboBox leggingsModelTexture;
	private TextureComboBox bootsModelTexture;

	private final Model normal = new Model.BuiltInModel("Normal");
	private final Model tool = new Model.BuiltInModel("Tool");
	private final SearchableComboBox<Model> helmetItemRenderType = new SearchableComboBox<>(
			new Model[] { normal, tool });
	private final SearchableComboBox<Model> bodyItemRenderType = new SearchableComboBox<>(new Model[] { normal, tool });
	private final SearchableComboBox<Model> leggingsItemRenderType = new SearchableComboBox<>(
			new Model[] { normal, tool });
	private final SearchableComboBox<Model> bootsItemRenderType = new SearchableComboBox<>(
			new Model[] { normal, tool });

	private final JCheckBox helmetTranslucency = L10N.checkbox("elementgui.common.enable");
	private final JCheckBox bodyTranslucency = L10N.checkbox("elementgui.common.enable");
	private final JCheckBox leggingsTranslucency = L10N.checkbox("elementgui.common.enable");
	private final JCheckBox bootsTranslucency = L10N.checkbox("elementgui.common.enable");

	private final JCheckBox helmetImmuneToFire = L10N.checkbox("elementgui.common.enable");
	private final JCheckBox bodyImmuneToFire = L10N.checkbox("elementgui.common.enable");
	private final JCheckBox leggingsImmuneToFire = L10N.checkbox("elementgui.common.enable");
	private final JCheckBox bootsImmuneToFire = L10N.checkbox("elementgui.common.enable");

	private final JCheckBox isHorseArmor = L10N.checkbox("elementgui.common.enable");

	private JPanel armorTexturePanel;

	private LogicProcedureSelector helmetGlowCondition;
	private LogicProcedureSelector bodyGlowCondition;
	private LogicProcedureSelector leggingsGlowCondition;
	private LogicProcedureSelector bootsGlowCondition;

	private LogicProcedureSelector helmetPiglinNeutral;
	private LogicProcedureSelector bodyPiglinNeutral;
	private LogicProcedureSelector leggingsPiglinNeutral;
	private LogicProcedureSelector bootsPiglinNeutral;

	private final JLabel clo1 = new JLabel();
	private final JLabel clo2 = new JLabel();

	private final SoundSelector equipSound = new SoundSelector(mcreator);

	private final JSpinner maxDamage = ComponentFromAnnotation.spinner(Armor.class, "maxDamage");
	private final JSpinner damageValueBoots = ComponentFromAnnotation.spinner(Armor.class, "damageValueBoots");
	private final JSpinner damageValueLeggings = ComponentFromAnnotation.spinner(Armor.class, "damageValueLeggings");
	private final JSpinner damageValueBody = ComponentFromAnnotation.spinner(Armor.class, "damageValueBody");
	private final JSpinner damageValueHelmet = ComponentFromAnnotation.spinner(Armor.class, "damageValueHelmet");
	private final JSpinner enchantability = ComponentFromAnnotation.spinner(Armor.class, "enchantability");
	private final JSpinner toughness = ComponentFromAnnotation.spinner(Armor.class, "toughness");
	private final JSpinner knockbackResistance = ComponentFromAnnotation.spinner(Armor.class, "knockbackResistance");

	private ProcedureSelector onHelmetTick;
	private ProcedureSelector onBodyTick;
	private ProcedureSelector onLeggingsTick;
	private ProcedureSelector onBootsTick;

	private final TranslatedComboBox rarity = ComponentFromAnnotation.translatedOptions(Armor.class, "rarity",
			"elementgui.common.rarity_");
	private final TabListField creativeTabs = new TabListField(mcreator);

	private final ValidationGroup group1page = new ValidationGroup();
	private final ValidationGroup group2page = new ValidationGroup();

	private CollapsiblePanel helmetCollapsiblePanel;
	private CollapsiblePanel bodyCollapsiblePanel;
	private CollapsiblePanel leggingsCollapsiblePanel;
	private CollapsiblePanel bootsCollapsiblePanel;

	private MCItemListField repairItems;

	private final JAttributeModifierList attributeModifiersList = new JAttributeModifierList(mcreator, this,
			JAttributeModifierList.EntryType.ARMOR);

	public ArmorGUI(MCreator mcreator, ModElement modElement, boolean editingMode) {
		super(mcreator, modElement, editingMode);
		this.initGUI();
		super.finalizeGUI();
	}

	@Override protected void initGUI() {
		helmetGlowCondition = new LogicProcedureSelector(this.withEntry("item/glowing_effect"), mcreator,
				L10N.t("elementgui.armor.glowing_effect"), AbstractProcedureSelector.Side.CLIENT,
				L10N.checkbox("elementgui.common.enable"), 0,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity/itemstack:itemstack"));
		bodyGlowCondition = new LogicProcedureSelector(this.withEntry("item/glowing_effect"), mcreator,
				L10N.t("elementgui.armor.glowing_effect"), AbstractProcedureSelector.Side.CLIENT,
				L10N.checkbox("elementgui.common.enable"), 0,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity/itemstack:itemstack"));
		leggingsGlowCondition = new LogicProcedureSelector(this.withEntry("item/glowing_effect"), mcreator,
				L10N.t("elementgui.armor.glowing_effect"), AbstractProcedureSelector.Side.CLIENT,
				L10N.checkbox("elementgui.common.enable"), 0,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity/itemstack:itemstack"));
		bootsGlowCondition = new LogicProcedureSelector(this.withEntry("item/glowing_effect"), mcreator,
				L10N.t("elementgui.armor.glowing_effect"), AbstractProcedureSelector.Side.CLIENT,
				L10N.checkbox("elementgui.common.enable"), 0,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity/itemstack:itemstack"));
		helmetPiglinNeutral = new LogicProcedureSelector(this.withEntry("armor/piglin_neutral"), mcreator,
				L10N.t("elementgui.armor.piglin_neutral"), AbstractProcedureSelector.Side.BOTH,
				L10N.checkbox("elementgui.common.enable"), 0,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity/itemstack:itemstack"));
		bodyPiglinNeutral = new LogicProcedureSelector(this.withEntry("armor/piglin_neutral"), mcreator,
				L10N.t("elementgui.armor.piglin_neutral"), AbstractProcedureSelector.Side.BOTH,
				L10N.checkbox("elementgui.common.enable"), 0,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity/itemstack:itemstack"));
		leggingsPiglinNeutral = new LogicProcedureSelector(this.withEntry("armor/piglin_neutral"), mcreator,
				L10N.t("elementgui.armor.piglin_neutral"), AbstractProcedureSelector.Side.BOTH,
				L10N.checkbox("elementgui.common.enable"), 0,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity/itemstack:itemstack"));
		bootsPiglinNeutral = new LogicProcedureSelector(this.withEntry("armor/piglin_neutral"), mcreator,
				L10N.t("elementgui.armor.piglin_neutral"), AbstractProcedureSelector.Side.BOTH,
				L10N.checkbox("elementgui.common.enable"), 0,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity/itemstack:itemstack"));
		onHelmetTick = new ProcedureSelector(this.withEntry("armor/helmet_tick"), mcreator,
				L10N.t("elementgui.armor.helmet_tick_event"),
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity/itemstack:itemstack"));
		onBodyTick = new ProcedureSelector(this.withEntry("armor/body_tick"), mcreator,
				L10N.t("elementgui.armor.chestplate_tick_event"),
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity/itemstack:itemstack"));
		onLeggingsTick = new ProcedureSelector(this.withEntry("armor/leggings_tick"), mcreator,
				L10N.t("elementgui.armor.leggings_tick_event"),
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity/itemstack:itemstack"));
		onBootsTick = new ProcedureSelector(this.withEntry("armor/boots_tick"), mcreator,
				L10N.t("elementgui.armor.boots_tick_event"),
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity/itemstack:itemstack"));

		helmetSpecialInformation = new StringListProcedureSelector(this.withEntry("item/special_information"), mcreator,
				L10N.t("elementgui.common.special_information"), AbstractProcedureSelector.Side.CLIENT,
				new JStringListField(mcreator, null), 0,
				Dependency.fromString("x:number/y:number/z:number/entity:entity/world:world/itemstack:itemstack"));
		bodySpecialInformation = new StringListProcedureSelector(this.withEntry("item/special_information"), mcreator,
				L10N.t("elementgui.common.special_information"), AbstractProcedureSelector.Side.CLIENT,
				new JStringListField(mcreator, null), 0,
				Dependency.fromString("x:number/y:number/z:number/entity:entity/world:world/itemstack:itemstack"));
		leggingsSpecialInformation = new StringListProcedureSelector(this.withEntry("item/special_information"),
				mcreator, L10N.t("elementgui.common.special_information"), AbstractProcedureSelector.Side.CLIENT,
				new JStringListField(mcreator, null), 0,
				Dependency.fromString("x:number/y:number/z:number/entity:entity/world:world/itemstack:itemstack"));
		bootsSpecialInformation = new StringListProcedureSelector(this.withEntry("item/special_information"), mcreator,
				L10N.t("elementgui.common.special_information"), AbstractProcedureSelector.Side.CLIENT,
				new JStringListField(mcreator, null), 0,
				Dependency.fromString("x:number/y:number/z:number/entity:entity/world:world/itemstack:itemstack"));

		repairItems = new MCItemListField(mcreator, ElementUtil::loadBlocksAndItemsAndTags, false, true);

		armorTextureFile = new TextureComboBox(mcreator, TextureType.ARMOR, true).setAddPNGExtension(false)
				.requireValue("elementgui.armor.armor_needs_texture", () -> !isHorseArmor.isSelected());

		horseArmorTextureFile = new TextureComboBox(mcreator, TextureType.OTHER, true).setAddPNGExtension(false)
				.requireValue("elementgui.armor.horse_armor_needs_texture", isHorseArmor::isSelected);

		helmetModelTexture = new TextureComboBox(mcreator, TextureType.ENTITY, true, "From armor");
		bodyModelTexture = new TextureComboBox(mcreator, TextureType.ENTITY, true, "From armor");
		leggingsModelTexture = new TextureComboBox(mcreator, TextureType.ENTITY, true, "From armor");
		bootsModelTexture = new TextureComboBox(mcreator, TextureType.ENTITY, true, "From armor");

		JPanel pane2 = new JPanel(new BorderLayout(10, 10));
		JPanel pane5 = new JPanel(new BorderLayout(10, 10));
		JPanel pane6 = new JPanel(new BorderLayout(10, 10));
		JPanel attributeModifiersPage = new JPanel(new BorderLayout(0, 0));

		ComponentUtils.deriveFont(helmetModelTexture, 16);
		ComponentUtils.deriveFont(bodyModelTexture, 16);
		ComponentUtils.deriveFont(leggingsModelTexture, 16);
		ComponentUtils.deriveFont(bootsModelTexture, 16);

		helmetModel.setRenderer(new ModelComboBoxRenderer());
		helmetModel.setPrototypeDisplayValue(new Model.BuiltInModel("XXXXXXXXXXXXXXXXXXX"));
		ComponentUtils.deriveFont(helmetModel, 16);
		ComponentUtils.deriveFont(helmetModelPart, 16);

		bodyModel.setRenderer(new ModelComboBoxRenderer());
		bodyModel.setPrototypeDisplayValue(new Model.BuiltInModel("XXXXXXXXXXXXXXXXXXX"));
		ComponentUtils.deriveFont(bodyModel, 16);
		ComponentUtils.deriveFont(bodyModelPart, 16);

		leggingsModel.setRenderer(new ModelComboBoxRenderer());
		leggingsModel.setPrototypeDisplayValue(new Model.BuiltInModel("XXXXXXXXXXXXXXXXXXX"));
		ComponentUtils.deriveFont(leggingsModel, 16);
		ComponentUtils.deriveFont(leggingsModelPartL, 16);
		ComponentUtils.deriveFont(leggingsModelPartR, 16);

		ComponentUtils.deriveFont(armsModelPartL, 16);
		ComponentUtils.deriveFont(armsModelPartR, 16);

		bootsModel.setRenderer(new ModelComboBoxRenderer());
		bootsModel.setPrototypeDisplayValue(new Model.BuiltInModel("XXXXXXXXXXXXXXXXXXX"));
		ComponentUtils.deriveFont(bootsModel, 16);
		ComponentUtils.deriveFont(bootsModelPartL, 16);
		ComponentUtils.deriveFont(bootsModelPartR, 16);

		helmetName.setPreferredSize(new Dimension(350, 36));
		bodyName.setPreferredSize(new Dimension(350, 36));
		leggingsName.setPreferredSize(new Dimension(350, 36));
		bootsName.setPreferredSize(new Dimension(350, 36));

		ComponentUtils.deriveFont(helmetItemRenderType, 16);
		helmetItemRenderType.setRenderer(new ModelComboBoxRenderer());

		ComponentUtils.deriveFont(bodyItemRenderType, 16);
		bodyItemRenderType.setRenderer(new ModelComboBoxRenderer());

		ComponentUtils.deriveFont(leggingsItemRenderType, 16);
		leggingsItemRenderType.setRenderer(new ModelComboBoxRenderer());

		ComponentUtils.deriveFont(bootsItemRenderType, 16);
		bootsItemRenderType.setRenderer(new ModelComboBoxRenderer());

		ComponentUtils.deriveFont(helmetName, 16);
		ComponentUtils.deriveFont(bodyName, 16);
		ComponentUtils.deriveFont(leggingsName, 16);
		ComponentUtils.deriveFont(bootsName, 16);

		ComponentUtils.deriveFont(armorTextureFile, 16);
		ComponentUtils.deriveFont(horseArmorTextureFile, 16);

		JPanel destal = new JPanel();
		destal.setLayout(new BoxLayout(destal, BoxLayout.Y_AXIS));
		destal.setOpaque(false);

		textureHelmet = new TextureSelectionButton(mcreator, TextureType.ITEM).requireValue(
				"elementgui.armor.helmet_needs_item_texture");
		textureBody = new TextureSelectionButton(mcreator, TextureType.ITEM).requireValue(
				"elementgui.armor.chestplate_needs_item_texture");
		textureLeggings = new TextureSelectionButton(mcreator, TextureType.ITEM).requireValue(
				"elementgui.armor.leggings_need_item_texture");
		textureBoots = new TextureSelectionButton(mcreator, TextureType.ITEM).requireValue(
				"elementgui.armor.boots_need_item_texture");

		enableHelmet.setSelected(true);
		enableBody.setSelected(true);
		enableLeggings.setSelected(true);
		enableBoots.setSelected(true);

		JPanel helmetSubPanel = new JPanel(new GridLayout(5, 2, 2, 2));
		helmetSubPanel.setOpaque(false);

		helmetSubPanel.add(PanelUtils.join(FlowLayout.LEFT, L10N.label("elementgui.armor.supported_java")));
		helmetSubPanel.add(PanelUtils.gridElements(1, 2, 2, 2, helmetModel, helmetModelPart));

		helmetSubPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("armor/model_translucency"),
				L10N.label("elementgui.armor.model_translucency")));
		helmetSubPanel.add(helmetTranslucency);

		helmetSubPanel.add(PanelUtils.join(FlowLayout.LEFT, L10N.label("elementgui.armor.texture")));
		helmetSubPanel.add(helmetModelTexture);

		helmetSubPanel.add(
				HelpUtils.wrapWithHelpButton(this.withEntry("item/model"), L10N.label("elementgui.common.item_model")));
		helmetSubPanel.add(helmetItemRenderType);

		helmetSubPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("item/immune_to_fire"),
				L10N.label("elementgui.item.is_immune_to_fire")));
		helmetSubPanel.add(helmetImmuneToFire);

		helmetModel.addActionListener(
				_ -> helmetTranslucency.setEnabled(helmetModel.getSelectedItem() != defaultModel));

		JPanel helmetConditionsPanel = new JPanel(new GridLayout(3, 1, 2, 2));
		helmetConditionsPanel.setOpaque(false);
		helmetConditionsPanel.add(helmetGlowCondition);
		helmetConditionsPanel.add(helmetSpecialInformation);
		helmetConditionsPanel.add(helmetPiglinNeutral);

		helmetCollapsiblePanel = new CollapsiblePanel(L10N.t("elementgui.armor.advanced_helmet"),
				PanelUtils.northAndCenterElement(helmetSubPanel, helmetConditionsPanel));

		JComponent helText = PanelUtils.centerAndSouthElement(PanelUtils.centerInPanelPadding(textureHelmet, 0, 0),
				enableHelmet);
		helText.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(Theme.current().getAltForegroundColor()),
				BorderFactory.createEmptyBorder(10, 0, 0, 0)));
		helText.setPreferredSize(new Dimension(145, 110));

		destal.add(PanelUtils.westAndCenterElement(PanelUtils.pullElementUp(helText), PanelUtils.centerAndSouthElement(
				PanelUtils.join(FlowLayout.LEFT, L10N.label("elementgui.armor.helmet_name"), helmetName),
				helmetCollapsiblePanel), 5, 0));

		destal.add(new JEmptyBox(10, 10));

		JComponent bodText = PanelUtils.centerAndSouthElement(PanelUtils.centerInPanelPadding(textureBody, 0, 0),
				enableBody);
		bodText.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(Theme.current().getAltForegroundColor()),
				BorderFactory.createEmptyBorder(10, 0, 0, 0)));
		bodText.setPreferredSize(new Dimension(145, 110));

		JPanel bodySubPanel = new JPanel(new GridLayout(6, 2, 2, 2));
		bodySubPanel.setOpaque(false);

		bodySubPanel.add(PanelUtils.join(FlowLayout.LEFT, L10N.label("elementgui.armor.supported_java")));
		bodySubPanel.add(PanelUtils.gridElements(1, 2, 2, 2, bodyModel, bodyModelPart));

		bodySubPanel.add(new JEmptyBox());
		bodySubPanel.add(PanelUtils.gridElements(1, 2, 2, 2,
				PanelUtils.westAndCenterElement(L10N.label("elementgui.armor.part_arm_left"), armsModelPartL, 5, 5),
				PanelUtils.westAndCenterElement(L10N.label("elementgui.armor.part_arm_right"), armsModelPartR, 5, 5)));

		bodySubPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("armor/model_translucency"),
				L10N.label("elementgui.armor.model_translucency")));
		bodySubPanel.add(bodyTranslucency);

		bodySubPanel.add(PanelUtils.join(FlowLayout.LEFT, L10N.label("elementgui.armor.texture")));
		bodySubPanel.add(bodyModelTexture);

		bodySubPanel.add(
				HelpUtils.wrapWithHelpButton(this.withEntry("item/model"), L10N.label("elementgui.common.item_model")));
		bodySubPanel.add(bodyItemRenderType);

		bodySubPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("item/immune_to_fire"),
				L10N.label("elementgui.item.is_immune_to_fire")));
		bodySubPanel.add(bodyImmuneToFire);

		bodyModel.addActionListener(_ -> bodyTranslucency.setEnabled(bodyModel.getSelectedItem() != defaultModel));

		JPanel bodyConditionsPanel = new JPanel(new GridLayout(3, 1, 2, 2));
		bodyConditionsPanel.setOpaque(false);
		bodyConditionsPanel.add(bodyGlowCondition);
		bodyConditionsPanel.add(bodySpecialInformation);
		bodyConditionsPanel.add(bodyPiglinNeutral);

		bodyCollapsiblePanel = new CollapsiblePanel(L10N.t("elementgui.armor.advanced_chestplate"),
				PanelUtils.centerAndSouthElement(bodySubPanel, bodyConditionsPanel));

		destal.add(PanelUtils.westAndCenterElement(PanelUtils.pullElementUp(bodText), PanelUtils.centerAndSouthElement(
				PanelUtils.join(FlowLayout.LEFT, L10N.label("elementgui.armor.chestplate_name"), bodyName),
				bodyCollapsiblePanel), 5, 0));

		destal.add(new JEmptyBox(10, 10));

		JComponent legText = PanelUtils.centerAndSouthElement(PanelUtils.centerInPanelPadding(textureLeggings, 0, 0),
				enableLeggings);
		legText.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(Theme.current().getAltForegroundColor()),
				BorderFactory.createEmptyBorder(10, 0, 0, 0)));
		legText.setPreferredSize(new Dimension(145, 110));

		JPanel leggingsSubPanel = new JPanel(new GridLayout(6, 2, 2, 2));
		leggingsSubPanel.setOpaque(false);

		leggingsSubPanel.add(PanelUtils.join(FlowLayout.LEFT, L10N.label("elementgui.armor.supported_java")));
		leggingsSubPanel.add(leggingsModel);

		leggingsSubPanel.add(new JEmptyBox());
		leggingsSubPanel.add(PanelUtils.gridElements(1, 2, 2, 2,
				PanelUtils.westAndCenterElement(L10N.label("elementgui.armor.part_leg_left"), leggingsModelPartL, 5, 5),
				PanelUtils.westAndCenterElement(L10N.label("elementgui.armor.part_leg_right"), leggingsModelPartR, 5,
						5)));

		leggingsSubPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("armor/model_translucency"),
				L10N.label("elementgui.armor.model_translucency")));
		leggingsSubPanel.add(leggingsTranslucency);

		leggingsSubPanel.add(PanelUtils.join(FlowLayout.LEFT, L10N.label("elementgui.armor.texture")));
		leggingsSubPanel.add(leggingsModelTexture);

		leggingsSubPanel.add(
				HelpUtils.wrapWithHelpButton(this.withEntry("item/model"), L10N.label("elementgui.common.item_model")));
		leggingsSubPanel.add(leggingsItemRenderType);

		leggingsSubPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("item/immune_to_fire"),
				L10N.label("elementgui.item.is_immune_to_fire")));
		leggingsSubPanel.add(leggingsImmuneToFire);

		leggingsModel.addActionListener(
				_ -> leggingsTranslucency.setEnabled(leggingsModel.getSelectedItem() != defaultModel));

		JPanel leggingsConditionsPanel = new JPanel(new GridLayout(3, 1, 2, 2));
		leggingsConditionsPanel.setOpaque(false);
		leggingsConditionsPanel.add(leggingsGlowCondition);
		leggingsConditionsPanel.add(leggingsSpecialInformation);
		leggingsConditionsPanel.add(leggingsPiglinNeutral);

		leggingsCollapsiblePanel = new CollapsiblePanel(L10N.t("elementgui.armor.advanced_leggings"),
				PanelUtils.centerAndSouthElement(leggingsSubPanel, leggingsConditionsPanel));

		destal.add(PanelUtils.westAndCenterElement(PanelUtils.pullElementUp(legText), PanelUtils.centerAndSouthElement(
				PanelUtils.join(FlowLayout.LEFT, L10N.label("elementgui.armor.leggings_name"), leggingsName),
				leggingsCollapsiblePanel), 5, 0));

		destal.add(new JEmptyBox(10, 10));

		JComponent bootText = PanelUtils.centerAndSouthElement(PanelUtils.centerInPanelPadding(textureBoots, 0, 0),
				enableBoots);
		bootText.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(Theme.current().getAltForegroundColor()),
				BorderFactory.createEmptyBorder(10, 0, 0, 0)));
		bootText.setPreferredSize(new Dimension(145, 110));

		JPanel bootsSubPanel = new JPanel(new GridLayout(6, 2, 2, 2));
		bootsSubPanel.setOpaque(false);

		bootsSubPanel.add(PanelUtils.join(FlowLayout.LEFT, L10N.label("elementgui.armor.supported_java")));
		bootsSubPanel.add(bootsModel);

		bootsSubPanel.add(new JEmptyBox());
		bootsSubPanel.add(PanelUtils.gridElements(1, 2, 2, 2,
				PanelUtils.westAndCenterElement(L10N.label("elementgui.armor.part_boot_left"), bootsModelPartL, 5, 5),
				PanelUtils.westAndCenterElement(L10N.label("elementgui.armor.part_boot_right"), bootsModelPartR, 5,
						5)));

		bootsSubPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("armor/model_translucency"),
				L10N.label("elementgui.armor.model_translucency")));
		bootsSubPanel.add(bootsTranslucency);

		bootsSubPanel.add(PanelUtils.join(FlowLayout.LEFT, L10N.label("elementgui.armor.texture")));
		bootsSubPanel.add(bootsModelTexture);

		bootsSubPanel.add(
				HelpUtils.wrapWithHelpButton(this.withEntry("item/model"), L10N.label("elementgui.common.item_model")));
		bootsSubPanel.add(bootsItemRenderType);

		bootsSubPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("item/immune_to_fire"),
				L10N.label("elementgui.item.is_immune_to_fire")));
		bootsSubPanel.add(bootsImmuneToFire);

		bootsModel.addActionListener(_ -> bootsTranslucency.setEnabled(bootsModel.getSelectedItem() != defaultModel));

		JPanel bootsConditionsPanel = new JPanel(new GridLayout(3, 1, 2, 2));
		bootsConditionsPanel.setOpaque(false);
		bootsConditionsPanel.add(bootsGlowCondition);
		bootsConditionsPanel.add(bootsSpecialInformation);
		bootsConditionsPanel.add(bootsPiglinNeutral);

		bootsCollapsiblePanel = new CollapsiblePanel(L10N.t("elementgui.armor.advanced_boots"),
				PanelUtils.centerAndSouthElement(bootsSubPanel, bootsConditionsPanel));

		destal.add(PanelUtils.westAndCenterElement(PanelUtils.pullElementUp(bootText), PanelUtils.centerAndSouthElement(
				PanelUtils.join(FlowLayout.LEFT, L10N.label("elementgui.armor.boots_name"), bootsName),
				bootsCollapsiblePanel), 5, 0));

		enableHelmet.addActionListener(_ -> {
			textureHelmet.setEnabled(enableHelmet.isSelected());
			helmetName.setEnabled(enableHelmet.isSelected());
		});

		enableBody.addActionListener(_ -> {
			textureBody.setEnabled(enableBody.isSelected());
			bodyName.setEnabled(enableBody.isSelected());
		});

		enableLeggings.addActionListener(_ -> {
			textureLeggings.setEnabled(enableLeggings.isSelected());
			leggingsName.setEnabled(enableLeggings.isSelected());
		});

		enableBoots.addActionListener(_ -> {
			textureBoots.setEnabled(enableBoots.isSelected());
			bootsName.setEnabled(enableBoots.isSelected());
		});

		armorTextureFile.getComboBox().addActionListener(_ -> updateArmorTexturePreview());

		JPanel sbbp22 = new JPanel();
		sbbp22.setOpaque(false);
		sbbp22.add(destal);

		JPanel events = new JPanel(new GridLayout(1, 4, 5, 5));
		events.setOpaque(false);
		events.add(onHelmetTick);
		events.add(onBodyTick);
		events.add(onLeggingsTick);
		events.add(onBootsTick);
		pane6.add("Center", PanelUtils.totalCenterInPanel(events));

		pane2.setOpaque(false);
		pane2.add("Center", PanelUtils.totalCenterInPanel(sbbp22));

		JPanel enderpanel = new JPanel(new GridLayout(12, 2, 20, 2));

		enderpanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("armor/armor_layer_texture"),
				L10N.label("elementgui.armor.layer_texture")));

		armorTexturePanel = new JPanel(new CardLayout());
		armorTexturePanel.add(armorTextureFile, "armorTexture");
		armorTexturePanel.add(horseArmorTextureFile, "horseArmorTexture");
		armorTexturePanel.setOpaque(false);
		enderpanel.add(armorTexturePanel);

		enderpanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("armor/is_horse_armor"),
				L10N.label("elementgui.armor.is_horse_armor")));
		enderpanel.add(isHorseArmor);

		enderpanel.add(
				HelpUtils.wrapWithHelpButton(this.withEntry("item/rarity"), L10N.label("elementgui.common.rarity")));
		enderpanel.add(rarity);

		enderpanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("common/creative_tabs"),
				L10N.label("elementgui.common.creative_tabs")));
		enderpanel.add(creativeTabs);

		enderpanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("armor/equip_sound"),
				L10N.label("elementgui.armor.equip_sound")));
		enderpanel.add(equipSound);

		enderpanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("armor/max_damage_absorbed"),
				L10N.label("elementgui.armor.max_damage_absorption")));
		enderpanel.add(maxDamage);

		enderpanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("armor/damage_values"),
				L10N.label("elementgui.armor.damage_values")));
		enderpanel.add(PanelUtils.gridElements(1, 4, 2, 2, damageValueHelmet, damageValueBody, damageValueLeggings,
				damageValueBoots));

		enderpanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("armor/enchantability"),
				L10N.label("elementgui.common.enchantability")));
		enderpanel.add(enchantability);

		enderpanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("armor/toughness"),
				L10N.label("elementgui.armor.toughness")));
		enderpanel.add(toughness);

		enderpanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("armor/knockback_resistance"),
				L10N.label("elementgui.armor.knockback_resistance")));
		enderpanel.add(knockbackResistance);

		enderpanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("armor/repair_items"),
				L10N.label("elementgui.common.repair_items")));
		enderpanel.add(repairItems);

		enderpanel.setOpaque(false);

		pane5.setOpaque(false);
		pane6.setOpaque(false);

		clo1.setPreferredSize(new Dimension(64 * ARMOR_TEXTURE_SIZE_FACTOR, 32 * ARMOR_TEXTURE_SIZE_FACTOR));
		clo2.setPreferredSize(new Dimension(64 * ARMOR_TEXTURE_SIZE_FACTOR, 32 * ARMOR_TEXTURE_SIZE_FACTOR));

		JPanel clop = new JPanel();
		clop.add(clo1);
		clop.add(clo2);

		clop.setOpaque(false);

		JPanel clopa = new JPanel(new BorderLayout(35, 35));
		clopa.add("Center", enderpanel);
		clopa.add("South", clop);
		clopa.setOpaque(false);

		pane5.add("Center", PanelUtils.totalCenterInPanel(clopa));

		helmetModelListener = _ -> {
			Model model = helmetModel.getSelectedItem();
			if (model != null && model != defaultModel) {
				helmetModelPart.removeAllItems();
				try {
					ComboBoxUtil.updateComboBoxContents(helmetModelPart,
							JavaModels.getModelParts((JavaClassSource) Roaster.parse(model.getFile())));
					return;
				} catch (Exception e) {
					LOG.error(e.getMessage(), e);
				}
			}

			helmetModelPart.removeAllItems();
			helmetModelPart.addItem("Helmet");
		};

		bodyModelListener = _ -> {
			Model model = bodyModel.getSelectedItem();
			if (model != null && model != defaultModel) {
				bodyModelPart.removeAllItems();
				armsModelPartL.removeAllItems();
				armsModelPartR.removeAllItems();
				try {
					ComboBoxUtil.updateComboBoxContents(bodyModelPart,
							JavaModels.getModelParts((JavaClassSource) Roaster.parse(model.getFile())));
					ComboBoxUtil.updateComboBoxContents(armsModelPartL,
							JavaModels.getModelParts((JavaClassSource) Roaster.parse(model.getFile())));
					ComboBoxUtil.updateComboBoxContents(armsModelPartR,
							JavaModels.getModelParts((JavaClassSource) Roaster.parse(model.getFile())));

					return;
				} catch (Exception e) {
					LOG.error(e.getMessage(), e);
				}
			}
			bodyModelPart.removeAllItems();
			armsModelPartL.removeAllItems();
			armsModelPartR.removeAllItems();
			bodyModelPart.addItem("Body");
			armsModelPartL.addItem("Arms L");
			armsModelPartR.addItem("Arms R");
		};

		leggingsModelListener = _ -> {
			Model model = leggingsModel.getSelectedItem();
			if (model != null && model != defaultModel) {
				leggingsModelPartL.removeAllItems();
				leggingsModelPartR.removeAllItems();
				try {
					List<String> parts = JavaModels.getModelParts((JavaClassSource) Roaster.parse(model.getFile()));
					parts.add("");
					ComboBoxUtil.updateComboBoxContents(leggingsModelPartL, parts);
					ComboBoxUtil.updateComboBoxContents(leggingsModelPartR, parts);
					return;
				} catch (Exception e) {
					LOG.error(e.getMessage(), e);
				}
			}
			leggingsModelPartL.removeAllItems();
			leggingsModelPartR.removeAllItems();
			leggingsModelPartL.addItem("Leggings L");
			leggingsModelPartR.addItem("Leggings R");
		};

		bootsModelListener = _ -> {
			Model model = bootsModel.getSelectedItem();
			if (model != null && model != defaultModel) {
				bootsModelPartL.removeAllItems();
				bootsModelPartR.removeAllItems();
				try {
					ComboBoxUtil.updateComboBoxContents(bootsModelPartL,
							JavaModels.getModelParts((JavaClassSource) Roaster.parse(model.getFile())));
					ComboBoxUtil.updateComboBoxContents(bootsModelPartR,
							JavaModels.getModelParts((JavaClassSource) Roaster.parse(model.getFile())));
					return;
				} catch (Exception e) {
					LOG.error(e.getMessage(), e);
				}
			}
			bootsModelPartL.removeAllItems();
			bootsModelPartR.removeAllItems();
			bootsModelPartL.addItem("Boots L");
			bootsModelPartR.addItem("Boots R");
		};

		isHorseArmor.addActionListener(_ -> updateHorseArmorState());

		helmetModelListener.actionPerformed(new ActionEvent("", 0, ""));
		bodyModelListener.actionPerformed(new ActionEvent("", 0, ""));
		leggingsModelListener.actionPerformed(new ActionEvent("", 0, ""));
		bootsModelListener.actionPerformed(new ActionEvent("", 0, ""));

		JComponent modifiersEditor = PanelUtils.northAndCenterElement(
				HelpUtils.wrapWithHelpButton(this.withEntry("item/attribute_modifiers"),
						L10N.label("elementgui.common.attribute_modifier.modifiers")), attributeModifiersList);
		modifiersEditor.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		attributeModifiersPage.add("Center", modifiersEditor);
		attributeModifiersPage.setOpaque(false);

		group1page.addValidationElement(textureHelmet);
		group1page.addValidationElement(textureBody);
		group1page.addValidationElement(textureLeggings);
		group1page.addValidationElement(textureBoots);

		group1page.addValidationElement(bootsName);
		group1page.addValidationElement(bodyName);
		group1page.addValidationElement(leggingsName);
		group1page.addValidationElement(helmetName);

		group2page.addValidationElement(armorTextureFile);
		group2page.addValidationElement(horseArmorTextureFile);

		addPage(L10N.t("elementgui.common.page_visual"), pane2).validate(group1page);
		addPage(L10N.t("elementgui.common.page_properties"), pane5).validate(group2page);
		addPage(L10N.t("elementgui.common.page_attribute_modifiers"), attributeModifiersPage).lazyValidate(
				attributeModifiersList::getValidationResult);
		addPage(L10N.t("elementgui.common.page_triggers"), pane6);

		if (!isEditingMode()) {
			creativeTabs.setListElements(List.of(new TabEntry(mcreator.getWorkspace(), "COMBAT")));

			String readableNameFromModElement = StringUtils.machineToReadableName(modElement.getName());
			helmetName.setText(L10N.t("elementgui.armor.helmet", readableNameFromModElement));
			bodyName.setText(L10N.t("elementgui.armor.chestplate", readableNameFromModElement));
			leggingsName.setText(L10N.t("elementgui.armor.leggings", readableNameFromModElement));
			bootsName.setText(L10N.t("elementgui.armor.boots", readableNameFromModElement));
		}
	}

	@Override public void reloadDataLists() {
		super.reloadDataLists();

		helmetModel.removeActionListener(helmetModelListener);
		bodyModel.removeActionListener(bodyModelListener);
		leggingsModel.removeActionListener(leggingsModelListener);
		bootsModel.removeActionListener(bootsModelListener);

		AbstractProcedureSelector.ReloadContext context = AbstractProcedureSelector.ReloadContext.create(
				mcreator.getWorkspace());

		helmetGlowCondition.refreshListKeepSelected(context);
		bodyGlowCondition.refreshListKeepSelected(context);
		leggingsGlowCondition.refreshListKeepSelected(context);
		bootsGlowCondition.refreshListKeepSelected(context);

		helmetPiglinNeutral.refreshListKeepSelected(context);
		bodyPiglinNeutral.refreshListKeepSelected(context);
		leggingsPiglinNeutral.refreshListKeepSelected(context);
		bootsPiglinNeutral.refreshListKeepSelected(context);

		onHelmetTick.refreshListKeepSelected(context);
		onBodyTick.refreshListKeepSelected(context);
		onLeggingsTick.refreshListKeepSelected(context);
		onBootsTick.refreshListKeepSelected(context);
		helmetSpecialInformation.refreshListKeepSelected(context);
		bodySpecialInformation.refreshListKeepSelected(context);
		leggingsSpecialInformation.refreshListKeepSelected(context);
		bootsSpecialInformation.refreshListKeepSelected(context);

		List<Model> armorModels = ListUtils.merge(Collections.singleton(defaultModel),
				Model.getModels(mcreator.getWorkspace()).stream()
						.filter(el -> el.getType() == Model.Type.JAVA || el.getType() == Model.Type.MCREATOR)
						.collect(Collectors.toList()));

		ComboBoxUtil.updateComboBoxContents(helmetModel, armorModels);
		ComboBoxUtil.updateComboBoxContents(bodyModel, armorModels);
		ComboBoxUtil.updateComboBoxContents(leggingsModel, armorModels);
		ComboBoxUtil.updateComboBoxContents(bootsModel, armorModels);

		helmetModelTexture.reload();
		bodyModelTexture.reload();
		leggingsModelTexture.reload();
		bootsModelTexture.reload();

		List<Model> itemModels = ListUtils.merge(Arrays.asList(normal, tool),
				Model.getModelsWithTextureMaps(mcreator.getWorkspace()).stream()
						.filter(el -> el.getType() == Model.Type.JSON || el.getType() == Model.Type.OBJ)
						.collect(Collectors.toList()));

		ComboBoxUtil.updateComboBoxContents(helmetItemRenderType, itemModels);
		ComboBoxUtil.updateComboBoxContents(bodyItemRenderType, itemModels);
		ComboBoxUtil.updateComboBoxContents(leggingsItemRenderType, itemModels);
		ComboBoxUtil.updateComboBoxContents(bootsItemRenderType, itemModels);

		armorTextureFile.reload();
		horseArmorTextureFile.reload();

		helmetModel.addActionListener(helmetModelListener);
		bodyModel.addActionListener(bodyModelListener);
		leggingsModel.addActionListener(leggingsModelListener);
		bootsModel.addActionListener(bootsModelListener);

		attributeModifiersList.reloadDataLists();
	}

	private void updateArmorTexturePreview() {
		String textureName = armorTextureFile.getTextureName();
		File[] armorTextures = mcreator.getFolderManager().getArmorTextureFilesForName(textureName);
		if (!textureName.isBlank() && armorTextures[0].isFile() && armorTextures[1].isFile()) {
			ImageIcon bg1 = new ImageIcon(
					ImageUtils.resize(new ImageIcon(armorTextures[0].getAbsolutePath()).getImage(),
							64 * ARMOR_TEXTURE_SIZE_FACTOR, 32 * ARMOR_TEXTURE_SIZE_FACTOR));
			ImageIcon bg2 = new ImageIcon(
					ImageUtils.resize(new ImageIcon(armorTextures[1].getAbsolutePath()).getImage(),
							64 * ARMOR_TEXTURE_SIZE_FACTOR, 32 * ARMOR_TEXTURE_SIZE_FACTOR));
			ImageIcon front1 = new ImageIcon(MinecraftImageGenerator.Preview.generateArmorPreviewFrame1());
			ImageIcon front2 = new ImageIcon(MinecraftImageGenerator.Preview.generateArmorPreviewFrame2());
			clo1.setIcon(ImageUtils.drawOver(bg1, front1));
			clo2.setIcon(ImageUtils.drawOver(bg2, front2));
		} else {
			clo1.setIcon(new ImageIcon(MinecraftImageGenerator.Preview.generateArmorPreviewFrame1()));
			clo2.setIcon(new ImageIcon(MinecraftImageGenerator.Preview.generateArmorPreviewFrame2()));
		}
	}

	@Override public void openInEditingMode(Armor armor) {
		textureHelmet.setTexture(armor.textureHelmet);
		textureBody.setTexture(armor.textureBody);
		textureLeggings.setTexture(armor.textureLeggings);
		textureBoots.setTexture(armor.textureBoots);
		armorTextureFile.setTextureFromTextureName(armor.armorTextureFile);
		horseArmorTextureFile.setTextureFromTextureName(armor.horseArmorTextureFile);
		maxDamage.setValue(armor.maxDamage);
		damageValueBoots.setValue(armor.damageValueBoots);
		damageValueLeggings.setValue(armor.damageValueLeggings);
		damageValueBody.setValue(armor.damageValueBody);
		damageValueHelmet.setValue(armor.damageValueHelmet);
		enchantability.setValue(armor.enchantability);
		toughness.setValue(armor.toughness);
		knockbackResistance.setValue(armor.knockbackResistance);
		onHelmetTick.setSelectedProcedure(armor.onHelmetTick);
		onBodyTick.setSelectedProcedure(armor.onBodyTick);
		onLeggingsTick.setSelectedProcedure(armor.onLeggingsTick);
		onBootsTick.setSelectedProcedure(armor.onBootsTick);
		helmetSpecialInformation.setSelectedProcedure(armor.helmetSpecialInformation);
		bodySpecialInformation.setSelectedProcedure(armor.bodySpecialInformation);
		leggingsSpecialInformation.setSelectedProcedure(armor.leggingsSpecialInformation);
		bootsSpecialInformation.setSelectedProcedure(armor.bootsSpecialInformation);
		enableHelmet.setSelected(armor.enableHelmet);
		enableBody.setSelected(armor.enableBody);
		enableLeggings.setSelected(armor.enableLeggings);
		enableBoots.setSelected(armor.enableBoots);
		isHorseArmor.setSelected(armor.isHorseArmor);
		rarity.setSelectedItem(armor.rarity);
		creativeTabs.setListElements(armor.creativeTabs);
		textureHelmet.setEnabled(enableHelmet.isSelected());
		textureBody.setEnabled(enableBody.isSelected());
		textureLeggings.setEnabled(enableLeggings.isSelected());
		textureBoots.setEnabled(enableBoots.isSelected());
		helmetName.setText(armor.helmetName);
		bodyName.setText(armor.bodyName);
		leggingsName.setText(armor.leggingsName);
		bootsName.setText(armor.bootsName);
		repairItems.setListElements(armor.repairItems);
		equipSound.setSound(armor.equipSound);
		attributeModifiersList.setEntries(armor.attributeModifiers);

		Model _helmetModel = armor.getHelmetModel();
		if (_helmetModel != null)
			helmetModel.setSelectedItem(_helmetModel);

		Model _bodyModel = armor.getBodyModel();
		if (_bodyModel != null)
			bodyModel.setSelectedItem(_bodyModel);

		Model _leggingsModel = armor.getLeggingsModel();
		if (_leggingsModel != null)
			leggingsModel.setSelectedItem(_leggingsModel);

		Model _bootsModel = armor.getBootsModel();
		if (_bootsModel != null)
			bootsModel.setSelectedItem(_bootsModel);

		helmetModelTexture.setTextureFromTextureName(armor.helmetModelTexture);
		bodyModelTexture.setTextureFromTextureName(armor.bodyModelTexture);
		leggingsModelTexture.setTextureFromTextureName(armor.leggingsModelTexture);
		bootsModelTexture.setTextureFromTextureName(armor.bootsModelTexture);

		helmetModelPart.setSelectedItem(armor.helmetModelPart);
		bodyModelPart.setSelectedItem(armor.bodyModelPart);
		armsModelPartL.setSelectedItem(armor.armsModelPartL);
		armsModelPartR.setSelectedItem(armor.armsModelPartR);
		leggingsModelPartL.setSelectedItem(armor.leggingsModelPartL);
		leggingsModelPartR.setSelectedItem(armor.leggingsModelPartR);
		bootsModelPartL.setSelectedItem(armor.bootsModelPartL);
		bootsModelPartR.setSelectedItem(armor.bootsModelPartR);

		helmetCollapsiblePanel.toggleVisibility(
				helmetModel.getSelectedItem() != defaultModel || armor.helmetSpecialInformation.getName() != null
						|| !armor.helmetSpecialInformation.getFixedValue().isEmpty());
		bodyCollapsiblePanel.toggleVisibility(
				bodyModel.getSelectedItem() != defaultModel || armor.bodySpecialInformation.getName() != null
						|| !armor.bodySpecialInformation.getFixedValue().isEmpty());
		leggingsCollapsiblePanel.toggleVisibility(
				leggingsModel.getSelectedItem() != defaultModel || armor.leggingsSpecialInformation.getName() != null
						|| !armor.leggingsSpecialInformation.getFixedValue().isEmpty());
		bootsCollapsiblePanel.toggleVisibility(
				bootsModel.getSelectedItem() != defaultModel || armor.bootsSpecialInformation.getName() != null
						|| !armor.bootsSpecialInformation.getFixedValue().isEmpty());

		helmetTranslucency.setSelected(armor.helmetTranslucency);
		bodyTranslucency.setSelected(armor.bodyTranslucency);
		leggingsTranslucency.setSelected(armor.leggingsTranslucency);
		bootsTranslucency.setSelected(armor.bootsTranslucency);

		helmetImmuneToFire.setSelected(armor.helmetImmuneToFire);
		bodyImmuneToFire.setSelected(armor.bodyImmuneToFire);
		leggingsImmuneToFire.setSelected(armor.leggingsImmuneToFire);
		bootsImmuneToFire.setSelected(armor.bootsImmuneToFire);

		helmetGlowCondition.setSelectedProcedure(armor.helmetGlowCondition);
		bodyGlowCondition.setSelectedProcedure(armor.bodyGlowCondition);
		leggingsGlowCondition.setSelectedProcedure(armor.leggingsGlowCondition);
		bootsGlowCondition.setSelectedProcedure(armor.bootsGlowCondition);

		helmetPiglinNeutral.setSelectedProcedure(armor.helmetPiglinNeutral);
		bodyPiglinNeutral.setSelectedProcedure(armor.bodyPiglinNeutral);
		leggingsPiglinNeutral.setSelectedProcedure(armor.leggingsPiglinNeutral);
		bootsPiglinNeutral.setSelectedProcedure(armor.bootsPiglinNeutral);

		Model helmetItemModel = armor.getHelmetItemModel();
		if (helmetItemModel != null)
			helmetItemRenderType.setSelectedItem(helmetItemModel);

		Model bodyItemModel = armor.getBodyItemModel();
		if (bodyItemModel != null)
			bodyItemRenderType.setSelectedItem(bodyItemModel);

		Model leggingsItemModel = armor.getLeggingsItemModel();
		if (leggingsItemModel != null)
			leggingsItemRenderType.setSelectedItem(leggingsItemModel);

		Model bootsItemModel = armor.getBootsItemModel();
		if (bootsItemModel != null)
			bootsItemRenderType.setSelectedItem(bootsItemModel);

		updateHorseArmorState();
		updateArmorTexturePreview();
	}

	@Override public Armor getElementFromGUI() {
		Armor armor = new Armor(modElement);
		armor.enableHelmet = enableHelmet.isSelected();
		armor.textureHelmet = textureHelmet.getTextureHolder();
		armor.enableBody = enableBody.isSelected();
		armor.textureBody = textureBody.getTextureHolder();
		armor.enableLeggings = enableLeggings.isSelected();
		armor.textureLeggings = textureLeggings.getTextureHolder();
		armor.enableBoots = enableBoots.isSelected();
		armor.textureBoots = textureBoots.getTextureHolder();
		armor.isHorseArmor = isHorseArmor.isSelected();
		armor.horseArmorTextureFile = horseArmorTextureFile.getTextureName();
		armor.onHelmetTick = onHelmetTick.getSelectedProcedure();
		armor.onBodyTick = onBodyTick.getSelectedProcedure();
		armor.onLeggingsTick = onLeggingsTick.getSelectedProcedure();
		armor.onBootsTick = onBootsTick.getSelectedProcedure();
		armor.helmetSpecialInformation = helmetSpecialInformation.getSelectedProcedure();
		armor.bodySpecialInformation = bodySpecialInformation.getSelectedProcedure();
		armor.leggingsSpecialInformation = leggingsSpecialInformation.getSelectedProcedure();
		armor.bootsSpecialInformation = bootsSpecialInformation.getSelectedProcedure();
		armor.rarity = rarity.getSelectedItem();
		armor.creativeTabs = creativeTabs.getListElements();
		armor.armorTextureFile = armorTextureFile.getTextureName();
		armor.maxDamage = (int) maxDamage.getValue();
		armor.damageValueHelmet = (int) damageValueHelmet.getValue();
		armor.damageValueBody = (int) damageValueBody.getValue();
		armor.damageValueLeggings = (int) damageValueLeggings.getValue();
		armor.damageValueBoots = (int) damageValueBoots.getValue();
		armor.enchantability = (int) enchantability.getValue();
		armor.toughness = (double) toughness.getValue();
		armor.knockbackResistance = (double) knockbackResistance.getValue();
		armor.helmetName = helmetName.getText();
		armor.bodyName = bodyName.getText();
		armor.leggingsName = leggingsName.getText();
		armor.bootsName = bootsName.getText();
		armor.helmetModelName = (Objects.requireNonNull(helmetModel.getSelectedItem())).getReadableName();
		armor.bodyModelName = (Objects.requireNonNull(bodyModel.getSelectedItem())).getReadableName();
		armor.leggingsModelName = (Objects.requireNonNull(leggingsModel.getSelectedItem())).getReadableName();
		armor.bootsModelName = (Objects.requireNonNull(bootsModel.getSelectedItem())).getReadableName();
		armor.helmetModelPart = helmetModelPart.getSelectedItem();
		armor.bodyModelPart = bodyModelPart.getSelectedItem();
		armor.armsModelPartL = armsModelPartL.getSelectedItem();
		armor.armsModelPartR = armsModelPartR.getSelectedItem();
		armor.leggingsModelPartL = leggingsModelPartL.getSelectedItem();
		armor.leggingsModelPartR = leggingsModelPartR.getSelectedItem();
		armor.bootsModelPartL = bootsModelPartL.getSelectedItem();
		armor.bootsModelPartR = bootsModelPartR.getSelectedItem();
		armor.helmetModelTexture = helmetModelTexture.getTextureName();
		armor.bodyModelTexture = bodyModelTexture.getTextureName();
		armor.leggingsModelTexture = leggingsModelTexture.getTextureName();
		armor.bootsModelTexture = bootsModelTexture.getTextureName();
		armor.equipSound = equipSound.getSound();
		armor.repairItems = repairItems.getListElements();
		armor.helmetTranslucency = helmetTranslucency.isSelected();
		armor.bodyTranslucency = bodyTranslucency.isSelected();
		armor.leggingsTranslucency = leggingsTranslucency.isSelected();
		armor.bootsTranslucency = bootsTranslucency.isSelected();
		armor.helmetImmuneToFire = helmetImmuneToFire.isSelected();
		armor.bodyImmuneToFire = bodyImmuneToFire.isSelected();
		armor.leggingsImmuneToFire = leggingsImmuneToFire.isSelected();
		armor.bootsImmuneToFire = bootsImmuneToFire.isSelected();
		armor.helmetGlowCondition = helmetGlowCondition.getSelectedProcedure();
		armor.bodyGlowCondition = bodyGlowCondition.getSelectedProcedure();
		armor.leggingsGlowCondition = leggingsGlowCondition.getSelectedProcedure();
		armor.bootsGlowCondition = bootsGlowCondition.getSelectedProcedure();
		armor.helmetPiglinNeutral = helmetPiglinNeutral.getSelectedProcedure();
		armor.bodyPiglinNeutral = bodyPiglinNeutral.getSelectedProcedure();
		armor.leggingsPiglinNeutral = leggingsPiglinNeutral.getSelectedProcedure();
		armor.bootsPiglinNeutral = bootsPiglinNeutral.getSelectedProcedure();
		armor.attributeModifiers = attributeModifiersList.getEntries();

		Model.Type helmetModelType = Objects.requireNonNull(helmetItemRenderType.getSelectedItem()).getType();
		armor.helmetItemRenderType = 0;
		if (helmetModelType == Model.Type.JSON)
			armor.helmetItemRenderType = 1;
		else if (helmetModelType == Model.Type.OBJ)
			armor.helmetItemRenderType = 2;
		armor.helmetItemCustomModelName = Objects.requireNonNull(helmetItemRenderType.getSelectedItem())
				.getReadableName();

		Model.Type bodyModelType = Objects.requireNonNull(bodyItemRenderType.getSelectedItem()).getType();
		armor.bodyItemRenderType = 0;
		if (bodyModelType == Model.Type.JSON)
			armor.bodyItemRenderType = 1;
		else if (bodyModelType == Model.Type.OBJ)
			armor.bodyItemRenderType = 2;
		armor.bodyItemCustomModelName = Objects.requireNonNull(bodyItemRenderType.getSelectedItem()).getReadableName();

		Model.Type leggingsModelType = Objects.requireNonNull(leggingsItemRenderType.getSelectedItem()).getType();
		armor.leggingsItemRenderType = 0;
		if (leggingsModelType == Model.Type.JSON)
			armor.leggingsItemRenderType = 1;
		else if (leggingsModelType == Model.Type.OBJ)
			armor.leggingsItemRenderType = 2;
		armor.leggingsItemCustomModelName = Objects.requireNonNull(leggingsItemRenderType.getSelectedItem())
				.getReadableName();

		Model.Type bootsModelType = Objects.requireNonNull(bootsItemRenderType.getSelectedItem()).getType();
		armor.bootsItemRenderType = 0;
		if (bootsModelType == Model.Type.JSON)
			armor.bootsItemRenderType = 1;
		else if (bootsModelType == Model.Type.OBJ)
			armor.bootsItemRenderType = 2;
		armor.bootsItemCustomModelName = Objects.requireNonNull(bootsItemRenderType.getSelectedItem())
				.getReadableName();

		return armor;
	}

	public void updateHorseArmorState() {
		boolean enable = !isHorseArmor.isSelected();
		if (!enable) {
			enableHelmet.setSelected(false);
			enableBody.setSelected(true);
			enableLeggings.setSelected(false);
			enableBoots.setSelected(false);
		}
		enableHelmet.setEnabled(enable);
		enableBody.setEnabled(enable);
		enableLeggings.setEnabled(enable);
		enableBoots.setEnabled(enable);
		textureHelmet.setEnabled(enable && enableHelmet.isSelected());
		textureBody.setEnabled(!(enable) || enableBody.isSelected());
		textureLeggings.setEnabled(enable && enableLeggings.isSelected());
		textureBoots.setEnabled(enable && enableBoots.isSelected());

		clo1.setVisible(enable);
		clo2.setVisible(enable);

		CardLayout cardLayout = (CardLayout)(armorTexturePanel.getLayout());
		if (enable)
			cardLayout.show(armorTexturePanel, "armorTexture");
		else
			cardLayout.show(armorTexturePanel, "horseArmorTexture");
	}

	@Override public @Nullable URI contextURL() throws URISyntaxException {
		return new URI(MCreatorApplication.SERVER_DOMAIN + "/wiki/how-make-armor");
	}

}
