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

package net.mcreator.element.types.bedrock;

import net.mcreator.element.GeneratableElement;
import net.mcreator.element.parts.*;
import net.mcreator.element.types.interfaces.*;
import net.mcreator.minecraft.MCItem;
import net.mcreator.minecraft.MinecraftImageGenerator;
import net.mcreator.ui.workspace.resources.TextureType;
import net.mcreator.util.image.ImageUtils;
import net.mcreator.workspace.elements.ModElement;
import net.mcreator.workspace.references.ModElementReference;
import net.mcreator.workspace.references.TextureReference;
import net.mcreator.workspace.resources.Model;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BEBlock extends GeneratableElement implements IBlock, IBlockWithBoundingBox {

	public static final int BASE_MODEL = 10;
	public static final int BEDROCK_MODEL = 2;
	public static final int CROSS_MODEL = 11;
	public static final int SINGLE_TEXTURE = 12;

	@TextureReference(TextureType.BLOCK) public TextureHolder texture;
	@TextureReference(TextureType.BLOCK) public TextureHolder textureTop;
	@TextureReference(TextureType.BLOCK) public TextureHolder textureLeft;
	@TextureReference(TextureType.BLOCK) public TextureHolder textureFront;
	@TextureReference(TextureType.BLOCK) public TextureHolder textureRight;
	@TextureReference(TextureType.BLOCK) public TextureHolder textureBack;

	public int renderType;
	@Nonnull public String customModelName;
	@TextureReference(TextureType.BLOCK) public TextureHolder destructionParticleTexture;
	@LimitedOptions({ "(none)", "birch_foliage", "default_foliage", "dry_foliage", "evergreen_foliage", "grass",
			"water" }) public String destructionParticleTintMethod;
	@Numeric(init = 100, min = 0, max = 255, step = 1) public int destructionParticleCount;
	public boolean flowerPottable;
	@Nullable @TextureReference(TextureType.BLOCK) public TextureHolder pottedTexture;
	public int pottedRenderType;
	public String pottedModelName;

	public String name;
	public boolean enableCreativeTab;
	@NonNullMappable("BUILDING_BLOCKS") public TabEntry creativeTab;
	public boolean isHiddenInCommands;
	public MItemBlock customDrop;
	@Numeric(init = 1, min = 0, max = 64, step = 1) public int dropAmount;
	@Numeric(init = 0.4, min = 0, max = 0.9, step = 0.01) public double friction;
	public StepSound soundOnStep;
	@Numeric(init = 1, min = -1, max = 64000, step = 0.05) public double hardness;
	@Numeric(init = 10, min = 0, max = Integer.MAX_VALUE, step = 0.5) public double resistance;
	@Numeric(init = 0, min = 0, max = 15, step = 1) public int lightEmission;
	@Numeric(init = 0, min = 0, max = 1024, step = 1) public int flammability;
	@Numeric(init = 0, min = 0, max = 1024, step = 1) public int flammableDestroyChance;
	@NonNullMappable("DEFAULT") public MapColor colorOnMap;

	public boolean isNotColidable;
	public List<BoxEntry> boundingBoxes;

	public boolean generateFeature;
	@LimitedOptions({ "uniform", "triangle" }) public String generationShape;
	@NonNullIf("generateFeature") @Numeric(init = 10, min = 1, max = 64, step = 1) public int frequencyPerChunks;
	@NonNullIf("generateFeature") @Numeric(init = 16, min = 1, max = 64, step = 1) public int oreCount;
	@NonNullIf("generateFeature") @Numeric(init = 0, min = -64, max = 320, step = 1, allowMinMaxEqual = true)
	public int minGenerateHeight;
	@NonNullIf("generateFeature") @Numeric(init = 64, min = -64, max = 320, step = 1, allowMinMaxEqual = true)
	public int maxGenerateHeight;
	@NonNullIf("generateFeature") @ModElementReference public List<MItemBlock> blocksToReplace;

	@LimitedOptions({ "none", "player_y_axis", "player_all_axis", "block_all_axis", "log" }) public int rotationMode;
	@LimitedOptions({ "opaque", "double_sided", "blend", "alpha_test_single_sided", "alpha_test",
			"alpha_test_to_opaque", "alpha_test_single_sided_to_opaque", "blend_to_opaque" })
	public String renderMethod;
	@LimitedOptions({ "(none)", "birch_foliage", "default_foliage", "dry_foliage", "evergreen_foliage", "grass",
			"water" }) public String tintMethod;

	@ModElementReference(acceptedTypes = { BEScript.class }) public List<String> localScripts;

	private BEBlock() {
		this(null);
	}

	public BEBlock(ModElement element) {
		super(element);

		customModelName = "Normal";
		renderType = 10;

		enableCreativeTab = true;

		renderMethod = "opaque";
		tintMethod = "(none)";
		pottedModelName = "Same as original";
		pottedRenderType = 10;
		destructionParticleTintMethod = "(none)";
		destructionParticleCount = 100;

		boundingBoxes = new ArrayList<>(List.of(new BoxEntry()));

		generationShape = "uniform";

		blocksToReplace = new ArrayList<>();
		localScripts = new ArrayList<>();
	}

	public int renderType() {
		return renderType;
	}

	public int pottedRenderType() {
		return pottedRenderType;
	}

	public boolean hasCustomDrop() {
		return !customDrop.isEmpty();
	}

	@Override public @Nonnull List<BoxEntry> getValidBoundingBoxes() {
		return boundingBoxes.stream().filter(BoxEntry::isNotEmpty).collect(Collectors.toList());
	}

	/**
	 * Bedrock supports a single selection box, so the union of all positive bounding boxes is used.
	 * Selection boxes are limited to 16 units in height.
	 *
	 * @return The selection box or null if there are no positive bounding boxes
	 */
	@Nullable public BoxEntry getSelectionBox() {
		List<BoxEntry> boxes = positiveBoundingBoxes();
		if (boxes.isEmpty())
			return null;

		BoxEntry selectionBox = new BoxEntry();
		selectionBox.mx = boxes.stream().mapToDouble(box -> Math.min(box.mx, box.Mx)).min().orElseThrow();
		selectionBox.my = boxes.stream().mapToDouble(box -> Math.min(box.my, box.My)).min().orElseThrow();
		selectionBox.mz = boxes.stream().mapToDouble(box -> Math.min(box.mz, box.Mz)).min().orElseThrow();
		selectionBox.Mx = boxes.stream().mapToDouble(box -> Math.max(box.mx, box.Mx)).max().orElseThrow();
		selectionBox.My = Math.min(boxes.stream().mapToDouble(box -> Math.max(box.my, box.My)).max().orElseThrow(), 16);
		selectionBox.Mz = boxes.stream().mapToDouble(box -> Math.max(box.mz, box.Mz)).max().orElseThrow();
		return selectionBox;
	}

	@Override public BufferedImage generateModElementPicture() {
		if (renderType == 10) {
			return (BufferedImage) MinecraftImageGenerator.Preview.generateBlockIcon(getTextureWithFallback(textureTop),
					getTextureWithFallback(textureLeft), getTextureWithFallback(textureFront));
		} else if (renderType == 12) {
			return (BufferedImage) MinecraftImageGenerator.Preview.generateBlockIcon(getMainTexture(), getMainTexture(),
					getMainTexture());
		} else {
			return ImageUtils.resizeAndCrop(getMainTexture(), 32);
		}
	}

	private Image getTextureWithFallback(TextureHolder texture) {
		if (texture.isEmpty())
			return getMainTexture();
		return texture.getImage(TextureType.BLOCK);
	}

	@Override public String getRenderType() {
		return "SOLID";
	}

	@Override public List<MCItem> providedMCItems() {
		return List.of(new MCItem.Custom(this.getModElement(), null, "block"));
	}

	public Model getModel() {
		Model.Type modelType = Model.Type.BUILTIN;
		if (renderType == BEDROCK_MODEL)
			modelType = Model.Type.BEDROCK;
		return Model.getModelByParams(getModElement().getWorkspace(), customModelName, modelType);
	}

	public Model getPottedModel() {
		Model.Type modelType = Model.Type.BUILTIN;
		if (pottedRenderType == BEDROCK_MODEL)
			modelType = Model.Type.BEDROCK;
		return Model.getModelByParams(getModElement().getWorkspace(), pottedModelName, modelType);
	}

	public boolean hasCustomModel() {
		return renderType == BEDROCK_MODEL;
	}

	public boolean hasCustomPottedModel() {
		return pottedRenderType == BEDROCK_MODEL;
	}

	public boolean hasOneTexture() {
		return hasCustomModel() || renderType == CROSS_MODEL || renderType == SINGLE_TEXTURE;
	}

	private Image getMainTexture() {
		return texture.getImage(TextureType.BLOCK);
	}

	public TextureHolder textureTop() {
		return textureTop == null || textureTop.isEmpty() ? texture : textureTop;
	}

	public TextureHolder textureLeft() {
		return textureLeft == null || textureLeft.isEmpty() ? texture : textureLeft;
	}

	public TextureHolder textureFront() {
		return textureFront == null || textureFront.isEmpty() ? texture : textureFront;
	}

	public TextureHolder textureRight() {
		return textureRight == null || textureRight.isEmpty() ? texture : textureRight;
	}

	public TextureHolder textureBack() {
		return textureBack == null || textureBack.isEmpty() ? texture : textureBack;
	}

	public TextureHolder pottedTexture() {
		return hasPottedTexture() ? pottedTexture : texture;
	}

	public boolean hasPottedTexture() {
		return pottedTexture != null && !pottedTexture.isEmpty();
	}

	public boolean hasPottedVisuals() {
		return pottedRenderType() != BASE_MODEL || hasPottedTexture();
	}

	public boolean hasDestructionParticle() {
		return destructionParticleTexture != null && !destructionParticleTexture.isEmpty();
	}
}
