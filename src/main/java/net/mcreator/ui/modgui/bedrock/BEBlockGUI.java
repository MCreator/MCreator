/*
 * MCreator (https://mcreator.net/)
 * Copyright (C) 2012-2020, Pylo
 * Copyright (C) 2020-2025, Pylo, opensource contributors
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

package net.mcreator.ui.modgui.bedrock;

import net.mcreator.element.ModElementType;
import net.mcreator.element.parts.MItemBlock;
import net.mcreator.element.parts.MapColor;
import net.mcreator.element.parts.StepSound;
import net.mcreator.element.parts.TabEntry;
import net.mcreator.element.types.bedrock.BEBlock;
import net.mcreator.element.types.interfaces.IBlockWithBoundingBox;
import net.mcreator.generator.mapping.NonMappableElement;
import net.mcreator.minecraft.DataListLoader;
import net.mcreator.minecraft.ElementUtil;
import net.mcreator.ui.MCreator;
import net.mcreator.ui.MCreatorApplication;
import net.mcreator.ui.component.JMinMaxSpinner;
import net.mcreator.ui.component.SearchableComboBox;
import net.mcreator.ui.component.TranslatedComboBox;
import net.mcreator.ui.component.util.ComboBoxUtil;
import net.mcreator.ui.component.util.ComponentUtils;
import net.mcreator.ui.component.util.PanelUtils;
import net.mcreator.ui.dialogs.TypedTextureSelectorDialog;
import net.mcreator.ui.help.HelpUtils;
import net.mcreator.ui.init.L10N;
import net.mcreator.ui.init.UIRES;
import net.mcreator.ui.laf.renderer.ModelComboBoxRenderer;
import net.mcreator.ui.minecraft.*;
import net.mcreator.ui.minecraft.boundingboxes.JBoundingBoxList;
import net.mcreator.ui.modgui.ModElementGUI;
import net.mcreator.ui.modgui.util.ComponentFromAnnotation;
import net.mcreator.ui.validation.ValidationGroup;
import net.mcreator.ui.validation.component.VTextField;
import net.mcreator.ui.workspace.resources.TextureType;
import net.mcreator.util.ListUtils;
import net.mcreator.util.StringUtils;
import net.mcreator.workspace.elements.ModElement;
import net.mcreator.workspace.resources.Model;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class BEBlockGUI extends ModElementGUI<BEBlock> {

	private BlockTexturesSelector textures;

	public static final Model normal = new Model.BuiltInModel("Normal");
	public static final Model cross = new Model.BuiltInModel("Cross model");
	public static final Model original = new Model.BuiltInModel("Same as original");
	public static final Model singleTexture = new Model.BuiltInModel("Single texture");
	public static final Model[] builtinitemmodels = new Model[] { normal, cross, singleTexture };
	private final SearchableComboBox<Model> renderType = new SearchableComboBox<>(builtinitemmodels);

	private final TextureSelectionButton destructionParticleTexture = new TextureSelectionButton(
			new TypedTextureSelectorDialog(mcreator, TextureType.BLOCK), 32);
	private final JComboBox<String> destructionParticleTintMethod = ComponentFromAnnotation.options(BEBlock.class,
			"destructionParticleTintMethod");
	private final JSpinner destructionParticleCount = ComponentFromAnnotation.spinner(BEBlock.class, "destructionParticleCount");
	private final JCheckBox flowerPottable = L10N.checkbox("elementgui.common.enable");
	private final TextureSelectionButton pottedTexture = new TextureSelectionButton(
			new TypedTextureSelectorDialog(mcreator, TextureType.BLOCK), 32);
	private final SearchableComboBox<Model> pottedModel = new SearchableComboBox<>(
			new Model[] { original, singleTexture, cross });

	private final VTextField name = new VTextField(10).requireValue("elementgui.block.error_block_must_have_name")
			.enableRealtimeValidation();
	private final JCheckBox enableCreativeTab = new JCheckBox();
	private final DataListComboBox creativeTab = new DataListComboBox(mcreator,
			ElementUtil.loadAllTabs(mcreator.getWorkspace()));

	private final JCheckBox isHiddenInCommands = L10N.checkbox("elementgui.common.enable");
	private final JSpinner hardness = ComponentFromAnnotation.spinner(BEBlock.class, "hardness");
	private final JSpinner resistance = ComponentFromAnnotation.spinner(BEBlock.class, "resistance");
	private final JSpinner lightEmission = ComponentFromAnnotation.spinner(BEBlock.class, "lightEmission");
	private final MCItemHolder customDrop = new MCItemHolder(mcreator, ElementUtil::loadBlocksAndItems);
	private final JSpinner dropAmount = ComponentFromAnnotation.spinner(BEBlock.class, "dropAmount");

	private final DataListComboBox soundOnStep = new DataListComboBox(mcreator,
			DataListLoader.loadDataList("stepsounds"));
	private final DataListComboBox colorOnMap = new DataListComboBox(mcreator,
			DataListLoader.loadDataList("mapcolors"));
	private final JSpinner friction = ComponentFromAnnotation.spinner(BEBlock.class, "friction");
	private final JSpinner flammability = ComponentFromAnnotation.spinner(BEBlock.class, "flammability");
	private final JSpinner flammableDestroyChance = ComponentFromAnnotation.spinner(BEBlock.class,
			"flammableDestroyChance");

	private final JCheckBox generateFeature = L10N.checkbox("elementgui.common.enable");
	private final TranslatedComboBox generationShape = ComponentFromAnnotation.translatedOptions(BEBlock.class,
			"generationShape", "elementgui.block.generation_shape.");
	private final JMinMaxSpinner generateHeight = ComponentFromAnnotation.minMaxSpinner(BEBlock.class,
			"minGenerateHeight", "maxGenerateHeight").allowEqualValues();
	private final JSpinner frequencyPerChunks = ComponentFromAnnotation.spinner(BEBlock.class, "frequencyPerChunks");
	private final JSpinner oreCount = ComponentFromAnnotation.spinner(BEBlock.class, "oreCount");
	private final MCItemListField blocksToReplace = new MCItemListField(mcreator, ElementUtil::loadBlocks, false, true);

	private final JComboBox<String> rotationMode = ComponentFromAnnotation.translatedOptions(BEBlock.class,
			"rotationMode", "elementgui.block.rotation_mode.");

	private final JComboBox<String> renderMethod = ComponentFromAnnotation.options(BEBlock.class, "renderMethod");

	private final JComboBox<String> tintMethod = ComponentFromAnnotation.options(BEBlock.class, "tintMethod");

	private final JCheckBox isNotColidable = L10N.checkbox("elementgui.common.enable");
	private JBoundingBoxList boundingBoxList;

	private final ValidationGroup page1group = new ValidationGroup();
	private final ValidationGroup page2group = new ValidationGroup();

	private final ModElementListField localScripts = new ModElementListField(mcreator, ModElementType.BESCRIPT,
			me -> "block".equals(me.getMetadata("type")));

	public BEBlockGUI(MCreator mcreator, @Nonnull ModElement modElement, boolean editingMode) {
		super(mcreator, modElement, editingMode);
		this.initGUI();
		super.finalizeGUI();
	}

	@Override protected void initGUI() {
		JPanel visualPanel = new JPanel(new BorderLayout(10, 10));
		visualPanel.setOpaque(false);
		JPanel propertiesPanel = new JPanel(new BorderLayout(10, 10));
		propertiesPanel.setOpaque(false);
		JPanel generationPanel = new JPanel(new BorderLayout(10, 10));
		generationPanel.setOpaque(false);
		JPanel scriptsPanel = new JPanel(new BorderLayout(10, 10));
		scriptsPanel.setOpaque(false);
		JPanel boundingBoxPanel = new JPanel(new BorderLayout(10, 10));
		boundingBoxPanel.setOpaque(false);

		textures = new BlockTexturesSelector(mcreator);
		page1group.addValidationElement(textures);

		ComponentUtils.deriveFont(renderType, 16);
		renderType.addActionListener(_ -> {
			updateTextureOptions();
			boundingBoxList.modelChanged();
		});
		renderType.setPreferredSize(new Dimension(280, 42));
		renderType.setRenderer(new ModelComboBoxRenderer());

		JPanel renderSettings = new JPanel(new GridLayout(9, 2, 0, 2));
		renderSettings.setOpaque(false);

		renderSettings.add(
				HelpUtils.wrapWithHelpButton(this.withEntry("beblock/model"), L10N.label("elementgui.beblock.model")));
		renderSettings.add(renderType);

		renderSettings.add(HelpUtils.wrapWithHelpButton(this.withEntry("beblock/render_method"),
				L10N.label("elementgui.beblock.render_method")));
		renderSettings.add(renderMethod);

		renderSettings.add(HelpUtils.wrapWithHelpButton(this.withEntry("beblock/tint_method"),
				L10N.label("elementgui.beblock.tint_method")));
		renderSettings.add(tintMethod);

		renderSettings.add(HelpUtils.wrapWithHelpButton(this.withEntry("beblock/flower_pottable"),
				L10N.label("elementgui.beblock.flower_pottable")));
		flowerPottable.addActionListener(_ -> updateFlowerPottableOptions());
		renderSettings.add(flowerPottable);

		renderSettings.add(HelpUtils.wrapWithHelpButton(this.withEntry("beblock/potted_model"),
				L10N.label("elementgui.beblock.potted_model")));
		ComponentUtils.deriveFont(pottedModel, 16);
		pottedModel.setRenderer(new ModelComboBoxRenderer());
		renderSettings.add(pottedModel);

		renderSettings.add(HelpUtils.wrapWithHelpButton(this.withEntry("beblock/potted_texture"),
				L10N.label("elementgui.beblock.potted_texture")));
		pottedTexture.setOpaque(true);
		renderSettings.add(PanelUtils.centerInPanel(pottedTexture));

		renderSettings.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/particle_texture"),
				L10N.label("elementgui.block.particle_texture")));
		destructionParticleTexture.addTextureSelectedListener(_ -> updateParticleOptions());
		destructionParticleTexture.setOpaque(true);
		renderSettings.add(PanelUtils.centerInPanel(destructionParticleTexture));

		renderSettings.add(HelpUtils.wrapWithHelpButton(this.withEntry("beblock/tint_method"),
				L10N.label("elementgui.beblock.destruction_particle_tint_method")));
		renderSettings.add(destructionParticleTintMethod);

		renderSettings.add(HelpUtils.wrapWithHelpButton(this.withEntry("beblock/destruction_particle_count"),
				L10N.label("elementgui.beblock.destruction_particle_count")));
		renderSettings.add(destructionParticleCount);

		visualPanel.add("Center", PanelUtils.totalCenterInPanel(
				PanelUtils.westAndCenterElement(PanelUtils.totalCenterInPanel(textures),
						PanelUtils.totalCenterInPanel(renderSettings), 55, 55)));

		JPanel basicProperties = new JPanel(new GridLayout(14, 2, 2, 2));
		basicProperties.setOpaque(false);

		basicProperties.add(HelpUtils.wrapWithHelpButton(this.withEntry("common/gui_name"),
				L10N.label("elementgui.common.name_in_gui")));
		basicProperties.add(name);
		ComponentUtils.deriveFont(name, 16);
		page2group.addValidationElement(name);

		basicProperties.add(HelpUtils.wrapWithHelpButton(this.withEntry("beitem/creative_tab"),
				L10N.label("elementgui.beitem.creative_tab")));
		basicProperties.add(PanelUtils.westAndCenterElement(enableCreativeTab, creativeTab));
		enableCreativeTab.addActionListener(_ -> updateCreativeTab());

		basicProperties.add(HelpUtils.wrapWithHelpButton(this.withEntry("beitem/is_hidden_commands"),
				L10N.label("elementgui.beitem.is_hidden_commands")));
		basicProperties.add(isHiddenInCommands);

		basicProperties.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/rotation_mode"),
				L10N.label("elementgui.block.rotation_mode")));
		basicProperties.add(rotationMode);

		basicProperties.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/hardness"),
				L10N.label("elementgui.common.hardness")));
		basicProperties.add(hardness);

		basicProperties.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/resistance"),
				L10N.label("elementgui.common.resistance")));
		basicProperties.add(resistance);

		basicProperties.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/luminance"),
				L10N.label("elementgui.common.luminance")));
		basicProperties.add(lightEmission);

		basicProperties.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/custom_drop"),
				L10N.label("elementgui.common.custom_drop")));
		basicProperties.add(PanelUtils.centerInPanel(customDrop));

		basicProperties.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/drop_amount"),
				L10N.label("elementgui.common.drop_amount")));
		basicProperties.add(dropAmount);

		basicProperties.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/block_sound"),
				L10N.label("elementgui.beblock.sound_on_step")));
		basicProperties.add(soundOnStep);

		basicProperties.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/color_on_map"),
				L10N.label("elementgui.block.color_on_map")));
		basicProperties.add(colorOnMap);

		basicProperties.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/slipperiness"),
				L10N.label("elementgui.beblock.friction")));
		basicProperties.add(friction);

		basicProperties.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/flammability"),
				L10N.label("elementgui.block.flammability")));
		basicProperties.add(flammability);

		basicProperties.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/fire_spread_speed"),
				L10N.label("elementgui.common.fire_spread_speed")));
		basicProperties.add(flammableDestroyChance);

		propertiesPanel.add("Center", PanelUtils.totalCenterInPanel(basicProperties));

		JPanel genPanel = new JPanel(new GridLayout(6, 2, 65, 2));
		genPanel.setOpaque(false);

		genPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("common/generate_feature"),
				L10N.label("elementgui.block.generate_feature")));
		genPanel.add(generateFeature);

		genPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/generation_shape"),
				L10N.label("elementgui.block.generation_shape")));
		genPanel.add(generationShape);

		generateFeature.addActionListener(_ -> refreshSpawnProperties());
		refreshSpawnProperties();

		genPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/gen_replace_blocks"),
				L10N.label("elementgui.block.gen_replace_blocks")));
		blocksToReplace.setListElements(
				Stream.of("Blocks.STONE#0", "Blocks.STONE#1", "Blocks.STONE#3", "Blocks.STONE#5", "Blocks.TUFF",
						"Blocks.DEEPSLATE").map(e -> new MItemBlock(mcreator.getWorkspace(), e)).toList());
		genPanel.add(blocksToReplace);

		genPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/gen_chunk_count"),
				L10N.label("elementgui.block.gen_chunck_count")));
		genPanel.add(frequencyPerChunks);

		genPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/gen_group_size"),
				L10N.label("elementgui.block.gen_group_size")));
		genPanel.add(oreCount);

		genPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/gen_height"),
				L10N.label("elementgui.block.gen_height")));
		genPanel.add(generateHeight);

		JComponent genPanelWithChunk = PanelUtils.westAndCenterElement(new JLabel(UIRES.get("chunk")),
				PanelUtils.totalCenterInPanel(genPanel), 25, 0);
		generationPanel.add("Center", PanelUtils.totalCenterInPanel(genPanelWithChunk));

		scriptsPanel.add("Center", PanelUtils.totalCenterInPanel(PanelUtils.northAndCenterElement(
				HelpUtils.wrapWithHelpButton(this.withEntry("beblock/scripts"),
						L10N.label("elementgui.beblock.scripts")), localScripts)));

		localScripts.setPreferredSize(new Dimension(640, 34));

		// "generate from model" reads the selected Bedrock geometry
		boundingBoxList = new JBoundingBoxList(mcreator, this, renderType::getSelectedItem);

		JPanel boundingBoxNorthPanel = new JPanel(new GridLayout(2, 2, 10, 2));
		boundingBoxNorthPanel.setOpaque(false);
		boundingBoxNorthPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("beblock/bounding_box"),
				L10N.label("elementgui.beblock.bounding_box_limits")));
		boundingBoxNorthPanel.add(new JLabel());
		boundingBoxNorthPanel.add(HelpUtils.wrapWithHelpButton(this.withEntry("block/can_walk_through"),
				L10N.label("elementgui.block.can_walk_through")));
		boundingBoxNorthPanel.add(isNotColidable);

		boundingBoxPanel.add(PanelUtils.northAndCenterElement(PanelUtils.join(FlowLayout.LEFT, boundingBoxNorthPanel),
				boundingBoxList));
		boundingBoxPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		if (!isEditingMode()) // add first bounding box
			boundingBoxList.setEntries(Collections.singletonList(new IBlockWithBoundingBox.BoxEntry()));

		addPage(L10N.t("elementgui.common.page_visual"), visualPanel).validate(page1group);
		addPage(L10N.t("elementgui.common.page_properties"), propertiesPanel).validate(page2group);
		addPage(L10N.t("elementgui.common.page_bounding_boxes"), boundingBoxPanel);
		addPage(L10N.t("elementgui.common.page_generation"), generationPanel);
		addPage(L10N.t("elementgui.common.page_scripts"), scriptsPanel);

		if (!isEditingMode()) {
			name.setText(StringUtils.machineToReadableName(modElement.getName()));
			enableCreativeTab.setSelected(true);
		}
		updateTextureOptions();
		updateParticleOptions();
		updateFlowerPottableOptions();
		updateCreativeTab();
		refreshSpawnProperties();
	}

	private void updateTextureOptions() {
		if (normal.equals(renderType.getSelectedItem())) {
			textures.setTextureFormat(BlockTexturesSelector.TextureFormat.ALL);
		} else {
			textures.setTextureFormat(BlockTexturesSelector.TextureFormat.SINGLE_TEXTURE);
		}
	}

	private void updateParticleOptions() {
		if (destructionParticleTexture.hasTexture()) {
			destructionParticleTintMethod.setEnabled(true);
			destructionParticleCount.setEnabled(true);
		} else {
			destructionParticleTintMethod.setEnabled(false);
			destructionParticleCount.setEnabled(false);
		}
	}

	private void updateFlowerPottableOptions() {
		if (flowerPottable.isSelected()) {
			pottedModel.setEnabled(true);
			pottedTexture.setEnabled(true);
		} else {
			pottedModel.setEnabled(false);
			pottedTexture.setEnabled(false);
		}
	}

	private void updateCreativeTab() {
		creativeTab.setEnabled(enableCreativeTab.isSelected());
	}

	private void refreshSpawnProperties() {
		boolean canSpawn = generateFeature.isSelected();

		generateHeight.setEnabled(canSpawn);
		oreCount.setEnabled(canSpawn);
		frequencyPerChunks.setEnabled(canSpawn);
		blocksToReplace.setEnabled(canSpawn);
	}

	@Override public void reloadDataLists() {
		super.reloadDataLists();

		ComboBoxUtil.updateComboBoxContents(renderType, ListUtils.merge(Arrays.asList(normal, cross, singleTexture),
				Model.getModelsWithTextureMaps(mcreator.getWorkspace()).stream()
						.filter(el -> el.getType() == Model.Type.BEDROCK).collect(Collectors.toList())));

		ComboBoxUtil.updateComboBoxContents(pottedModel, ListUtils.merge(Arrays.asList(original, singleTexture, cross),
				Model.getModelsWithTextureMaps(mcreator.getWorkspace()).stream()
						.filter(el -> el.getType() == Model.Type.BEDROCK).collect(Collectors.toList())));
	}

	@Override protected void openInEditingMode(BEBlock block) {
		textures.setTextures(block.texture, block.textureTop, block.textureLeft, block.textureFront, block.textureRight,
				block.textureBack);

		Model model = block.getModel();
		if (model != null)
			renderType.setSelectedItem(model);

		destructionParticleTexture.setTexture(block.destructionParticleTexture);
		destructionParticleTintMethod.setSelectedItem(block.destructionParticleTintMethod);
		destructionParticleCount.setValue(block.destructionParticleCount);
		flowerPottable.setSelected(block.flowerPottable);
		pottedTexture.setTexture(block.pottedTexture);

		Model embeddedModel = block.getPottedModel();
		if (embeddedModel != null)
			pottedModel.setSelectedItem(embeddedModel);

		name.setText(block.name);
		enableCreativeTab.setSelected(block.enableCreativeTab);
		creativeTab.setSelectedItem(block.creativeTab.getUnmappedValue());
		isHiddenInCommands.setSelected(block.isHiddenInCommands);
		hardness.setValue(block.hardness);
		resistance.setValue(block.resistance);
		soundOnStep.setSelectedItem(block.soundOnStep);
		lightEmission.setValue(block.lightEmission);
		customDrop.setBlock(block.customDrop);
		dropAmount.setValue(block.dropAmount);
		colorOnMap.setSelectedItem(block.colorOnMap);
		friction.setValue(block.friction);
		flammability.setValue(block.flammability);
		flammableDestroyChance.setValue(block.flammableDestroyChance);

		isNotColidable.setSelected(block.isNotColidable);
		boundingBoxList.setEntries(block.boundingBoxes);

		generateFeature.setSelected(block.generateFeature);
		generationShape.setSelectedItem(block.generationShape);
		blocksToReplace.setListElements(block.blocksToReplace);
		generateHeight.setMinValue(block.minGenerateHeight);
		generateHeight.setMaxValue(block.maxGenerateHeight);
		frequencyPerChunks.setValue(block.frequencyPerChunks);
		oreCount.setValue(block.oreCount);

		rotationMode.setSelectedIndex(block.rotationMode);
		renderMethod.setSelectedItem(block.renderMethod);
		tintMethod.setSelectedItem(block.tintMethod);

		localScripts.setListElements(block.localScripts.stream().map(NonMappableElement::new).toList());

		updateTextureOptions();
		updateParticleOptions();
		updateFlowerPottableOptions();
		updateCreativeTab();
		refreshSpawnProperties();
	}

	@Override public BEBlock getElementFromGUI() {
		BEBlock block = new BEBlock(modElement);

		block.texture = textures.getTexture();
		block.textureTop = textures.getTextureTop();
		block.textureLeft = textures.getTextureLeft();
		block.textureFront = textures.getTextureFront();
		block.textureRight = textures.getTextureRight();
		block.textureBack = textures.getTextureBack();
		Model model = Objects.requireNonNull(renderType.getSelectedItem());
		block.renderType = BEBlock.BASE_MODEL;
		if (model.getType() == Model.Type.BEDROCK)
			block.renderType = BEBlock.BEDROCK_MODEL;
		else if (model.equals(cross))
			block.renderType = BEBlock.CROSS_MODEL;
		else if (model.equals(singleTexture))
			block.renderType = BEBlock.SINGLE_TEXTURE;
		block.customModelName = model.getReadableName();
		block.pottedTexture = pottedTexture.getTextureHolder();

		block.destructionParticleTexture = destructionParticleTexture.getTextureHolder();
		block.destructionParticleTintMethod = (String) destructionParticleTintMethod.getSelectedItem();
		block.destructionParticleCount = (int) destructionParticleCount.getValue();
		block.flowerPottable = flowerPottable.isSelected();

		Model embeddedModel = Objects.requireNonNull(pottedModel.getSelectedItem());
		block.pottedRenderType = BEBlock.BASE_MODEL;
		if (embeddedModel.getType() == Model.Type.BEDROCK)
			block.pottedRenderType = BEBlock.BEDROCK_MODEL;
		else if (embeddedModel.equals(cross))
			block.pottedRenderType = BEBlock.CROSS_MODEL;
		else if (embeddedModel.equals(singleTexture))
			block.pottedRenderType = BEBlock.SINGLE_TEXTURE;
		block.pottedModelName = embeddedModel.getReadableName();

		block.name = name.getText();
		block.enableCreativeTab = enableCreativeTab.isSelected();
		block.creativeTab = new TabEntry(modElement.getWorkspace(), creativeTab.getSelectedItem());
		block.isHiddenInCommands = isHiddenInCommands.isSelected();
		block.hardness = (double) hardness.getValue();
		block.resistance = (double) resistance.getValue();
		block.customDrop = customDrop.getBlock();
		block.dropAmount = (int) dropAmount.getValue();
		block.soundOnStep = new StepSound(mcreator.getWorkspace(), soundOnStep.getSelectedItem());
		block.lightEmission = (int) lightEmission.getValue();
		block.colorOnMap = new MapColor(modElement.getWorkspace(), colorOnMap.getSelectedItem());
		block.flammability = (int) flammability.getValue();
		block.flammableDestroyChance = (int) flammableDestroyChance.getValue();
		block.friction = (double) friction.getValue();

		block.isNotColidable = isNotColidable.isSelected();
		block.boundingBoxes = boundingBoxList.getEntries();

		block.generateFeature = generateFeature.isSelected();
		block.generationShape = generationShape.getSelectedItem();
		block.frequencyPerChunks = (int) frequencyPerChunks.getValue();
		block.oreCount = (int) oreCount.getValue();
		block.minGenerateHeight = generateHeight.getIntMinValue();
		block.maxGenerateHeight = generateHeight.getIntMaxValue();
		block.blocksToReplace = blocksToReplace.getListElements();

		block.rotationMode = rotationMode.getSelectedIndex();
		block.renderMethod = (String) renderMethod.getSelectedItem();
		block.tintMethod = (String) tintMethod.getSelectedItem();

		block.localScripts = localScripts.getListElements().stream().map(NonMappableElement::getUnmappedValue)
				.collect(Collectors.toList());

		return block;
	}

	@Override public @Nullable URI contextURL() throws URISyntaxException {
		return new URI(MCreatorApplication.SERVER_DOMAIN + "/wiki/how-make-bedrock-block");
	}

}
