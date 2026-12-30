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

package net.mcreator.element.types;

import net.mcreator.element.GeneratableElement;
import net.mcreator.element.parts.*;
import net.mcreator.element.parts.procedure.LogicProcedure;
import net.mcreator.element.parts.procedure.Procedure;
import net.mcreator.element.parts.procedure.StringListProcedure;
import net.mcreator.element.types.interfaces.*;
import net.mcreator.generator.mapping.MappableElement;
import net.mcreator.io.FileIO;
import net.mcreator.minecraft.MCItem;
import net.mcreator.minecraft.MinecraftImageGenerator;
import net.mcreator.ui.workspace.resources.TextureType;
import net.mcreator.workspace.Workspace;
import net.mcreator.workspace.elements.ModElement;
import net.mcreator.workspace.references.ModElementReference;
import net.mcreator.workspace.references.TextureReference;
import net.mcreator.workspace.resources.Model;
import net.mcreator.workspace.resources.TexturedModel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nullable;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Paths;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

@SuppressWarnings("unused") public class Armor extends GeneratableElement
		implements IMCItemProvider, ITabContainedElement {

	private static final Logger LOG = LogManager.getLogger(Armor.class);

	public boolean enableHelmet;
	@TextureReference(TextureType.ITEM) @NonNullIf("enableHelmet") public TextureHolder textureHelmet;
	public boolean enableBody;
	@TextureReference(TextureType.ITEM) @NonNullIf("enableBody") public TextureHolder textureBody;
	public boolean enableLeggings;
	@TextureReference(TextureType.ITEM) @NonNullIf("enableLeggings") public TextureHolder textureLeggings;
	public boolean enableBoots;
	@TextureReference(TextureType.ITEM) @NonNullIf("enableBoots") public TextureHolder textureBoots;

	public Procedure onHelmetTick;
	public Procedure onBodyTick;
	public Procedure onLeggingsTick;
	public Procedure onBootsTick;

	@ModElementReference public List<TabEntry> creativeTabs;
	@TextureReference(value = TextureType.ARMOR, files = { "%s_layer_1", "%s_layer_2" }) public String armorTextureFile;
	@TextureReference(value = TextureType.OTHER) public String horseArmorTextureFile;

	public String helmetName;
	public String bodyName;
	public String leggingsName;
	public String bootsName;

	public StringListProcedure helmetSpecialInformation;
	public StringListProcedure bodySpecialInformation;
	public StringListProcedure leggingsSpecialInformation;
	public StringListProcedure bootsSpecialInformation;

	public String helmetModelName;
	@Nullable public String helmetModelPart;

	@TextureReference(value = TextureType.ENTITY, defaultValues = "From armor") public String helmetModelTexture;

	public String bodyModelName;
	@Nullable public String bodyModelPart;
	@Nullable public String armsModelPartL;
	@Nullable public String armsModelPartR;
	@TextureReference(value = TextureType.ENTITY, defaultValues = "From armor") public String bodyModelTexture;

	public String leggingsModelName;
	@Nullable public String leggingsModelPartL;
	@Nullable public String leggingsModelPartR;
	@TextureReference(value = TextureType.ENTITY, defaultValues = "From armor") public String leggingsModelTexture;

	public String bootsModelName;
	@Nullable public String bootsModelPartL;
	@Nullable public String bootsModelPartR;
	@TextureReference(value = TextureType.ENTITY, defaultValues = "From armor") public String bootsModelTexture;

	public int helmetItemRenderType;
	public String helmetItemCustomModelName;
	public int bodyItemRenderType;
	public String bodyItemCustomModelName;
	public int leggingsItemRenderType;
	public String leggingsItemCustomModelName;
	public int bootsItemRenderType;
	public String bootsItemCustomModelName;

	public boolean helmetTranslucency;
	public boolean bodyTranslucency;
	public boolean leggingsTranslucency;
	public boolean bootsTranslucency;

	public boolean helmetImmuneToFire;
	public boolean bodyImmuneToFire;
	public boolean leggingsImmuneToFire;
	public boolean bootsImmuneToFire;

	public boolean isHorseArmor;

	public LogicProcedure helmetGlowCondition;
	public LogicProcedure bodyGlowCondition;
	public LogicProcedure leggingsGlowCondition;
	public LogicProcedure bootsGlowCondition;

	public LogicProcedure helmetPiglinNeutral;
	public LogicProcedure bodyPiglinNeutral;
	public LogicProcedure leggingsPiglinNeutral;
	public LogicProcedure bootsPiglinNeutral;

	@Numeric(init = 15, min = 0, max = 1024, step = 1) public int maxDamage;
	@Numeric(init = 2, min = 0, max = 1024, step = 1) public int damageValueHelmet;
	@Numeric(init = 6, min = 0, max = 1024, step = 1) public int damageValueBody;
	@Numeric(init = 5, min = 0, max = 1024, step = 1) public int damageValueLeggings;
	@Numeric(init = 2, min = 0, max = 1024, step = 1) public int damageValueBoots;
	@Numeric(init = 9, min = 1, max = 128000, step = 1) public int enchantability;
	@Numeric(init = 0, min = 0, max = 1024, step = 0.1) public double toughness;
	@Numeric(init = 0, min = 0, max = 5.0, step = 0.1) public double knockbackResistance;
	@Nullable public Sound equipSound;
	@ModElementReference public List<MItemBlock> repairItems;
	@LimitedOptions({ "COMMON", "UNCOMMON", "RARE", "EPIC" }) public String rarity;

	@ModElementReference public List<AttributeModifierEntry> attributeModifiers;

	private Armor() {
		this(null);
	}

	public Armor(ModElement element) {
		super(element);

		this.rarity = "COMMON";
		this.creativeTabs = new ArrayList<>();
		this.repairItems = new ArrayList<>();
		this.attributeModifiers = new ArrayList<>();

		this.helmetModelName = "Default";
		this.bodyModelName = "Default";
		this.leggingsModelName = "Default";
		this.bootsModelName = "Default";

		this.helmetItemRenderType = 0;
		this.helmetItemCustomModelName = "Normal";
		this.bodyItemRenderType = 0;
		this.bodyItemCustomModelName = "Normal";
		this.leggingsItemRenderType = 0;
		this.leggingsItemCustomModelName = "Normal";
		this.bootsItemRenderType = 0;
		this.bootsItemCustomModelName = "Normal";
	}

	@Override public BufferedImage generateModElementPicture() {
		List<Image> armorPieces = new ArrayList<>();
		if (enableHelmet)
			armorPieces.add(textureHelmet.getImage(TextureType.ITEM));
		if (enableBody)
			armorPieces.add(textureBody.getImage(TextureType.ITEM));
		if (enableLeggings)
			armorPieces.add(textureLeggings.getImage(TextureType.ITEM));
		if (enableBoots)
			armorPieces.add(textureBoots.getImage(TextureType.ITEM));

		return MinecraftImageGenerator.Preview.generateArmorPreviewPicture(armorPieces);
	}

	@Nullable public Model getHelmetModel() {
		Model.Type modelType = Model.Type.BUILTIN;
		if (!helmetModelName.equals("Default"))
			modelType = Model.Type.JAVA;
		return Model.getModelByParams(getModElement().getWorkspace(), helmetModelName, modelType);
	}

	@Nullable public Model getBodyModel() {
		Model.Type modelType = Model.Type.BUILTIN;
		if (!bodyModelName.equals("Default"))
			modelType = Model.Type.JAVA;
		return Model.getModelByParams(getModElement().getWorkspace(), bodyModelName, modelType);
	}

	@Nullable public Model getLeggingsModel() {
		Model.Type modelType = Model.Type.BUILTIN;
		if (!leggingsModelName.equals("Default"))
			modelType = Model.Type.JAVA;
		return Model.getModelByParams(getModElement().getWorkspace(), leggingsModelName, modelType);
	}

	@Nullable public Model getBootsModel() {
		Model.Type modelType = Model.Type.BUILTIN;
		if (!bootsModelName.equals("Default"))
			modelType = Model.Type.JAVA;
		return Model.getModelByParams(getModElement().getWorkspace(), bootsModelName, modelType);
	}

	@Nullable public Model getHelmetItemModel() {
		Model.Type modelType = Model.Type.BUILTIN;
		if (helmetItemRenderType == 1)
			modelType = Model.Type.JSON;
		else if (helmetItemRenderType == 2)
			modelType = Model.Type.OBJ;
		return Model.getModelByParams(getModElement().getWorkspace(), helmetItemCustomModelName, modelType);
	}

	@Nullable public Model getBodyItemModel() {
		Model.Type modelType = Model.Type.BUILTIN;
		if (bodyItemRenderType == 1)
			modelType = Model.Type.JSON;
		else if (bodyItemRenderType == 2)
			modelType = Model.Type.OBJ;
		return Model.getModelByParams(getModElement().getWorkspace(), bodyItemCustomModelName, modelType);
	}

	@Nullable public Model getLeggingsItemModel() {
		Model.Type modelType = Model.Type.BUILTIN;
		if (leggingsItemRenderType == 1)
			modelType = Model.Type.JSON;
		else if (leggingsItemRenderType == 2)
			modelType = Model.Type.OBJ;
		return Model.getModelByParams(getModElement().getWorkspace(), leggingsItemCustomModelName, modelType);
	}

	@Nullable public Model getBootsItemModel() {
		Model.Type modelType = Model.Type.BUILTIN;
		if (bootsItemRenderType == 1)
			modelType = Model.Type.JSON;
		else if (bootsItemRenderType == 2)
			modelType = Model.Type.OBJ;
		return Model.getModelByParams(getModElement().getWorkspace(), bootsItemCustomModelName, modelType);
	}

	public String getItemCustomModelNameFor(String part) {
		return switch (part) {
			case "helmet" -> helmetItemCustomModelName.split(":")[0];
			case "body" -> bodyItemCustomModelName.split(":")[0];
			case "leggings" -> leggingsItemCustomModelName.split(":")[0];
			case "boots" -> bootsItemCustomModelName.split(":")[0];
			default -> "";
		};
	}

	public Map<String, TextureHolder> getItemModelTextureMap(String part) {
		Model model = switch (part) {
			case "helmet" -> getHelmetItemModel();
			case "body" -> getBodyItemModel();
			case "leggings" -> getLeggingsItemModel();
			case "boots" -> getBootsItemModel();
			default -> null;
		};
		if (model instanceof TexturedModel && ((TexturedModel) model).getTextureMapping() != null)
			return ((TexturedModel) model).getTextureMapping().getTextureMap();
		return new HashMap<>();
	}

	public TextureHolder getItemTextureFor(String part) {
		return switch (part) {
			case "helmet" -> textureHelmet;
			case "body" -> textureBody;
			case "leggings" -> textureLeggings;
			case "boots" -> textureBoots;
			default -> null;
		};
	}

	public boolean hasHelmetNormalModel() {
		Model helmetItemModel = getHelmetItemModel();
		return helmetItemModel == null
				|| helmetItemModel.getType() == Model.Type.BUILTIN && helmetItemModel.getReadableName()
				.equals("Normal");
	}

	public boolean hasHelmetToolModel() {
		Model helmetItemModel = getHelmetItemModel();
		if (helmetItemModel == null)
			return false;
		return helmetItemModel.getType() == Model.Type.BUILTIN && helmetItemModel.getReadableName().equals("Tool");
	}

	public boolean hasBodyNormalModel() {
		Model bodyItemModel = getBodyItemModel();
		return bodyItemModel == null || bodyItemModel.getType() == Model.Type.BUILTIN && bodyItemModel.getReadableName()
				.equals("Normal");
	}

	public boolean hasBodyToolModel() {
		Model bodyItemModel = getBodyItemModel();
		if (bodyItemModel == null)
			return false;
		return bodyItemModel.getType() == Model.Type.BUILTIN && bodyItemModel.getReadableName().equals("Tool");
	}

	public boolean hasLeggingsNormalModel() {
		Model leggingsItemModel = getLeggingsItemModel();
		return leggingsItemModel == null
				|| leggingsItemModel.getType() == Model.Type.BUILTIN && leggingsItemModel.getReadableName()
				.equals("Normal");
	}

	public boolean hasLeggingsToolModel() {
		Model leggingsItemModel = getLeggingsItemModel();
		if (leggingsItemModel == null)
			return false;
		return leggingsItemModel.getType() == Model.Type.BUILTIN && leggingsItemModel.getReadableName().equals("Tool");
	}

	public boolean hasBootsNormalModel() {
		Model bootsItemModel = getBootsItemModel();
		return bootsItemModel == null
				|| bootsItemModel.getType() == Model.Type.BUILTIN && bootsItemModel.getReadableName().equals("Normal");
	}

	public boolean hasBootsToolModel() {
		Model bootsItemModel = getBootsItemModel();
		if (bootsItemModel == null)
			return false;
		return bootsItemModel.getType() == Model.Type.BUILTIN && bootsItemModel.getReadableName().equals("Tool");
	}

	public String getArmorModelsCode() {
		Set<Model> models = new HashSet<>();

		Model model1 = getHelmetModel();
		if (model1 != null && model1.getType() == Model.Type.JAVA)
			models.add(model1);

		Model model2 = getBodyModel();
		if (model2 != null && model2.getType() == Model.Type.JAVA)
			models.add(model2);

		Model model3 = getLeggingsModel();
		if (model3 != null && model3.getType() == Model.Type.JAVA)
			models.add(model3);

		Model model4 = getBootsModel();
		if (model4 != null && model4.getType() == Model.Type.JAVA)
			models.add(model4);

		StringBuilder modelsCode = new StringBuilder();

		for (Model model : models)
			modelsCode.append(FileIO.readFileToString(model.getFile())).append("\n\n");

		return modelsCode.toString();
	}

	@Override public List<MCItem> providedMCItems() {
		ArrayList<MCItem> retval = new ArrayList<>();
		if (this.enableHelmet)
			retval.add(new MCItem.Custom(this.getModElement(), "helmet", "item", "Helmet"));
		if (this.enableBody)
			retval.add(new MCItem.Custom(this.getModElement(), "body", "item", "Chestplate"));
		if (this.enableLeggings)
			retval.add(new MCItem.Custom(this.getModElement(), "legs", "item", "Leggings"));
		if (this.enableBoots)
			retval.add(new MCItem.Custom(this.getModElement(), "boots", "item", "Boots"));
		return retval;
	}

	@Override public List<MCItem> getCreativeTabItems() {
		return providedMCItems();
	}

	public List<String> getHelmetFixedSpecialInformation() {
		if (helmetSpecialInformation != null && helmetSpecialInformation.getName() == null)
			return List.copyOf(helmetSpecialInformation.getFixedValue());
		return List.of();
	}

	public List<String> getBodyFixedSpecialInformation() {
		if (bodySpecialInformation != null && bodySpecialInformation.getName() == null)
			return List.copyOf(bodySpecialInformation.getFixedValue());
		return List.of();
	}

	public List<String> getLeggingsFixedSpecialInformation() {
		if (leggingsSpecialInformation != null && leggingsSpecialInformation.getName() == null)
			return List.copyOf(leggingsSpecialInformation.getFixedValue());
		return List.of();
	}

	public List<String> getBootsFixedSpecialInformation() {
		if (bootsSpecialInformation != null && bootsSpecialInformation.getName() == null)
			return List.copyOf(bootsSpecialInformation.getFixedValue());
		return List.of();
	}

	@Override public ImageIcon getIconForMCItem(Workspace workspace, String suffix) {
		return switch (suffix) {
			case "helmet" -> textureHelmet.getImageIcon(TextureType.ITEM);
			case "body" -> textureBody.getImageIcon(TextureType.ITEM);
			case "legs" -> textureLeggings.getImageIcon(TextureType.ITEM);
			case "boots" -> textureBoots.getImageIcon(TextureType.ITEM);
			default -> null;
		};
	}

	@Override public void finalizeModElementGeneration() {
		if (isHorseArmor) {
			try {
				File newLocation;

				if (getModElement().getGenerator().getGeneratorMinecraftVersion().equals("1.21.1")) {
					// 1.21.1 location
					newLocation = new File(getModElement().getFolderManager().getTexturesFolder(TextureType.OTHER),
							"entity/horse/armor/" + "horse_armor_" + getModElement().getRegistryName() + ".png");
				} else {
					// 26.3 location
					newLocation = new File(getModElement().getFolderManager().getTexturesFolder(TextureType.OTHER),
							"models/armor/" + getModElement().getRegistryName() + ".png");
				}

				File baseTexturePath = getModElement().getFolderManager().getTexturesFolder(TextureType.OTHER);
				if (baseTexturePath == null) {
					LOG.info("Failed to copy horse armor texture because baseTexturePath is null.");
					return;
				}
				File texturePath = Paths.get(baseTexturePath.getAbsolutePath(), horseArmorTextureFile + ".png").toFile();
				FileIO.copyFile(texturePath, newLocation);
			} catch (Exception e) {
				LOG.error("Failed to copy horse armor texture", e);
			}
		}
	}

	@Override public List<TabEntry> getCreativeTabs() {
		return creativeTabs;
	}

	public List<String> getRepairItemsAsStringList() {
		return this.repairItems.stream().map(MappableElement::getUnmappedValue).collect(Collectors.toList());
	}

}
