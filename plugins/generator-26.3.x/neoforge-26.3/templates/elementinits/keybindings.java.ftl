<#--
 # MCreator (https://mcreator.net/)
 # Copyright (C) 2012-2020, Pylo
 # Copyright (C) 2020-2023, Pylo, opensource contributors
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

<#include "../procedures.java.ftl">

<#assign customCategories = []>

<#function categoryToObject category>
	<#if category == "movement">
		<#return "KeyMapping.Category.MOVEMENT">
	<#elseif category == "misc">
		<#return "KeyMapping.Category.MISC">
	<#elseif category == "multiplayer">
		<#return "KeyMapping.Category.MULTIPLAYER">
	<#elseif category == "gameplay">
		<#return "KeyMapping.Category.GAMEPLAY">
	<#elseif category == "inventory">
		<#return "KeyMapping.Category.INVENTORY">
	<#elseif category == "creative">
		<#return "KeyMapping.Category.CREATIVE">
	<#elseif category == "spectator">
		<#return "KeyMapping.Category.SPECTATOR">
	<#elseif category == "debug">
		<#return "KeyMapping.Category.DEBUG">
	<#else>
		<#if !(customCategories?seq_contains(category))>
			<#assign customCategories += [category]>
		</#if>
		<#return "CATEGORY_" + category?upper_case>
	</#if>
</#function>

/*
 *	MCreator note: This file will be REGENERATED on each build.
 */

package ${package}.init;

@EventBusSubscriber(Dist.CLIENT) public class ${JavaModName}KeyMappings {

	<#-- preload categories so they can be referenced later -->
	<#list keybinds as keybind>
		<#assign _ = categoryToObject(keybind.keyBindingCategoryKey)>
	</#list>

	<#list customCategories as customCategory>
	public static final KeyMapping.Category CATEGORY_${customCategory?upper_case} = new KeyMapping.Category(Identifier.parse("${modid}:${customCategory?lower_case}"));
	</#list>

	<#list keybinds as keybind>
	public static final KeyMapping ${keybind.getModElement().getRegistryNameUpper()} = new KeyMapping(
			"key.${modid}.${keybind.getModElement().getRegistryName()}",
			<#if keybind.triggerKey.getUnmappedValue()?starts_with("MOUSE")>InputConstants.Type.MOUSE,</#if>
			${keybind.triggerKey},
			${categoryToObject(keybind.keyBindingCategoryKey)})
				<#if hasProcedure(keybind.onKeyReleased) || hasProcedure(keybind.onKeyPressed)>
				{
					private boolean isDownOld = false;

					@Override public void setDown(boolean isDown) {
						super.setDown(isDown);

						if (Minecraft.getInstance().getConnection() == null) {
							isDownOld = isDown;
							return;
						}

						if (isDownOld != isDown && isDown) {
							<#if hasProcedure(keybind.onKeyPressed)>
								ClientPacketDistributor.sendToServer(new ${keybind.getModElement().getName()}Message(0, 0));
								${keybind.getModElement().getName()}Message.pressAction(Minecraft.getInstance().player, 0, 0);
							</#if>

							<#if hasProcedure(keybind.onKeyReleased)>
								${keybind.getModElement().getRegistryNameUpper()}_LASTPRESS = System.currentTimeMillis();
							</#if>
						}
						<#if hasProcedure(keybind.onKeyReleased)>
						else if (isDownOld != isDown && !isDown) {
							int dt = (int) (System.currentTimeMillis() - ${keybind.getModElement().getRegistryNameUpper()}_LASTPRESS);
							ClientPacketDistributor.sendToServer(new ${keybind.getModElement().getName()}Message(1, dt));
							${keybind.getModElement().getName()}Message.pressAction(Minecraft.getInstance().player, 1, dt);
						}
						</#if>

						isDownOld = isDown;
					}
				}
				</#if>
			;
	</#list>

	<#list keybinds as keybind>
		<#if hasProcedure(keybind.onKeyReleased)>
		private static long ${keybind.getModElement().getRegistryNameUpper()}_LASTPRESS = 0;
		</#if>
	</#list>

	@SubscribeEvent public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
		<#list customCategories as customCategory>
		event.registerCategory(CATEGORY_${customCategory?upper_case});
		</#list>

		<#list keybinds as keybind>
		event.register(${keybind.getModElement().getRegistryNameUpper()});
		</#list>
	}

	@EventBusSubscriber(Dist.CLIENT) public static class KeyEventListener {

		@SubscribeEvent public static void onClientTick(ClientTickEvent.Post event) {
			if (Minecraft.getInstance().gui.screen() == null) {
			<#list keybinds as keybind>
				<#if hasProcedure(keybind.onKeyPressed) || hasProcedure(keybind.onKeyReleased)>
					${keybind.getModElement().getRegistryNameUpper()}.consumeClick();
				</#if>
			</#list>
			}
		}

	}

}

<#-- @formatter:on -->