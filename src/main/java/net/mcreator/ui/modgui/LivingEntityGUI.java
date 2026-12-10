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

package net.mcreator.ui.modgui;

import net.mcreator.blockly.BlocklyCompileNote;
import net.mcreator.blockly.InternalBlocksLoader;
import net.mcreator.blockly.data.*;
import net.mcreator.blockly.java.BlocklyToJava;
import net.mcreator.element.GeneratableElement;
import net.mcreator.element.ModElementType;
import net.mcreator.element.parts.MobSpawnType;
import net.mcreator.element.parts.TabEntry;
import net.mcreator.element.types.GUI;
import net.mcreator.element.types.LivingEntity;
import net.mcreator.element.util.AnnotationUtils;
import net.mcreator.generator.blockly.BlocklyBlockCodeGenerator;
import net.mcreator.generator.blockly.OutputBlockCodeGenerator;
import net.mcreator.generator.blockly.ProceduralBlockCodeGenerator;
import net.mcreator.generator.template.TemplateGeneratorException;
import net.mcreator.minecraft.ElementUtil;
import net.mcreator.ui.MCreator;
import net.mcreator.ui.MCreatorApplication;
import net.mcreator.ui.blockly.*;
import net.mcreator.ui.component.JColor;
import net.mcreator.ui.component.JEmptyBox;
import net.mcreator.ui.component.JMinMaxSpinner;
import net.mcreator.ui.component.SearchableComboBox;
import net.mcreator.ui.component.util.ComboBoxUtil;
import net.mcreator.ui.component.util.ComponentUtils;
import net.mcreator.ui.component.util.PanelUtils;
import net.mcreator.ui.help.HelpUtils;
import net.mcreator.ui.init.L10N;
import net.mcreator.ui.laf.renderer.ModelComboBoxRenderer;
import net.mcreator.ui.minecraft.*;
import net.mcreator.ui.minecraft.entityanimations.JEntityAnimationList;
import net.mcreator.ui.minecraft.modellayers.JModelLayerList;
import net.mcreator.ui.minecraft.states.entity.JEntityDataList;
import net.mcreator.ui.modgui.util.ComponentFromAnnotation;
import net.mcreator.ui.procedure.AbstractProcedureSelector;
import net.mcreator.ui.procedure.LogicProcedureSelector;
import net.mcreator.ui.procedure.NumberProcedureSelector;
import net.mcreator.ui.procedure.ProcedureSelector;
import net.mcreator.ui.validation.component.VTextField;
import net.mcreator.ui.validation.validators.ItemListFieldSingleTagValidator;
import net.mcreator.ui.workspace.resources.TextureType;
import net.mcreator.util.ListUtils;
import net.mcreator.util.StringUtils;
import net.mcreator.util.TestUtil;
import net.mcreator.workspace.elements.ModElement;
import net.mcreator.workspace.elements.VariableTypeLoader;
import net.mcreator.workspace.resources.Model;

import javax.annotation.Nullable;
import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class LivingEntityGUI extends ModElementGUI<LivingEntity> implements IBlocklyPanelHolder {

	private ProcedureSelector onStruckByLightning;
	private ProcedureSelector whenMobFalls;
	private ProcedureSelector whenMobDies;
	private ProcedureSelector whenMobIsHurt;
	private ProcedureSelector onRightClickedOn;
	private ProcedureSelector whenThisMobKillsAnother;
	private ProcedureSelector onMobTickUpdate;
	private ProcedureSelector onPlayerCollidesWith;
	private ProcedureSelector onInitialSpawn;

	private ProcedureSelector spawningCondition;
	private LogicProcedureSelector transparentModelCondition;
	private LogicProcedureSelector isShakingCondition;
	private LogicProcedureSelector solidBoundingBox;
	private LogicProcedureSelector breatheUnderwater;
	private LogicProcedureSelector pushedByFluids;
	private NumberProcedureSelector visualScale;
	private NumberProcedureSelector blockLightLevel;
	private NumberProcedureSelector skyLightLevel;
	private final JCheckBox fullBright = L10N.checkbox("elementgui.living_entity.full_bright");
	private final JEmptyBox blockLightLevelLabel = new JEmptyBox();
	private final JEmptyBox skyLightLevelLabel = new JEmptyBox();
	private JPanel visualOptions;
	private JComponent mobModelRow;
	private NumberProcedureSelector boundingBoxScale;

	private final SoundSelector livingSound = new SoundSelector(mcreator);
	private final SoundSelector hurtSound = new SoundSelector(mcreator);
	private final SoundSelector deathSound = new SoundSelector(mcreator);
	private final SoundSelector stepSound = new SoundSelector(mcreator);
	private final SoundSelector raidCelebrationSound = new SoundSelector(mcreator);

	private final VTextField mobName = new VTextField().requireValue("elementgui.common.error_entity_needs_name")
			.enableRealtimeValidation();

	private final JSpinner attackStrength = ComponentFromAnnotation.spinner(LivingEntity.class, "attackStrength");
	private final JSpinner movementSpeed = ComponentFromAnnotation.spinner(LivingEntity.class, "movementSpeed");
	private final JSpinner stepHeight = ComponentFromAnnotation.spinner(LivingEntity.class, "stepHeight");
	private final JSpinner armorBaseValue = ComponentFromAnnotation.spinner(LivingEntity.class, "armorBaseValue");
	private final JSpinner health = ComponentFromAnnotation.spinner(LivingEntity.class, "health");
	private final JSpinner knockbackResistance = ComponentFromAnnotation.spinner(LivingEntity.class,
			"knockbackResistance");
	private final JSpinner attackKnockback = ComponentFromAnnotation.spinner(LivingEntity.class, "attackKnockback");

	private final JSpinner trackingRange = ComponentFromAnnotation.spinner(LivingEntity.class, "trackingRange");
	private final JSpinner followRange = ComponentFromAnnotation.spinner(LivingEntity.class, "followRange");

	private final JSpinner rangedAttackInterval = ComponentFromAnnotation.spinner(LivingEntity.class,
			"rangedAttackInterval");
	private final JSpinner rangedAttackRadius = ComponentFromAnnotation.spinner(LivingEntity.class,
			"rangedAttackRadius");

	private final JSpinner spawningProbability = ComponentFromAnnotation.spinner(LivingEntity.class,
			"spawningProbability");
	private final JMinMaxSpinner numberOfMobsPerGroup = ComponentFromAnnotation.minMaxSpinner(LivingEntity.class,
			"minNumberOfMobsPerGroup", "maxNumberOfMobsPerGroup").allowEqualValues();

	private final JSpinner modelWidth = ComponentFromAnnotation.spinner(LivingEntity.class, "modelWidth");
	private final JSpinner modelHeight = ComponentFromAnnotation.spinner(LivingEntity.class, "modelHeight");
	private final JSpinner mountedYOffset = ComponentFromAnnotation.spinner(LivingEntity.class, "mountedYOffset");
	private final JSpinner modelShadowSize = ComponentFromAnnotation.spinner(LivingEntity.class, "modelShadowSize");
	private final JCheckBox disableCollisions = L10N.checkbox("elementgui.living_entity.disable_collisions");

	private final JSpinner xpAmount = ComponentFromAnnotation.spinner(LivingEntity.class, "xpAmount");

	private final JCheckBox hasAI = L10N.checkbox("elementgui.living_entity.has_ai");
	private final JCheckBox isBoss = new JCheckBox();

	private final JCheckBox immuneToFire = L10N.checkbox("elementgui.living_entity.immune_fire");
	private final JCheckBox immuneToArrows = L10N.checkbox("elementgui.living_entity.immune_arrows");
	private final JCheckBox immuneToFallDamage = L10N.checkbox("elementgui.living_entity.immune_fall_damage");
	private final JCheckBox immuneToCactus = L10N.checkbox("elementgui.living_entity.immune_cactus");
	private final JCheckBox immuneToDrowning = L10N.checkbox("elementgui.living_entity.immune_drowning");
	private final JCheckBox immuneToLightning = L10N.checkbox("elementgui.living_entity.immune_lightning");
	private final JCheckBox immuneToPotions = L10N.checkbox("elementgui.living_entity.immune_potions");
	private final JCheckBox immuneToPlayer = L10N.checkbox("elementgui.living_entity.immune_player");
	private final JCheckBox immuneToExplosion = L10N.checkbox("elementgui.living_entity.immune_explosions");
	private final JCheckBox immuneToTrident = L10N.checkbox("elementgui.living_entity.immune_trident");
	private final JCheckBox immuneToAnvil = L10N.checkbox("elementgui.living_entity.immune_anvil");
	private final JCheckBox immuneToWither = L10N.checkbox("elementgui.living_entity.immune_wither");
	private final JCheckBox immuneToDragonBreath = L10N.checkbox("elementgui.living_entity.immune_dragon_breath");

	private final JCheckBox waterMob = L10N.checkbox("elementgui.living_entity.is_water_mob");
	private final JCheckBox flyingMob = L10N.checkbox("elementgui.living_entity.is_flying_mob");

	private final JCheckBox hasSpawnEgg = new JCheckBox();
	private final JColor spawnEggBaseColor = new JColor(mcreator, false, false).withColorTextColumns(5);
	private final JColor spawnEggDotColor = new JColor(mcreator, false, false).withColorTextColumns(5);
	private TextureSelectionButton spawnEggTexture;

	private final TabListField creativeTabs = new TabListField(mcreator);

	private final JComboBox<String> mobSpawningType = new JComboBox<>(
			ElementUtil.getDataListAsStringArray("mobspawntypes"));

	private MCItemHolder mobDrop;
	private MCItemHolder equipmentMainHand;
	private MCItemHolder equipmentHelmet;
	private MCItemHolder equipmentBody;
	private MCItemHolder equipmentLeggings;
	private MCItemHolder equipmentBoots;
	private MCItemHolder equipmentOffHand;

	private SingleModElementSelector guiBoundTo;
	private final JSpinner inventorySize = ComponentFromAnnotation.spinner(LivingEntity.class, "inventorySize");
	private final JSpinner inventoryStackSize = ComponentFromAnnotation.spinner(LivingEntity.class,
			"inventoryStackSize");

	private MCItemHolder rangedAttackItem;
	private final SearchableComboBox<String> rangedItemType = new SearchableComboBox<>();

	private final JTextField mobLabel = new JTextField();

	private final JCheckBox spawnInDungeons = L10N.checkbox("elementgui.living_entity.spawn_dungeons");

	private static final Model biped = new Model.BuiltInModel("Biped");
	private static final Model chicken = new Model.BuiltInModel("Chicken");
	private static final Model cod = new Model.BuiltInModel("Cod");
	private static final Model cow = new Model.BuiltInModel("Cow");
	private static final Model creeper = new Model.BuiltInModel("Creeper");
	private static final Model ghast = new Model.BuiltInModel("Ghast");
	private static final Model ocelot = new Model.BuiltInModel("Ocelot");
	private static final Model pig = new Model.BuiltInModel("Pig");
	private static final Model piglin = new Model.BuiltInModel("Piglin");
	private static final Model salmon = new Model.BuiltInModel("Salmon");
	private static final Model silverfish = new Model.BuiltInModel("Silverfish");
	private static final Model slime = new Model.BuiltInModel("Slime");
	private static final Model spider = new Model.BuiltInModel("Spider");
	private static final Model villager = new Model.BuiltInModel("Villager");
	private static final Model witch = new Model.BuiltInModel("Witch");
	public static final Model[] builtinmobmodels = AnnotationUtils.getLimitedOptionsList(LivingEntity.class,
			"mobModelName", Model.BuiltInModel::new).toArray(new Model[0]);
	private final SearchableComboBox<Model> mobModel = new SearchableComboBox<>(builtinmobmodels);

	private TextureComboBox mobModelTexture;

	private JEntityDataList entityDataList;

	private static final BlocklyCompileNote aiUnmodifiableCompileNote = new BlocklyCompileNote(
			BlocklyCompileNote.Type.INFO, L10N.t("blockly.warnings.unmodifiable_ai_bases"));

	private final SearchableComboBox<String> aiBase = ComponentFromAnnotation.searchableOptions(LivingEntity.class,
			"aiBase");

	private final JComboBox<String> mobBehaviourType = ComponentFromAnnotation.options(LivingEntity.class,
			"mobBehaviourType");
	private final JComboBox<String> mobCreatureType = ComponentFromAnnotation.options(LivingEntity.class,
			"mobCreatureType");
	private final JComboBox<String> bossBarColor = ComponentFromAnnotation.options(LivingEntity.class, "bossBarColor");
	private final JComboBox<String> bossBarType = ComponentFromAnnotation.options(LivingEntity.class, "bossBarType");

	private final JCheckBox ridable = L10N.checkbox("elementgui.living_entity.is_rideable");

	private final JCheckBox canControlForward = L10N.checkbox("elementgui.living_entity.control_forward");
	private final JCheckBox canControlStrafe = L10N.checkbox("elementgui.living_entity.control_strafe");

	private final JCheckBox breedable = L10N.checkbox("elementgui.living_entity.is_breedable");

	private final JCheckBox tameable = L10N.checkbox("elementgui.living_entity.is_tameable");

	private final JCheckBox ranged = L10N.checkbox("elementgui.living_entity.is_ranged");

	private MCItemListField breedTriggerItems;

	private final JCheckBox spawnThisMob = new JCheckBox();
	private final JCheckBox doesDespawnWhenIdle = new JCheckBox();

	private final JSpinner[] raidSpawnsCount = new JSpinner[] { new JSpinner(new SpinnerNumberModel(4, 0, 1000, 1)),
			new JSpinner(new SpinnerNumberModel(3, 0, 1000, 1)), new JSpinner(new SpinnerNumberModel(3, 0, 1000, 1)),
			new JSpinner(new SpinnerNumberModel(4, 0, 1000, 1)), new JSpinner(new SpinnerNumberModel(4, 0, 1000, 1)),
			new JSpinner(new SpinnerNumberModel(4, 0, 1000, 1)), new JSpinner(new SpinnerNumberModel(2, 0, 1000, 1)) };

	private BiomeListField restrictionBiomes;

	private BlocklyPanel blocklyPanel;
	private final CompileNotesPanel compileNotesPanel = new CompileNotesPanel();
	private Map<String, ToolboxBlock> externalBlocks;
	private final List<BlocklyChangedListener> blocklyChangedListeners = new ArrayList<>();

	private boolean editorReady = false;

	private boolean disableMobModelCheckBoxListener = false;

	private JModelLayerList modelLayers;

	private final List<?> unmodifiableAIBases = Objects.requireNonNullElse(
			(List<?>) mcreator.getWorkspace().getGenerator().getGeneratorConfiguration().getDefinitionsProvider()
					.getModElementDefinition(ModElementType.LIVINGENTITY).get("unmodifiable_ai_bases"),
			Collections.emptyList());

	private JEntityAnimationList animations;

	private final JCheckBox sensitiveToVibration = L10N.checkbox("elementgui.common.enable");
	private GameEventListField vibrationalEvents;
	private NumberProcedureSelector vibrationSensitivityRadius;
	private ProcedureSelector canReceiveVibrationCondition;
	private ProcedureSelector onReceivedVibration;

	public LivingEntityGUI(MCreator mcreator, ModElement modElement, boolean editingMode) {
		super(mcreator, modElement, editingMode);
		this.initGUI();
		super.finalizeGUI();
	}

	@Override public void addBlocklyChangedListener(BlocklyChangedListener listener) {
		blocklyChangedListeners.add(listener);
	}

	@Override public synchronized List<BlocklyCompileNote> regenerateBlockAssemblies(boolean jsEventTriggeredChange) {
		BlocklyBlockCodeGenerator blocklyBlockCodeGenerator = new BlocklyBlockCodeGenerator(externalBlocks,
				mcreator.getGeneratorStats().getBlocklyBlocks(BlocklyEditorType.AI_TASK));

		BlocklyToJava blocklyToJava;
		try {
			blocklyToJava = new BlocklyToJava(mcreator.getWorkspace(), this.modElement, BlocklyEditorType.AI_TASK,
					blocklyPanel.getXML(), null, new ProceduralBlockCodeGenerator(blocklyBlockCodeGenerator),
					new OutputBlockCodeGenerator(blocklyBlockCodeGenerator));
		} catch (TemplateGeneratorException e) {
			TestUtil.failIfTestingEnvironment();
			return List.of(); // should not be possible to happen here
		}

		List<BlocklyCompileNote> compileNotesArrayList = blocklyToJava.getCompileNotes();

		if (unmodifiableAIBases != null && unmodifiableAIBases.contains(aiBase.getSelectedItem())) {
			compileNotesArrayList.clear();
			compileNotesArrayList.add(aiUnmodifiableCompileNote);
		}

		SwingUtilities.invokeLater(() -> compileNotesPanel.updateCompileNotes(compileNotesArrayList));

		blocklyChangedListeners.forEach(l -> l.blocklyChanged(blocklyPanel, jsEventTriggeredChange));

		return compileNotesArrayList;
	}

	@Override protected void initGUI() {
		vibrationalEvents = new GameEventListField(mcreator, true);

		onStruckByLightning = new ProcedureSelector(this.withEntry("entity/when_struck_by_lightning"), mcreator,
				L10N.t("elementgui.living_entity.event_struck_by_lightning"), AbstractProcedureSelector.Side.SERVER,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity"));
		whenMobFalls = new ProcedureSelector(this.withEntry("entity/when_falls"), mcreator,
				L10N.t("elementgui.living_entity.event_mob_falls"), Dependency.fromString(
				"x:number/y:number/z:number/world:world/entity:entity/damagesource:damagesource"));
		whenMobDies = new ProcedureSelector(this.withEntry("entity/when_dies"), mcreator,
				L10N.t("elementgui.living_entity.event_mob_dies"), Dependency.fromString(
				"x:number/y:number/z:number/world:world/entity:entity/sourceentity:entity/immediatesourceentity:entity/damagesource:damagesource"));
		whenMobIsHurt = new ProcedureSelector(this.withEntry("entity/when_hurt"), mcreator,
				L10N.t("elementgui.living_entity.event_mob_is_hurt"), AbstractProcedureSelector.Side.SERVER, true,
				VariableTypeLoader.BuiltInTypes.LOGIC, Dependency.fromString(
				"x:number/y:number/z:number/world:world/entity:entity/sourceentity:entity/immediatesourceentity:entity/damagesource:damagesource/amount:number")).makeReturnValueOptional();
		onRightClickedOn = new ProcedureSelector(this.withEntry("entity/when_right_clicked"), mcreator,
				L10N.t("elementgui.living_entity.event_mob_right_clicked"),
				VariableTypeLoader.BuiltInTypes.ACTIONRESULTTYPE, Dependency.fromString(
				"x:number/y:number/z:number/world:world/entity:entity/sourceentity:entity/itemstack:itemstack")).makeReturnValueOptional();
		whenThisMobKillsAnother = new ProcedureSelector(this.withEntry("entity/when_kills_another"), mcreator,
				L10N.t("elementgui.living_entity.event_mob_kills_another"), Dependency.fromString(
				"x:number/y:number/z:number/world:world/entity:entity/sourceentity:entity/immediatesourceentity:entity/damagesource:damagesource"));
		onMobTickUpdate = new ProcedureSelector(this.withEntry("entity/on_tick_update"), mcreator,
				L10N.t("elementgui.living_entity.event_mob_tick_update"),
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity"));
		onPlayerCollidesWith = new ProcedureSelector(this.withEntry("entity/when_player_collides"), mcreator,
				L10N.t("elementgui.living_entity.event_player_collides_with"),
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity/sourceentity:entity"));
		onInitialSpawn = new ProcedureSelector(this.withEntry("entity/on_initial_spawn"), mcreator,
				L10N.t("elementgui.living_entity.event_initial_spawn"), AbstractProcedureSelector.Side.SERVER,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity"));

		spawningCondition = new ProcedureSelector(this.withEntry("entity/condition_natural_spawning"), mcreator,
				L10N.t("elementgui.living_entity.condition_natural_spawn"), VariableTypeLoader.BuiltInTypes.LOGIC,
				Dependency.fromString("x:number/y:number/z:number/world:world")).setDefaultName(
				L10N.t("condition.common.use_vanilla")).makeInline();
		transparentModelCondition = new LogicProcedureSelector(this.withEntry("entity/condition_is_model_transparent"),
				mcreator, L10N.t("elementgui.living_entity.condition_is_model_transparent"),
				ProcedureSelector.Side.CLIENT, L10N.checkbox("elementgui.common.enable"), 0,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity"));
		isShakingCondition = new LogicProcedureSelector(this.withEntry("entity/condition_is_shaking"), mcreator,
				L10N.t("elementgui.living_entity.condition_is_shaking"), ProcedureSelector.Side.CLIENT,
				L10N.checkbox("elementgui.common.enable"), 0,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity"));
		solidBoundingBox = new LogicProcedureSelector(this.withEntry("entity/condition_solid_bounding_box"), mcreator,
				L10N.t("elementgui.living_entity.condition_solid_bounding_box"), AbstractProcedureSelector.Side.BOTH,
				L10N.checkbox("elementgui.common.enable"), 0,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity"));
		breatheUnderwater = new LogicProcedureSelector(this.withEntry("entity/condition_can_breathe_underwater"),
				mcreator, L10N.t("elementgui.living_entity.condition_can_breathe_underwater"),
				AbstractProcedureSelector.Side.BOTH, L10N.checkbox("elementgui.common.enable"), 0,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity"));
		pushedByFluids = new LogicProcedureSelector(this.withEntry("entity/condition_fluids_can_push"), mcreator,
				L10N.t("elementgui.living_entity.condition_fluids_can_push"), AbstractProcedureSelector.Side.BOTH,
				L10N.checkbox("elementgui.common.enable"), 0,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity"));
		visualScale = new NumberProcedureSelector(this.withEntry("entity/visual_scale"), mcreator,
				L10N.t("elementgui.living_entity.visual_scale"), AbstractProcedureSelector.Side.CLIENT,
				new JSpinner(new SpinnerNumberModel(1, 0.01, 1024, 0.01)), 0,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity"));
		blockLightLevel = new NumberProcedureSelector(this.withEntry("entity/block_light_level"), mcreator,
				L10N.t("elementgui.living_entity.block_light_level"), AbstractProcedureSelector.Side.CLIENT,
				new JSpinner(new SpinnerNumberModel(15, 0, 15, 1)), 0,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity"));
		skyLightLevel = new NumberProcedureSelector(this.withEntry("entity/sky_light_level"), mcreator,
				L10N.t("elementgui.living_entity.sky_light_level"), AbstractProcedureSelector.Side.CLIENT,
				new JSpinner(new SpinnerNumberModel(15, 0, 15, 1)), 0,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity"));
		boundingBoxScale = new NumberProcedureSelector(this.withEntry("entity/bounding_box_scale"), mcreator,
				L10N.t("elementgui.living_entity.bounding_box_scale"), AbstractProcedureSelector.Side.BOTH,
				new JSpinner(new SpinnerNumberModel(1, 0.01, 1024, 0.01)), 210,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity"));
		vibrationSensitivityRadius = new NumberProcedureSelector(this.withEntry("entity/vibration_sensitivity_radius"),
				mcreator, L10N.t("elementgui.living_entity.vibration_sensitivity_radius"),
				AbstractProcedureSelector.Side.SERVER, new JSpinner(new SpinnerNumberModel(7, 0, Integer.MAX_VALUE, 1)),
				130, Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity"));
		canReceiveVibrationCondition = new ProcedureSelector(this.withEntry("entity/receive_vibration_condition"),
				mcreator, L10N.t("elementgui.living_entity.receive_vibration_condition"),
				AbstractProcedureSelector.Side.SERVER, true, VariableTypeLoader.BuiltInTypes.LOGIC,
				Dependency.fromString(
						"x:number/y:number/z:number/world:world/entity:entity/sourceentity:entity/vibrationX:number/vibrationY:number/vibrationZ:number")).setDefaultName(
				L10N.t("condition.common.true")).makeInline();
		onReceivedVibration = new ProcedureSelector(this.withEntry("entity/on_received_vibration"), mcreator,
				L10N.t("elementgui.living_entity.on_received_vibration"), AbstractProcedureSelector.Side.SERVER, true,
				Dependency.fromString(
						"x:number/y:number/z:number/world:world/entity:entity/sourceentity:entity/immediatesourceentity:entity/vibrationX:number/vibrationY:number/vibrationZ:number/distance:number")).makeInline();

		restrictionBiomes = new BiomeListField(mcreator, true);
		restrictionBiomes.setValidator(new ItemListFieldSingleTagValidator(restrictionBiomes));

		breedTriggerItems = new MCItemListField(mcreator, ElementUtil::loadBlocksAndItemsAndTags, false, true);
		entityDataList = new JEntityDataList(mcreator, this);
		entityDataList.addPropertyChangeListener("entityDataEntryRemoved", _ -> {
			animations.entityDataListChanged();
			modelLayers.entityDataListChanged();
		});
		guiBoundTo = new SingleModElementSelector(mcreator, ModElementType.GUI);
		guiBoundTo.setDefaultText(L10N.t("elementgui.common.no_gui"));

		spawnEggTexture = new TextureSelectionButton(mcreator, TextureType.ITEM, 32);

		mobModelTexture = new TextureComboBox(mcreator, TextureType.ENTITY).requireValue(
				"elementgui.living_entity.error_entity_model_needs_texture");

		guiBoundTo.addEntrySelectedListener(_ -> {
			if (!isEditingMode() && !guiBoundTo.isEmpty()) {
				String selected = guiBoundTo.getEntry();
				if (selected != null) {
					ModElement element = mcreator.getWorkspace().getModElementByName(selected);
					if (element != null) {
						GeneratableElement generatableElement = element.getGeneratableElement();
						if (generatableElement instanceof GUI) {
							inventorySize.setValue(((GUI) generatableElement).getMaxSlotID() + 1);
						}
					}
				}
			}
		});

		mobDrop = new MCItemHolder(mcreator, ElementUtil::loadBlocksAndItems);
		equipmentMainHand = new MCItemHolder(mcreator, ElementUtil::loadBlocksAndItems);
		equipmentHelmet = new MCItemHolder(mcreator, ElementUtil::loadBlocksAndItems);
		equipmentBody = new MCItemHolder(mcreator, ElementUtil::loadBlocksAndItems);
		equipmentLeggings = new MCItemHolder(mcreator, ElementUtil::loadBlocksAndItems);
		equipmentBoots = new MCItemHolder(mcreator, ElementUtil::loadBlocksAndItems);
		equipmentOffHand = new MCItemHolder(mcreator, ElementUtil::loadBlocksAndItems);
		rangedAttackItem = new MCItemHolder(mcreator, ElementUtil::loadBlocksAndItems);

		modelLayers = new JModelLayerList(mcreator, this, () -> entityDataList.getEntries());

		animations = new JEntityAnimationList(mcreator, this, () -> entityDataList.getEntries());

		JPanel pane1 = new JPanel(new BorderLayout(0, 0));
		JPanel pane2 = new JPanel(new BorderLayout(0, 0));
		JPanel pane3 = new JPanel(new BorderLayout(0, 0));
		JPanel pane4 = new JPanel(new BorderLayout(0, 0));
		JPanel pane5 = new JPanel(new BorderLayout(0, 0));
		JPanel pane6 = new JPanel(new BorderLayout(0, 0));
		JPanel pane7 = new JPanel(new BorderLayout(0, 0));
		JPanel pane8 = new JPanel(new BorderLayout(0, 0));
		JPanel animationsPane = new JPanel(new BorderLayout(0, 0));
		JPanel vibrationPane = new JPanel(new BorderLayout(0, 0));

		JPanel subpane1 = new JPanel(new GridLayout(12, 2, 0, 2));
		subpane1.setOpaque(false);

		subpane1.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/behaviour"),
				L10N.label("elementgui.living_entity.behaviour")));
		subpane1.add(mobBehaviourType);

		subpane1.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/creature_type"),
				L10N.label("elementgui.living_entity.creature_type")));
		subpane1.add(mobCreatureType);

		subpane1.add(PanelUtils.join(FlowLayout.LEFT, L10N.label("elementgui.living_entity.drop_health_xp_amount"),
				HelpUtils.helpButton(this.withEntry("entity/drop")),
				HelpUtils.helpButton(this.withEntry("entity/health")),
				HelpUtils.helpButton(this.withEntry("entity/xp_amount"))));
		subpane1.add(PanelUtils.westAndCenterElement(PanelUtils.totalCenterInPanel(mobDrop),
				PanelUtils.gridElements(1, 2, 2, 0, health, xpAmount), 8, 8));

		subpane1.add(PanelUtils.join(FlowLayout.LEFT, L10N.label("elementgui.living_entity.movement_speed_step_height"),
				HelpUtils.helpButton(this.withEntry("entity/movement_speed")),
				HelpUtils.helpButton(this.withEntry("entity/step_height"))));
		subpane1.add(PanelUtils.gridElements(1, 2, 2, 0, movementSpeed, stepHeight));

		subpane1.add(
				PanelUtils.join(FlowLayout.LEFT, L10N.label("elementgui.living_entity.follow_range_tracking_range"),
						HelpUtils.helpButton(this.withEntry("entity/follow_range")),
						HelpUtils.helpButton(this.withEntry("entity/tracking_range"))));
		subpane1.add(PanelUtils.gridElements(1, 2, 2, 0, followRange, trackingRange));

		subpane1.add(PanelUtils.join(FlowLayout.LEFT,
				L10N.label("elementgui.living_entity.attack_strenght_armor_value_knockback"),
				HelpUtils.helpButton(this.withEntry("entity/attack_strength")),
				HelpUtils.helpButton(this.withEntry("entity/armor_base_value")),
				HelpUtils.helpButton(this.withEntry("entity/attack_knockback")),
				HelpUtils.helpButton(this.withEntry("entity/knockback_resistance"))));
		subpane1.add(PanelUtils.gridElements(1, 4, 2, 0, attackStrength, armorBaseValue, attackKnockback,
				knockbackResistance));

		subpane1.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/ridable"),
				L10N.label("elementgui.living_entity.ridable")));
		subpane1.add(PanelUtils.join(FlowLayout.LEFT, 0, 8, ridable, canControlForward, canControlStrafe));

		subpane1.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/water_entity"),
				L10N.label("elementgui.living_entity.water_mob")));
		subpane1.add(waterMob);

		waterMob.addChangeListener(_ -> {
			if (!isEditingMode()) {
				breatheUnderwater.setFixedValue(waterMob.isSelected());
				pushedByFluids.setFixedValue(!waterMob.isSelected());
			}
		});

		subpane1.add(new JEmptyBox());
		subpane1.add(breatheUnderwater);

		subpane1.add(new JEmptyBox());
		subpane1.add(pushedByFluids);

		pushedByFluids.setFixedValue(true);

		subpane1.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/flying_entity"),
				L10N.label("elementgui.living_entity.flying_mob")));
		subpane1.add(flyingMob);

		subpane1.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/equipment"),
				L10N.label("elementgui.living_entity.equipment")));
		subpane1.add(PanelUtils.join(FlowLayout.LEFT, 0, 2, PanelUtils.totalCenterInPanel(
				PanelUtils.join(FlowLayout.LEFT, 2, 0, equipmentMainHand, equipmentOffHand, equipmentHelmet,
						equipmentBody, equipmentLeggings, equipmentBoots))));

		livingSound.setSound("");
		hurtSound.setSound("entity.generic.hurt");
		deathSound.setSound("entity.generic.death");

		JPanel subpanel2 = new JPanel(new GridLayout(1, 2, 0, 2));
		subpanel2.setOpaque(false);

		subpanel2.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/immunity"),
				L10N.label("elementgui.living_entity.is_immune_to")));
		subpanel2.add(
				PanelUtils.gridElements(3, 5, 0, 0, immuneToFire, immuneToArrows, immuneToFallDamage, immuneToCactus,
						immuneToDrowning, immuneToLightning, immuneToPotions, immuneToPlayer, immuneToExplosion,
						immuneToAnvil, immuneToTrident, immuneToDragonBreath, immuneToWither));

		pane1.add("Center", PanelUtils.totalCenterInPanel(PanelUtils.northAndCenterElement(subpane1, subpanel2)));

		JComponent animationsList = PanelUtils.northAndCenterElement(
				HelpUtils.wrapWithHelpButton(this.withEntry("entity/model_animations"),
						L10N.label("elementgui.living_entity.model_animations")), animations);
		animationsList.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		animationsPane.setOpaque(false);
		animationsPane.add("Center", animationsList);

		JPanel entityDataListPanel = new JPanel(new GridLayout());

		JComponent entityDataListComp = PanelUtils.northAndCenterElement(
				HelpUtils.wrapWithHelpButton(this.withEntry("entity/entity_data"),
						L10N.label("elementgui.living_entity.entity_data")), entityDataList);
		entityDataListPanel.setOpaque(false);
		entityDataListComp.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		entityDataListPanel.add(entityDataListComp);

		JPanel spo2 = new JPanel(new GridLayout(12, 2, 2, 2));

		spo2.setOpaque(false);

		spo2.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/name"),
				L10N.label("elementgui.living_entity.name")));
		spo2.add(mobName);

		spo2.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/model"),
				L10N.label("elementgui.living_entity.entity_model")));
		mobModelRow = PanelUtils.centerAndEastElement(mobModel,
				HelpUtils.wrapWithHelpButton(this.withEntry("entity/full_bright"), fullBright), 5, 0);
		spo2.add(mobModelRow);

		spo2.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/texture"),
				L10N.label("elementgui.living_entity.texture")));
		spo2.add(mobModelTexture);

		spo2.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/bounding_box"),
				L10N.label("elementgui.living_entity.bounding_box")));
		spo2.add(PanelUtils.join(FlowLayout.LEFT, 0, 0, modelWidth, new JEmptyBox(2, 2), modelHeight,
				new JEmptyBox(2, 2), modelShadowSize, new JEmptyBox(2, 2), mountedYOffset, new JEmptyBox(2, 2),
				disableCollisions));

		spo2.add(new JEmptyBox());
		spo2.add(visualScale);

		spo2.add(new JEmptyBox());
		spo2.add(boundingBoxScale);

		spo2.add(new JEmptyBox());
		spo2.add(solidBoundingBox);

		spo2.add(new JEmptyBox());
		spo2.add(transparentModelCondition);

		spo2.add(new JEmptyBox());
		spo2.add(isShakingCondition);

		ComponentUtils.deriveFont(aiBase, 16);
		ComponentUtils.deriveFont(mobModel, 16);
		ComponentUtils.deriveFont(rangedItemType, 16);

		rangedItemType.setPrototypeDisplayValue("XXXXXXXXXXXXX");

		mobModel.setRenderer(new ModelComboBoxRenderer());

		spawnEggBaseColor.setOpaque(false);
		spawnEggDotColor.setOpaque(false);

		modelWidth.setPreferredSize(new Dimension(85, 41));
		mountedYOffset.setPreferredSize(new Dimension(85, 41));
		modelHeight.setPreferredSize(new Dimension(85, 41));
		modelShadowSize.setPreferredSize(new Dimension(85, 41));

		armorBaseValue.setPreferredSize(new Dimension(0, 32));
		movementSpeed.setPreferredSize(new Dimension(0, 32));
		stepHeight.setPreferredSize(new Dimension(0, 32));
		trackingRange.setPreferredSize(new Dimension(0, 32));
		attackStrength.setPreferredSize(new Dimension(0, 32));
		attackKnockback.setPreferredSize(new Dimension(0, 32));
		knockbackResistance.setPreferredSize(new Dimension(0, 32));
		followRange.setPreferredSize(new Dimension(0, 32));
		health.setPreferredSize(new Dimension(0, 32));
		xpAmount.setPreferredSize(new Dimension(0, 32));

		rangedAttackInterval.setPreferredSize(new Dimension(85, 32));
		rangedAttackRadius.setPreferredSize(new Dimension(85, 32));

		mobModel.addActionListener(_ -> {
			if (disableMobModelCheckBoxListener)
				return;

			if (biped.equals(mobModel.getSelectedItem())) {
				modelWidth.setValue(0.6);
				modelHeight.setValue(1.8);
			} else if (chicken.equals(mobModel.getSelectedItem())) {
				modelWidth.setValue(0.4);
				modelHeight.setValue(0.7);
			} else if (cod.equals(mobModel.getSelectedItem())) {
				modelWidth.setValue(0.5);
				modelHeight.setValue(0.3);
			} else if (cow.equals(mobModel.getSelectedItem())) {
				modelWidth.setValue(0.9);
				modelHeight.setValue(1.4);
			} else if (creeper.equals(mobModel.getSelectedItem())) {
				modelWidth.setValue(0.6);
				modelHeight.setValue(1.7);
			} else if (ghast.equals(mobModel.getSelectedItem())) {
				modelWidth.setValue(1.0);
				modelHeight.setValue(1.0);
			} else if (ocelot.equals(mobModel.getSelectedItem())) {
				modelWidth.setValue(0.6);
				modelHeight.setValue(0.7);
			} else if (pig.equals(mobModel.getSelectedItem())) {
				modelWidth.setValue(0.9);
				modelHeight.setValue(0.9);
			} else if (piglin.equals(mobModel.getSelectedItem())) {
				modelWidth.setValue(0.6);
				modelHeight.setValue(1.95);
			} else if (salmon.equals(mobModel.getSelectedItem())) {
				modelWidth.setValue(0.7);
				modelHeight.setValue(0.4);
			} else if (slime.equals(mobModel.getSelectedItem())) {
				modelWidth.setValue(1.0);
				modelHeight.setValue(1.0);
			} else if (spider.equals(mobModel.getSelectedItem())) {
				modelWidth.setValue(1.4);
				modelHeight.setValue(0.9);
			} else if (villager.equals(mobModel.getSelectedItem())) {
				modelWidth.setValue(0.6);
				modelHeight.setValue(1.95);
			} else if (silverfish.equals(mobModel.getSelectedItem())) {
				modelWidth.setValue(0.4);
				modelHeight.setValue(0.3);
			} else if (witch.equals(mobModel.getSelectedItem())) {
				modelWidth.setValue(0.6);
				modelHeight.setValue(1.95);
			}
		});

		spo2.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/spawn_egg_options"),
				L10N.label("elementgui.living_entity.spawn_egg_options")));
		spo2.add(PanelUtils.westAndCenterElement(PanelUtils.totalCenterInPanel(
						PanelUtils.join(FlowLayout.LEFT, 0, 0, hasSpawnEgg, new JEmptyBox(5, 2), spawnEggTexture,
								new JEmptyBox(5, 2), spawnEggBaseColor, new JEmptyBox(2, 2), spawnEggDotColor)), creativeTabs,
				5, 0));

		hasSpawnEgg.addActionListener(_ -> refreshEggProperties());

		spo2.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/boss_entity"),
				L10N.label("elementgui.living_entity.mob_boss")));
		spo2.add(PanelUtils.join(FlowLayout.LEFT, 0, 0, isBoss, new JEmptyBox(5, 5), bossBarColor, new JEmptyBox(5, 5),
				bossBarType));

		spo2.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/label"),
				L10N.label("elementgui.living_entity.label")));
		spo2.add(mobLabel);

		ComponentUtils.deriveFont(mobLabel, 16);

		pane2.setOpaque(false);
		visualOptions = spo2;
		fullBright.addActionListener(_ -> refreshFullBrightOptions());
		refreshFullBrightOptions();

		pane2.add("Center", PanelUtils.totalCenterInPanel(spo2));

		JComponent layerList = PanelUtils.northAndCenterElement(
				HelpUtils.wrapWithHelpButton(this.withEntry("entity/model_layers"),
						L10N.label("elementgui.living_entity.model_layers")), modelLayers);

		layerList.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		pane8.setOpaque(false);
		pane8.add(layerList);

		JPanel spo6 = new JPanel(new GridLayout(5, 2, 2, 2));
		spo6.setOpaque(false);

		spo6.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/sound"),
				L10N.label("elementgui.living_entity.sound")));
		spo6.add(livingSound);

		spo6.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/step_sound"),
				L10N.label("elementgui.living_entity.step_sound")));
		spo6.add(stepSound);

		spo6.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/hurt_sound"),
				L10N.label("elementgui.living_entity.hurt_sound")));
		spo6.add(hurtSound);

		spo6.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/death_sound"),
				L10N.label("elementgui.living_entity.death_sound")));
		spo6.add(deathSound);

		spo6.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/raid_celebration_sound"),
				L10N.label("elementgui.living_entity.raid_celebration_sound")));
		spo6.add(raidCelebrationSound);

		pane6.setOpaque(false);
		pane6.add("Center", PanelUtils.totalCenterInPanel(spo6));

		JPanel aitop = new JPanel(new GridLayout(3, 1, 0, 2));
		aitop.setOpaque(false);
		aitop.add(PanelUtils.join(FlowLayout.LEFT,
				HelpUtils.wrapWithHelpButton(this.withEntry("entity/enable_ai"), hasAI)));

		aitop.add(PanelUtils.join(FlowLayout.LEFT,
				HelpUtils.wrapWithHelpButton(this.withEntry("entity/breedable"), breedable), breedTriggerItems,
				tameable));

		breedTriggerItems.setPreferredSize(new Dimension(230, 32));

		aitop.add(PanelUtils.join(FlowLayout.LEFT, new JEmptyBox(5, 5),
				HelpUtils.wrapWithHelpButton(this.withEntry("entity/base"),
						L10N.label("elementgui.living_entity.mob_base")), aiBase));

		aiBase.setPreferredSize(new Dimension(250, 32));
		aiBase.addActionListener(_ -> {
			if (editorReady)
				regenerateBlockAssemblies(false);
		});

		JPanel aitopoveral = new JPanel(new BorderLayout(5, 0));
		aitopoveral.setOpaque(false);

		aitopoveral.add("West", aitop);

		aitopoveral.add("Center", PanelUtils.join(FlowLayout.LEFT,
				HelpUtils.wrapWithHelpButton(this.withEntry("entity/do_ranged_attacks"), ranged), rangedItemType,
				rangedAttackItem, rangedAttackInterval, rangedAttackRadius));

		rangedItemType.addActionListener(_ -> enableOrDisableFields());

		ComponentUtils.makeSection(aitopoveral, L10N.t("elementgui.living_entity.ai_parameters"));

		JPanel aipan = new JPanel(new BorderLayout(0, 2));
		aipan.setOpaque(false);

		externalBlocks = BlocklyLoader.INSTANCE.getBlockLoader(BlocklyEditorType.AI_TASK).getDefinedBlocks();

		blocklyPanel = new BlocklyPanel(mcreator, BlocklyEditorType.AI_TASK);
		blocklyPanel.addTaskToRunAfterLoaded(() -> {
			InternalBlocksLoader.loadBlocksAndCategoriesInPanel(blocklyPanel);
			DynamicBlockLoader.loadBlocksAndCategoriesInPanel(blocklyPanel);
			BlocklyLoader.INSTANCE.getBlockLoader(BlocklyEditorType.AI_TASK)
					.loadBlocksAndCategoriesInPanel(blocklyPanel, ToolboxType.AI_BUILDER);
			blocklyPanel.addChangeListener(
					_ -> new Thread(() -> regenerateBlockAssemblies(true), "AITasksRegenerate").start());
		});
		if (!isEditingMode()) {
			blocklyPanel.setInitialXML(AnnotationUtils.getBlocklyXMLDefaultValue(LivingEntity.class, "aixml"));
		}

		aipan.add("North", aitopoveral);

		JPanel bpb = new JPanel(new BorderLayout());
		bpb.setOpaque(false);
		ComponentUtils.makeSection(bpb, L10N.t("elementgui.living_entity.ai_tasks"));
		BlocklyEditorToolbar blocklyEditorToolbar = new BlocklyEditorToolbar(mcreator, BlocklyEditorType.AI_TASK,
				blocklyPanel);
		blocklyEditorToolbar.setTemplateLibButtonWidth(155);
		bpb.add("North", blocklyEditorToolbar);
		bpb.add("Center", blocklyPanel);
		bpb.add("South", compileNotesPanel);

		aipan.add("Center", bpb);

		blocklyPanel.setPreferredSize(new Dimension(150, 150));

		pane3.add("Center", ComponentUtils.applyPadding(aipan, 10, true, true, true, true));

		hasAI.setSelected(true);

		mobBehaviourType.addActionListener(_ -> enableOrDisableFields());
		breedable.addActionListener(_ -> enableOrDisableFields());
		isBoss.addActionListener(_ -> enableOrDisableFields());

		pane3.setOpaque(false);

		JPanel events = new JPanel(new GridLayout(3, 4, 5, 5));
		events.add(onStruckByLightning);
		events.add(whenMobFalls);
		events.add(whenMobDies);
		events.add(whenMobIsHurt);
		events.add(onRightClickedOn);
		events.add(whenThisMobKillsAnother);
		events.add(onMobTickUpdate);
		events.add(onPlayerCollidesWith);
		events.add(onInitialSpawn);
		events.setOpaque(false);
		pane4.add("Center", PanelUtils.totalCenterInPanel(events));
		pane4.setOpaque(false);

		JPanel selp = new JPanel(new GridLayout(8, 2, 30, 2));
		selp.setOpaque(false);

		ComponentUtils.deriveFont(mobName, 16);

		spawnThisMob.setSelected(true);
		doesDespawnWhenIdle.setSelected(true);

		hasSpawnEgg.setSelected(true);

		selp.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/enable_spawning"),
				L10N.label("elementgui.living_entity.enable_mob_spawning")));
		selp.add(spawnThisMob);

		spawnThisMob.addActionListener(_ -> refreshSpawnProperties());

		selp.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/despawn_idle"),
				L10N.label("elementgui.living_entity.despawn_idle")));
		selp.add(doesDespawnWhenIdle);

		selp.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/spawn_weight"),
				L10N.label("elementgui.living_entity.spawn_weight")));
		selp.add(spawningProbability);

		selp.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/spawn_type"),
				L10N.label("elementgui.living_entity.spawn_type")));
		selp.add(mobSpawningType);

		selp.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/spawn_group_size"),
				L10N.label("elementgui.living_entity.spawn_group_size")));
		selp.add(numberOfMobsPerGroup);

		selp.add(HelpUtils.wrapWithHelpButton(this.withEntry("common/restrict_to_biomes"),
				L10N.label("elementgui.living_entity.restrict_to_biomes")));
		selp.add(restrictionBiomes);

		selp.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/spawn_in_dungeons"),
				L10N.label("elementgui.living_entity.does_spawn_in_dungeons")));
		selp.add(spawnInDungeons);

		selp.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/raid_spawns_counts"),
				L10N.label("elementgui.living_entity.raid_spawns_counts")));
		selp.add(PanelUtils.gridElements(1, -1, 2, 2, raidSpawnsCount[0], raidSpawnsCount[1], raidSpawnsCount[2],
				raidSpawnsCount[3], raidSpawnsCount[4], raidSpawnsCount[5], raidSpawnsCount[6]));

		for (JSpinner spinner : raidSpawnsCount)
			spinner.setPreferredSize(new Dimension(40, 0));

		JComponent selpcont = PanelUtils.northAndCenterElement(selp, PanelUtils.gridElements(1, 2, 30, 2,
				PanelUtils.join(FlowLayout.LEFT, 5, 0, L10N.label("elementgui.living_entity.spawn_general_condition")),
				spawningCondition), 5, 5);

		pane5.add("Center", PanelUtils.totalCenterInPanel(selpcont));

		pane5.setOpaque(false);

		JPanel props = new JPanel(new GridLayout(3, 2, 35, 2));
		props.setOpaque(false);

		props.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/bind_gui"),
				L10N.label("elementgui.living_entity.bind_to_gui")));
		props.add(guiBoundTo);

		guiBoundTo.addEntrySelectedListener(_ -> refreshGUIProperties());
		refreshGUIProperties();

		props.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/inventory_size"),
				L10N.label("elementgui.living_entity.inventory_size")));
		props.add(inventorySize);

		props.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/inventory_stack_size"),
				L10N.label("elementgui.common.max_stack_size")));
		props.add(inventoryStackSize);

		pane7.add(PanelUtils.totalCenterInPanel(props));
		pane7.setOpaque(false);

		JPanel vibrationProps = new JPanel(new GridLayout(2, 2, 0, 2));
		vibrationProps.setOpaque(false);

		sensitiveToVibration.addActionListener(_ -> enableOrDisableFields());

		vibrationProps.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/sensitive_to_vibration"),
				L10N.label("elementgui.living_entity.sensitive_to_vibration")));
		vibrationProps.add(sensitiveToVibration);

		vibrationProps.add(HelpUtils.wrapWithHelpButton(this.withEntry("entity/vibrational_events"),
				L10N.label("elementgui.living_entity.vibrational_events")));
		vibrationProps.add(vibrationalEvents);

		vibrationalEvents.setPreferredSize(new Dimension(280, 0));

		JPanel vibrationEvents = new JPanel(new BorderLayout(0, 2));
		JPanel vibrationEventsBottom = new JPanel(new GridLayout(2, 1, 0, 2));

		vibrationEventsBottom.setOpaque(false);
		vibrationEventsBottom.add(canReceiveVibrationCondition);
		vibrationEventsBottom.add(onReceivedVibration);

		vibrationEvents.setOpaque(false);
		vibrationEvents.add("North", vibrationSensitivityRadius);
		vibrationEvents.add("Center", vibrationEventsBottom);

		JComponent vibrationMerger = PanelUtils.northAndCenterElement(vibrationProps, vibrationEvents, 2, 2);
		vibrationPane.add("Center", PanelUtils.totalCenterInPanel(vibrationMerger));
		vibrationPane.setOpaque(false);

		pane1.setOpaque(false);

		addPage(L10N.t("elementgui.living_entity.page_visual"), pane2).validate(mobModelTexture).validate(mobName);
		addPage(L10N.t("elementgui.living_entity.page_entity_data"), entityDataListPanel, false);
		addPage(L10N.t("elementgui.living_entity.page_model_layers"), pane8, false).lazyValidate(
				modelLayers::getValidationResult);
		addPage(L10N.t("elementgui.living_entity.page_animations"), animationsPane, false);
		addPage(L10N.t("elementgui.living_entity.page_behaviour"), pane1);
		addPage(L10N.t("elementgui.living_entity.page_sound"), pane6);
		addPage(L10N.t("elementgui.common.page_inventory"), pane7);
		addPage(L10N.t("elementgui.living_entity.page_vibration"), vibrationPane);
		addPage(L10N.t("elementgui.common.page_triggers"), pane4);
		addPage(L10N.t("elementgui.living_entity.page_ai_and_goals"), pane3).lazyValidate(
				BlocklyAggregatedValidationResult.blocklyValidator(this,
						compileNote -> "Living entity AI builder: " + compileNote));
		addPage(L10N.t("elementgui.living_entity.page_spawning"), pane5).validate(restrictionBiomes);

		if (!isEditingMode()) {
			creativeTabs.setListElements(List.of(new TabEntry(mcreator.getWorkspace(), "MISC")));

			String readableNameFromModElement = StringUtils.machineToReadableName(modElement.getName());
			mobName.setText(readableNameFromModElement);
		}

		enableOrDisableFields();

		editorReady = true;
	}

	private void refreshGUIProperties() {
		boolean isGuiBoundToEmpty = !guiBoundTo.isEmpty();

		inventorySize.setEnabled(isGuiBoundToEmpty);
		inventoryStackSize.setEnabled(isGuiBoundToEmpty);
	}

	private void refreshSpawnProperties() {
		boolean canSpawn = spawnThisMob.isSelected();

		numberOfMobsPerGroup.setEnabled(canSpawn);
		mobSpawningType.setEnabled(canSpawn);
		restrictionBiomes.setEnabled(canSpawn);
		spawningCondition.setEnabled(canSpawn);
		spawningProbability.setEnabled(canSpawn);
	}

	private void refreshEggProperties() {
		boolean isSelected = hasSpawnEgg.isSelected();

		spawnEggBaseColor.setEnabled(isSelected);
		spawnEggDotColor.setEnabled(isSelected);
		spawnEggTexture.setEnabled(isSelected);
		creativeTabs.setEnabled(isSelected);
	}

	@Override public void reloadDataLists() {
		disableMobModelCheckBoxListener = true;

		super.reloadDataLists();

		AbstractProcedureSelector.ReloadContext context = AbstractProcedureSelector.ReloadContext.create(
				mcreator.getWorkspace());

		onStruckByLightning.refreshListKeepSelected(context);
		whenMobFalls.refreshListKeepSelected(context);
		whenMobDies.refreshListKeepSelected(context);
		whenMobIsHurt.refreshListKeepSelected(context);
		onRightClickedOn.refreshListKeepSelected(context);
		whenThisMobKillsAnother.refreshListKeepSelected(context);
		onMobTickUpdate.refreshListKeepSelected(context);
		onPlayerCollidesWith.refreshListKeepSelected(context);
		onInitialSpawn.refreshListKeepSelected(context);

		spawningCondition.refreshListKeepSelected(context);
		transparentModelCondition.refreshListKeepSelected(context);
		isShakingCondition.refreshListKeepSelected(context);
		solidBoundingBox.refreshListKeepSelected(context);
		breatheUnderwater.refreshListKeepSelected(context);
		pushedByFluids.refreshListKeepSelected(context);
		visualScale.refreshListKeepSelected(context);
		blockLightLevel.refreshListKeepSelected(context);
		skyLightLevel.refreshListKeepSelected(context);
		boundingBoxScale.refreshListKeepSelected(context);

		modelLayers.reloadDataLists();

		animations.reloadDataLists();

		mobModelTexture.reload();

		vibrationSensitivityRadius.refreshListKeepSelected(context);
		canReceiveVibrationCondition.refreshListKeepSelected(context);
		onReceivedVibration.refreshListKeepSelected(context);

		ComboBoxUtil.updateComboBoxContents(mobModel, ListUtils.merge(Arrays.asList(builtinmobmodels),
				Model.getModels(mcreator.getWorkspace()).stream()
						.filter(el -> el.getType() == Model.Type.JAVA || el.getType() == Model.Type.MCREATOR)
						.collect(Collectors.toList())));

		ComboBoxUtil.updateComboBoxContents(rangedItemType, ListUtils.merge(Collections.singleton("Default item"),
				mcreator.getWorkspace().getModElementsByType(ModElementType.PROJECTILE).stream()
						.map(ModElement::getName).collect(Collectors.toList())), "Default item");

		disableMobModelCheckBoxListener = false;
	}

	private void refreshFullBrightOptions() {
		setVisualRowShown(mobModelRow, blockLightLevelLabel, blockLightLevel, fullBright.isSelected());
		setVisualRowShown(blockLightLevel, skyLightLevelLabel, skyLightLevel, fullBright.isSelected());
	}

	private void setVisualRowShown(JComponent after, JComponent label, JComponent component, boolean shown) {
		if (shown == (component.getParent() == visualOptions))
			return;
		if (shown) {
			int index = Arrays.asList(visualOptions.getComponents()).indexOf(after) + 1;
			visualOptions.add(component, index);
			visualOptions.add(label, index);
		} else {
			visualOptions.remove(label);
			visualOptions.remove(component);
		}
		GridLayout layout = (GridLayout) visualOptions.getLayout();
		visualOptions.setLayout(
				new GridLayout(visualOptions.getComponentCount() / 2, 2, layout.getHgap(), layout.getVgap()));
		visualOptions.revalidate();
		visualOptions.repaint();
	}

	private void enableOrDisableFields() {
		boolean isRaider = "Raider".equals(mobBehaviourType.getSelectedItem());
		if (isRaider) {
			breedable.setSelected(false);
			aiBase.setSelectedItem("(none)");
		}

		raidCelebrationSound.setEnabled(isRaider);
		for (JSpinner spinner : raidSpawnsCount)
			spinner.setEnabled(isRaider);
		breedable.setEnabled(!isRaider);
		aiBase.setEnabled(!isRaider);
		tameable.setEnabled(!isRaider);

		if (breedable.isSelected()) {
			hasAI.setSelected(true);
			hasAI.setEnabled(false);
			breedTriggerItems.setEnabled(true);
			tameable.setEnabled(true);
			aiBase.setEnabled(false);
			aiBase.setSelectedItem("(none)");
		} else {
			hasAI.setEnabled(true);
			breedTriggerItems.setEnabled(false);
			tameable.setEnabled(false);
			aiBase.setEnabled(true);
		}

		boolean isBossSelected = isBoss.isSelected();

		bossBarColor.setEnabled(isBossSelected);
		bossBarType.setEnabled(isBossSelected);

		rangedAttackItem.setEnabled("Default item".equals(rangedItemType.getSelectedItem()));

		boolean isSensitiveToVibration = sensitiveToVibration.isSelected();

		vibrationSensitivityRadius.setEnabled(isSensitiveToVibration);
		vibrationalEvents.setEnabled(isSensitiveToVibration);
		canReceiveVibrationCondition.setEnabled(isSensitiveToVibration);
		onReceivedVibration.setEnabled(isSensitiveToVibration);

		refreshEggProperties();
		refreshSpawnProperties();
		refreshGUIProperties();
	}

	@Override public void openInEditingMode(LivingEntity livingEntity) {
		disableMobModelCheckBoxListener = true;
		editorReady = false;

		mobName.setText(livingEntity.mobName);
		mobModelTexture.setTextureFromTextureName(livingEntity.mobModelTexture);
		transparentModelCondition.setSelectedProcedure(livingEntity.transparentModelCondition);
		isShakingCondition.setSelectedProcedure(livingEntity.isShakingCondition);
		solidBoundingBox.setSelectedProcedure(livingEntity.solidBoundingBox);
		visualScale.setSelectedProcedure(livingEntity.visualScale);
		boundingBoxScale.setSelectedProcedure(livingEntity.boundingBoxScale);
		fullBright.setSelected(livingEntity.fullBright);
		if (livingEntity.blockLightLevel != null)
			blockLightLevel.setSelectedProcedure(livingEntity.blockLightLevel);
		if (livingEntity.skyLightLevel != null)
			skyLightLevel.setSelectedProcedure(livingEntity.skyLightLevel);
		refreshFullBrightOptions();
		mobSpawningType.setSelectedItem(livingEntity.mobSpawningType.getUnmappedValue());
		rangedItemType.setSelectedItem(livingEntity.rangedItemType);
		hasSpawnEgg.setSelected(livingEntity.hasSpawnEgg);
		spawnEggBaseColor.setColor(livingEntity.spawnEggBaseColor);
		spawnEggDotColor.setColor(livingEntity.spawnEggDotColor);
		spawnEggTexture.setTexture(livingEntity.spawnEggTexture);
		mobLabel.setText(livingEntity.mobLabel);
		onStruckByLightning.setSelectedProcedure(livingEntity.onStruckByLightning);
		whenMobFalls.setSelectedProcedure(livingEntity.whenMobFalls);
		whenMobDies.setSelectedProcedure(livingEntity.whenMobDies);
		whenMobIsHurt.setSelectedProcedure(livingEntity.whenMobIsHurt);
		onRightClickedOn.setSelectedProcedure(livingEntity.onRightClickedOn);
		whenThisMobKillsAnother.setSelectedProcedure(livingEntity.whenThisMobKillsAnother);
		onMobTickUpdate.setSelectedProcedure(livingEntity.onMobTickUpdate);
		onPlayerCollidesWith.setSelectedProcedure(livingEntity.onPlayerCollidesWith);
		onInitialSpawn.setSelectedProcedure(livingEntity.onInitialSpawn);
		mobBehaviourType.setSelectedItem(livingEntity.mobBehaviourType);
		mobCreatureType.setSelectedItem(livingEntity.mobCreatureType);
		attackStrength.setValue(livingEntity.attackStrength);
		attackKnockback.setValue(livingEntity.attackKnockback);
		knockbackResistance.setValue(livingEntity.knockbackResistance);
		movementSpeed.setValue(livingEntity.movementSpeed);
		stepHeight.setValue(livingEntity.stepHeight);
		mobDrop.setBlock(livingEntity.mobDrop);
		equipmentMainHand.setBlock(livingEntity.equipmentMainHand);
		equipmentHelmet.setBlock(livingEntity.equipmentHelmet);
		equipmentBody.setBlock(livingEntity.equipmentBody);
		equipmentLeggings.setBlock(livingEntity.equipmentLeggings);
		equipmentBoots.setBlock(livingEntity.equipmentBoots);
		health.setValue(livingEntity.health);
		trackingRange.setValue(livingEntity.trackingRange);
		followRange.setValue(livingEntity.followRange);
		immuneToFire.setSelected(livingEntity.immuneToFire);
		immuneToArrows.setSelected(livingEntity.immuneToArrows);
		immuneToFallDamage.setSelected(livingEntity.immuneToFallDamage);
		immuneToCactus.setSelected(livingEntity.immuneToCactus);
		immuneToDrowning.setSelected(livingEntity.immuneToDrowning);
		immuneToLightning.setSelected(livingEntity.immuneToLightning);
		immuneToPotions.setSelected(livingEntity.immuneToPotions);
		immuneToPlayer.setSelected(livingEntity.immuneToPlayer);
		immuneToExplosion.setSelected(livingEntity.immuneToExplosion);
		immuneToTrident.setSelected(livingEntity.immuneToTrident);
		immuneToAnvil.setSelected(livingEntity.immuneToAnvil);
		immuneToWither.setSelected(livingEntity.immuneToWither);
		immuneToDragonBreath.setSelected(livingEntity.immuneToDragonBreath);
		xpAmount.setValue(livingEntity.xpAmount);
		livingSound.setSound(livingEntity.livingSound);
		hurtSound.setSound(livingEntity.hurtSound);
		deathSound.setSound(livingEntity.deathSound);
		stepSound.setSound(livingEntity.stepSound);
		raidCelebrationSound.setSound(livingEntity.raidCelebrationSound);
		hasAI.setSelected(livingEntity.hasAI);
		isBoss.setSelected(livingEntity.isBoss);
		disableCollisions.setSelected(livingEntity.disableCollisions);
		aiBase.setSelectedItem(livingEntity.aiBase);
		spawningProbability.setValue(livingEntity.spawningProbability);
		numberOfMobsPerGroup.setMinValue(livingEntity.minNumberOfMobsPerGroup);
		numberOfMobsPerGroup.setMaxValue(livingEntity.maxNumberOfMobsPerGroup);
		spawnInDungeons.setSelected(livingEntity.spawnInDungeons);
		restrictionBiomes.setListElements(livingEntity.restrictionBiomes);
		spawningCondition.setSelectedProcedure(livingEntity.spawningCondition);
		breedTriggerItems.setListElements(livingEntity.breedTriggerItems);
		bossBarColor.setSelectedItem(livingEntity.bossBarColor);
		bossBarType.setSelectedItem(livingEntity.bossBarType);
		equipmentOffHand.setBlock(livingEntity.equipmentOffHand);
		ridable.setSelected(livingEntity.ridable);
		canControlStrafe.setSelected(livingEntity.canControlStrafe);
		canControlForward.setSelected(livingEntity.canControlForward);
		breedable.setSelected(livingEntity.breedable);
		tameable.setSelected(livingEntity.tameable);
		ranged.setSelected(livingEntity.ranged);
		rangedAttackItem.setBlock(livingEntity.rangedAttackItem);
		rangedAttackInterval.setValue(livingEntity.rangedAttackInterval);
		rangedAttackRadius.setValue(livingEntity.rangedAttackRadius);
		spawnThisMob.setSelected(livingEntity.spawnThisMob);
		doesDespawnWhenIdle.setSelected(livingEntity.doesDespawnWhenIdle);
		modelWidth.setValue(livingEntity.modelWidth);
		modelHeight.setValue(livingEntity.modelHeight);
		mountedYOffset.setValue(livingEntity.mountedYOffset);
		modelShadowSize.setValue(livingEntity.modelShadowSize);
		armorBaseValue.setValue(livingEntity.armorBaseValue);
		waterMob.setSelected(livingEntity.waterMob);
		breatheUnderwater.setSelectedProcedure(livingEntity.breatheUnderwater);
		pushedByFluids.setSelectedProcedure(livingEntity.pushedByFluids);
		flyingMob.setSelected(livingEntity.flyingMob);
		guiBoundTo.setEntry(livingEntity.guiBoundTo);
		inventorySize.setValue(livingEntity.inventorySize);
		inventoryStackSize.setValue(livingEntity.inventoryStackSize);
		for (int i = 0; i < livingEntity.raidSpawnsCount.length; i++)
			raidSpawnsCount[i].setValue(livingEntity.raidSpawnsCount[i]);

		entityDataList.setEntries(livingEntity.entityDataEntries);
		animations.setEntries(
				livingEntity.animations); // load after data entries, because animations can use data entries
		modelLayers.setEntries(
				livingEntity.modelLayers); // load after data entries, because layers can use data entries

		creativeTabs.setListElements(livingEntity.creativeTabs);
		sensitiveToVibration.setSelected(livingEntity.sensitiveToVibration);
		vibrationSensitivityRadius.setSelectedProcedure(livingEntity.vibrationSensitivityRadius);
		vibrationalEvents.setListElements(livingEntity.vibrationalEvents);
		canReceiveVibrationCondition.setSelectedProcedure(livingEntity.canReceiveVibrationCondition);
		onReceivedVibration.setSelectedProcedure(livingEntity.onReceivedVibration);

		Model model = livingEntity.getEntityModel();
		if (model != null)
			mobModel.setSelectedItem(model);

		blocklyPanel.setInitialXML(livingEntity.aixml);

		enableOrDisableFields();

		disableMobModelCheckBoxListener = false;
		editorReady = true;
	}

	@Override public LivingEntity getElementFromGUI() {
		LivingEntity livingEntity = new LivingEntity(modElement);
		livingEntity.mobName = mobName.getText();
		livingEntity.mobLabel = mobLabel.getText();
		livingEntity.mobModelTexture = mobModelTexture.getTextureName();
		livingEntity.transparentModelCondition = transparentModelCondition.getSelectedProcedure();
		livingEntity.isShakingCondition = isShakingCondition.getSelectedProcedure();
		livingEntity.solidBoundingBox = solidBoundingBox.getSelectedProcedure();
		livingEntity.visualScale = visualScale.getSelectedProcedure();
		livingEntity.boundingBoxScale = boundingBoxScale.getSelectedProcedure();
		livingEntity.fullBright = fullBright.isSelected();
		livingEntity.blockLightLevel = blockLightLevel.getSelectedProcedure();
		livingEntity.skyLightLevel = skyLightLevel.getSelectedProcedure();
		livingEntity.hasSpawnEgg = hasSpawnEgg.isSelected();
		livingEntity.spawnEggBaseColor = spawnEggBaseColor.getColor();
		livingEntity.spawnEggDotColor = spawnEggDotColor.getColor();
		livingEntity.spawnEggTexture = spawnEggTexture.getTextureHolder();
		livingEntity.disableCollisions = disableCollisions.isSelected();
		livingEntity.isBoss = isBoss.isSelected();
		livingEntity.bossBarColor = (String) bossBarColor.getSelectedItem();
		livingEntity.bossBarType = (String) bossBarType.getSelectedItem();
		livingEntity.equipmentMainHand = equipmentMainHand.getBlock();
		livingEntity.equipmentOffHand = equipmentOffHand.getBlock();
		livingEntity.equipmentHelmet = equipmentHelmet.getBlock();
		livingEntity.equipmentBody = equipmentBody.getBlock();
		livingEntity.equipmentLeggings = equipmentLeggings.getBlock();
		livingEntity.equipmentBoots = equipmentBoots.getBlock();
		livingEntity.mobBehaviourType = (String) mobBehaviourType.getSelectedItem();
		livingEntity.mobCreatureType = (String) mobCreatureType.getSelectedItem();
		livingEntity.attackStrength = (int) attackStrength.getValue();
		livingEntity.attackKnockback = (double) attackKnockback.getValue();
		livingEntity.knockbackResistance = (double) knockbackResistance.getValue();
		livingEntity.movementSpeed = (double) movementSpeed.getValue();
		livingEntity.stepHeight = (double) stepHeight.getValue();
		livingEntity.health = (int) health.getValue();
		livingEntity.trackingRange = (int) trackingRange.getValue();
		livingEntity.followRange = (int) followRange.getValue();
		livingEntity.immuneToFire = immuneToFire.isSelected();
		livingEntity.immuneToArrows = immuneToArrows.isSelected();
		livingEntity.immuneToFallDamage = immuneToFallDamage.isSelected();
		livingEntity.immuneToCactus = immuneToCactus.isSelected();
		livingEntity.immuneToDrowning = immuneToDrowning.isSelected();
		livingEntity.immuneToLightning = immuneToLightning.isSelected();
		livingEntity.immuneToPotions = immuneToPotions.isSelected();
		livingEntity.immuneToPlayer = immuneToPlayer.isSelected();
		livingEntity.immuneToExplosion = immuneToExplosion.isSelected();
		livingEntity.immuneToTrident = immuneToTrident.isSelected();
		livingEntity.immuneToAnvil = immuneToAnvil.isSelected();
		livingEntity.immuneToWither = immuneToWither.isSelected();
		livingEntity.immuneToDragonBreath = immuneToDragonBreath.isSelected();
		livingEntity.xpAmount = (int) xpAmount.getValue();
		livingEntity.ridable = ridable.isSelected();
		livingEntity.canControlForward = canControlForward.isSelected();
		livingEntity.canControlStrafe = canControlStrafe.isSelected();
		livingEntity.mobDrop = mobDrop.getBlock();
		livingEntity.livingSound = livingSound.getSound();
		livingEntity.hurtSound = hurtSound.getSound();
		livingEntity.deathSound = deathSound.getSound();
		livingEntity.stepSound = stepSound.getSound();
		livingEntity.raidCelebrationSound = raidCelebrationSound.getSound();
		livingEntity.spawningCondition = spawningCondition.getSelectedProcedure();
		livingEntity.onStruckByLightning = onStruckByLightning.getSelectedProcedure();
		livingEntity.whenMobFalls = whenMobFalls.getSelectedProcedure();
		livingEntity.whenMobDies = whenMobDies.getSelectedProcedure();
		livingEntity.whenMobIsHurt = whenMobIsHurt.getSelectedProcedure();
		livingEntity.onRightClickedOn = onRightClickedOn.getSelectedProcedure();
		livingEntity.whenThisMobKillsAnother = whenThisMobKillsAnother.getSelectedProcedure();
		livingEntity.onMobTickUpdate = onMobTickUpdate.getSelectedProcedure();
		livingEntity.onPlayerCollidesWith = onPlayerCollidesWith.getSelectedProcedure();
		livingEntity.onInitialSpawn = onInitialSpawn.getSelectedProcedure();
		livingEntity.hasAI = hasAI.isSelected();
		livingEntity.aiBase = aiBase.getSelectedItem();
		livingEntity.aixml = blocklyPanel.getXML();
		livingEntity.breedable = breedable.isSelected();
		livingEntity.tameable = tameable.isSelected();
		livingEntity.breedTriggerItems = breedTriggerItems.getListElements();
		livingEntity.ranged = ranged.isSelected();
		livingEntity.rangedAttackItem = rangedAttackItem.getBlock();
		livingEntity.rangedAttackInterval = (int) rangedAttackInterval.getValue();
		livingEntity.rangedAttackRadius = (double) rangedAttackRadius.getValue();
		livingEntity.spawnThisMob = spawnThisMob.isSelected();
		livingEntity.doesDespawnWhenIdle = doesDespawnWhenIdle.isSelected();
		livingEntity.spawningProbability = (int) spawningProbability.getValue();
		livingEntity.mobSpawningType = new MobSpawnType(modElement.getWorkspace(),
				(String) mobSpawningType.getSelectedItem());
		livingEntity.rangedItemType = rangedItemType.getSelectedItem();
		livingEntity.minNumberOfMobsPerGroup = numberOfMobsPerGroup.getIntMinValue();
		livingEntity.maxNumberOfMobsPerGroup = numberOfMobsPerGroup.getIntMaxValue();
		livingEntity.restrictionBiomes = restrictionBiomes.getListElements();
		livingEntity.spawnInDungeons = spawnInDungeons.isSelected();
		livingEntity.modelWidth = (double) modelWidth.getValue();
		livingEntity.modelHeight = (double) modelHeight.getValue();
		livingEntity.mountedYOffset = (double) mountedYOffset.getValue();
		livingEntity.modelShadowSize = (double) modelShadowSize.getValue();
		livingEntity.armorBaseValue = (double) armorBaseValue.getValue();
		livingEntity.mobModelName = Objects.requireNonNull(mobModel.getSelectedItem()).getReadableName();
		livingEntity.waterMob = waterMob.isSelected();
		livingEntity.breatheUnderwater = breatheUnderwater.getSelectedProcedure();
		livingEntity.pushedByFluids = pushedByFluids.getSelectedProcedure();
		livingEntity.flyingMob = flyingMob.isSelected();
		livingEntity.creativeTabs = creativeTabs.getListElements();
		livingEntity.inventorySize = (int) inventorySize.getValue();
		livingEntity.inventoryStackSize = (int) inventoryStackSize.getValue();
		livingEntity.guiBoundTo = guiBoundTo.getEntry();
		livingEntity.entityDataEntries = entityDataList.getEntries();
		livingEntity.sensitiveToVibration = sensitiveToVibration.isSelected();
		livingEntity.vibrationSensitivityRadius = vibrationSensitivityRadius.getSelectedProcedure();
		livingEntity.vibrationalEvents = vibrationalEvents.getListElements();
		livingEntity.canReceiveVibrationCondition = canReceiveVibrationCondition.getSelectedProcedure();
		livingEntity.onReceivedVibration = onReceivedVibration.getSelectedProcedure();
		for (int i = 0; i < livingEntity.raidSpawnsCount.length; i++)
			livingEntity.raidSpawnsCount[i] = (int) raidSpawnsCount[i].getValue();
		livingEntity.modelLayers = modelLayers.getEntries();
		livingEntity.animations = animations.getEntries();
		return livingEntity;
	}

	@Override public @Nullable URI contextURL() throws URISyntaxException {
		return new URI(MCreatorApplication.SERVER_DOMAIN + "/wiki/how-make-mob");
	}

	@Override public Set<BlocklyPanel> getBlocklyPanels() {
		return Set.of(blocklyPanel);
	}

}