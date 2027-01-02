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

package net.mcreator.element.types;

import net.mcreator.element.GeneratableElement;
import net.mcreator.element.parts.Sound;
import net.mcreator.element.parts.TabEntry;
import net.mcreator.element.parts.TextureHolder;
import net.mcreator.element.types.interfaces.ITabContainedElement;
import net.mcreator.element.types.interfaces.LimitedOptions;
import net.mcreator.element.types.interfaces.Numeric;
import net.mcreator.io.FileIO;
import net.mcreator.minecraft.MCItem;
import net.mcreator.ui.workspace.resources.TextureType;
import net.mcreator.workspace.elements.ModElement;
import net.mcreator.workspace.references.ModElementReference;
import net.mcreator.workspace.references.TextureReference;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import net.mcreator.element.parts.procedure.Procedure;

import java.io.File;
import java.lang.module.ModuleDescriptor;
import java.util.List;

public class EntityArmor extends GeneratableElement implements ITabContainedElement {

	public static Logger LOG = LogManager.getLogger(EntityArmor.class);

	public String entityArmorName;
	@LimitedOptions({"Horse"}) public String entityArmorType;

	@TextureReference(TextureType.ITEM) public TextureHolder itemTexture;
	@TextureReference(TextureType.ENTITY) public TextureHolder entityArmorTexture;

	@Numeric(init = 6, min = 0, max = 1024, step = 1) public int damageValueBody;
	@Numeric(init = 9, min = 1, max = 128000, step = 1) public int enchantability;
	@Numeric(init = 0, min = 0, max = 1024, step = 0.1) public double toughness;
	@Numeric(init = 0, min = 0, max = 5.0, step = 0.1) public double knockbackResistance;

	@ModElementReference public List<TabEntry> creativeTabs;

	public Sound equipSound;

	public Procedure onAnimalArmorTick;

	private EntityArmor() {
		this(null);
	}

	public EntityArmor(ModElement element) {
		super(element);
	}

	@Override public void finalizeModElementGeneration() {
		try {
			File baseTextureFile = entityArmorTexture.toFile(TextureType.ENTITY);

			File newDestination;

			if (ModuleDescriptor.Version.parse(
					getModElement().getGenerator().getGeneratorConfiguration().getGeneratorMinecraftVersion())
					.compareTo(ModuleDescriptor.Version.parse("1.21.2")) <= 0) {
				// 1.21.1 destination
				newDestination = new File(getModElement().getFolderManager().getTexturesFolder(TextureType.OTHER),
						"entity/" + entityArmorType.toLowerCase() + "/armor/horse_armor_" + getModElement().getRegistryName() + ".png");
			} else {
				// 1.21.2+ destination
				newDestination = new File(getModElement().getFolderManager().getTexturesFolder(TextureType.OTHER),
						"models/armor/" + getModElement().getRegistryName() + ".png");
			}

			FileIO.copyFile(baseTextureFile, newDestination);
		} catch (Exception e) {
			LOG.error("Failed to copy entity armor texture: {}", e.getMessage());
		}
	}

	@Override public List<TabEntry> getCreativeTabs() {
		return creativeTabs;
	}

	@Override public List<MCItem> getCreativeTabItems() {
		return List.of(new MCItem.Custom(this.getModElement(), null, "item"));
	}
}
