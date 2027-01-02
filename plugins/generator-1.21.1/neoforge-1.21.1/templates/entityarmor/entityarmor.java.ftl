<#--
 # MCreator (https://mcreator.net/)
 # Copyright (C) 2012-2020, Pylo
 # Copyright (C) 2020-2026, Pylo, opensource contributors
 #
 # This program is free software: you can redistribute it and/or modify
 # it under the terms of the GNU General Public License as published by
 # the Free Software Foundation, either version 3 of the License, or
 # (at your option) any later version.
 #
 # This program is distributed in the hope that it will be useful,
 # but WITHOUT ANY WARRANTY; without even the implied warranty of
 # MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 # GNU General Public License for more details.
 #
 # You should have received a copy of the GNU General Public License
 # along with this program.  If not, see <https://www.gnu.org/licenses/>.
 #
 # Additional permission for code generator templates (*.ftl files)
 #
 # As a special exception, you may create a larger work that contains part or
 # all of the MCreator code generator templates (*.ftl files) and distribute
 # that work under terms of your choice, so long as that work isn't itself a
 # template for code generation. Alternatively, if you modify or redistribute
 # the template itself, you may (at your option) remove this special exception,
 # which will cause the template and the resulting code generator output files
 # to be licensed under the GNU General Public License without this special
 # exception.
-->

<#-- @formatter:off -->
<#include "../mcitems.ftl">
<#include "../triggers.java.ftl">
package ${package}.item;

import java.util.Map;

<@javacompress>
@EventBusSubscriber public abstract class ${name}Item extends AnimalArmorItem {

	public static Holder<ArmorMaterial> ARMOR_MATERIAL = null;

	@SubscribeEvent public static void registerArmorMaterial(RegisterEvent event) {
		event.register(Registries.ARMOR_MATERIAL, registerHelper -> {
			ArmorMaterial armorMaterial = new ArmorMaterial(
				Map.of(ArmorItem.Type.BODY, ${data.damageValueBody}),
				${data.enchantability},
				<#if data.equipSound?has_content && data.equipSound.getUnmappedValue()?has_content>
					DeferredHolder.create(Registries.SOUND_EVENT, ResourceLocation.parse("${data.equipSound}")),
				<#else>
					BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.EMPTY),
				</#if>
				() -> Ingredient.EMPTY, <#-- Repair ingredient not used -->
				List.of(new ArmorMaterial.Layer(ResourceLocation.parse("${modid}:${data.entityArmorTexture}"))),
				${data.toughness}f,
				${data.knockbackResistance}f
			);
			registerHelper.register(ResourceLocation.parse("${modid}:${registryname}"), armorMaterial);
			ARMOR_MATERIAL = BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(armorMaterial);
		});
	}

	public ${name}Item(Holder<ArmorMaterial> armorMaterial, BodyType bodyType, boolean b, Properties properties) {
		super(armorMaterial, bodyType, b, properties);
	}

	public static class Body extends ${name}Item {
    	public Body() {
			super(ARMOR_MATERIAL, BodyType.EQUESTRIAN, false, new Item.Properties().stacksTo(1));
		}
		<@onEntityArmorTick data.onAnimalArmorTick/>
	}
}
</@javacompress>
<#-- @formatter:on -->