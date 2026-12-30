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
<#include "../mcitems.ftl">
<#include "../procedures.java.ftl">
<#include "../triggers.java.ftl">

<#assign translucentBufferUsed = false>

package ${package}.client.renderer.item;

import net.minecraft.client.model.Model;

@EventBusSubscriber(Dist.CLIENT) public class ${name}Armor {

	@SubscribeEvent public static void registerItemExtensions(RegisterClientExtensionsEvent event) {
		<#if data.enableHelmet>
		event.registerItem(new IClientItemExtensions() {
			<#if data.helmetModelTexture?has_content && data.helmetModelTexture != "From armor">
			private final Identifier armorTexture = Identifier.parse("${modid}:textures/entities/${data.helmetModelTexture}");
			<#else>
			private final Identifier armorTexture = Identifier.parse("${modid}:textures/models/armor/${data.armorTextureFile}_layer_1.png");
			</#if>

			<#if data.helmetModelName != "Default" && data.getHelmetModel()?? && data.helmetModelPart?has_content>
			private HumanoidModel<?> armorModel = null;
			@Override public Model getHumanoidArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model original) {
				if (armorModel == null) {
					armorModel = new HumanoidModel<>(new ModelPart(Collections.emptyList(), Map.of(
						"head", new ModelPart(Collections.emptyList(), Map.of(
							"head", new ${data.helmetModelName}(Minecraft.getInstance().getEntityModels().bakeLayer(${data.helmetModelName}.LAYER_LOCATION)).${data.helmetModelPart},
							"hat", new ModelPart(Collections.emptyList(), Collections.emptyMap())
						)),
						"body", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
						"right_arm", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
						"left_arm", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
						"right_leg", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
						"left_leg", new ModelPart(Collections.emptyList(), Collections.emptyMap())
					)))
					<#if data.helmetTranslucency>
					<#assign translucentBufferUsed = true>
					{
						@Override
						public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
							super.renderToBuffer(poseStack, getTranslucentBuffer(buffer, getArmorTexture(null, null, null, null)), packedLight, packedOverlay, color);
						}
					}
					</#if>;
				}
				return armorModel;
			}
			</#if>

			@Override public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type, EquipmentClientInfo.Layer layer, Identifier original) {
				return armorTexture;
			}
		}, ${JavaModName}Items.${REGISTRYNAME}_HELMET.get());
		</#if>

		<#if data.enableBody>
		event.registerItem(new IClientItemExtensions() {
			<#if data.bodyModelTexture?has_content && data.bodyModelTexture != "From armor">
			private final Identifier armorTexture = Identifier.parse("${modid}:textures/entities/${data.bodyModelTexture}");
			<#elseif data.isHorseArmor>
			private final Identifier armorTexture = Identifier.parse("${modid}:textures/models/armor/${registryname}.png");
			<#else>
			private final Identifier armorTexture = Identifier.parse("${modid}:textures/models/armor/${data.armorTextureFile}_layer_1.png");
			</#if>

			<#if data.bodyModelName != "Default" && data.getBodyModel()?? && data.bodyModelPart?has_content && data.armsModelPartL?has_content && data.armsModelPartR?has_content>
			private HumanoidModel<?> armorModel = null;
			@Override public Model getHumanoidArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model original) {
				if (armorModel == null) {
					${data.bodyModelName} model = new ${data.bodyModelName}(Minecraft.getInstance().getEntityModels().bakeLayer(${data.bodyModelName}.LAYER_LOCATION));
					armorModel = new HumanoidModel<>(new ModelPart(Collections.emptyList(), Map.of(
						"body", model.${data.bodyModelPart},
						"left_arm", model.${data.armsModelPartL},
						"right_arm", model.${data.armsModelPartR},
						"head", new ModelPart(Collections.emptyList(), Map.of(
							"hat", new ModelPart(Collections.emptyList(), Collections.emptyMap())
						)),
						"right_leg", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
						"left_leg", new ModelPart(Collections.emptyList(), Collections.emptyMap())
					)))
					<#if data.bodyTranslucency>
					<#assign translucentBufferUsed = true>
					{
						@Override
						public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
							super.renderToBuffer(poseStack, getTranslucentBuffer(buffer, getArmorTexture(null, null, null, null)), packedLight, packedOverlay, color);
						}
					}
					</#if>;
				}
				return armorModel;
			}
			</#if>

			@Override public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type, EquipmentClientInfo.Layer layer, Identifier original) {
				return armorTexture;
			}
		}, ${JavaModName}Items.${REGISTRYNAME}_CHESTPLATE.get());
		</#if>

		<#if data.enableLeggings>
		event.registerItem(new IClientItemExtensions() {
			<#if data.leggingsModelTexture?has_content && data.leggingsModelTexture != "From armor">
			private final Identifier armorTexture = Identifier.parse("${modid}:textures/entities/${data.leggingsModelTexture}");
			<#else>
			private final Identifier armorTexture = Identifier.parse("${modid}:textures/models/armor/${data.armorTextureFile}_layer_2.png");
			</#if>

			<#if data.leggingsModelName != "Default" && data.getLeggingsModel()?? && (data.leggingsModelPartL?has_content || data.leggingsModelPartR?has_content)>
			private HumanoidModel<?> armorModel = null;
			@Override public Model getHumanoidArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model original) {
				if (armorModel == null) {
					${data.leggingsModelName} model = new ${data.leggingsModelName}(Minecraft.getInstance().getEntityModels().bakeLayer(${data.leggingsModelName}.LAYER_LOCATION));
					armorModel = new HumanoidModel<>(new ModelPart(Collections.emptyList(), Map.of(
						"left_leg", <#if data.leggingsModelPartL?has_content>model.${data.leggingsModelPartL}<#else>new ModelPart(Collections.emptyList(), Collections.emptyMap())</#if>,
						"right_leg", <#if data.leggingsModelPartR?has_content>model.${data.leggingsModelPartR}<#else>new ModelPart(Collections.emptyList(), Collections.emptyMap())</#if>,
						"head", new ModelPart(Collections.emptyList(), Map.of(
							"hat", new ModelPart(Collections.emptyList(), Collections.emptyMap())
						)),
						"body", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
						"right_arm", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
						"left_arm", new ModelPart(Collections.emptyList(), Collections.emptyMap())
					)))
					<#if data.leggingsTranslucency>
					<#assign translucentBufferUsed = true>
					{
						@Override
						public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
							super.renderToBuffer(poseStack, getTranslucentBuffer(buffer, getArmorTexture(null, null, null, null)), packedLight, packedOverlay, color);
						}
					}
					</#if>;
				}
				return armorModel;
			}
			</#if>

			@Override public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type, EquipmentClientInfo.Layer layer, Identifier original) {
				return armorTexture;
			}
		}, ${JavaModName}Items.${REGISTRYNAME}_LEGGINGS.get());
		</#if>

		<#if data.enableBoots>
		event.registerItem(new IClientItemExtensions() {
			<#if data.bootsModelTexture?has_content && data.bootsModelTexture != "From armor">
			private final Identifier armorTexture = Identifier.parse("${modid}:textures/entities/${data.bootsModelTexture}");
			<#else>
			private final Identifier armorTexture = Identifier.parse("${modid}:textures/models/armor/${data.armorTextureFile}_layer_1.png");
			</#if>

			<#if data.bootsModelName != "Default" && data.getBootsModel()?? && data.bootsModelPartL?has_content && data.bootsModelPartR?has_content>
			private HumanoidModel<?> armorModel = null;
			@Override public Model getHumanoidArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model original) {
				if (armorModel == null) {
					${data.bootsModelName} model = new ${data.bootsModelName}(Minecraft.getInstance().getEntityModels().bakeLayer(${data.bootsModelName}.LAYER_LOCATION));
					armorModel = new HumanoidModel<>(new ModelPart(Collections.emptyList(), Map.of(
						"left_leg", model.${data.bootsModelPartL},
						"right_leg", model.${data.bootsModelPartR},
						"head", new ModelPart(Collections.emptyList(), Map.of(
							"hat", new ModelPart(Collections.emptyList(), Collections.emptyMap())
						)),
						"body", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
						"right_arm", new ModelPart(Collections.emptyList(), Collections.emptyMap()),
						"left_arm", new ModelPart(Collections.emptyList(), Collections.emptyMap())
					)))
					<#if data.bootsTranslucency>
					<#assign translucentBufferUsed = true>
					{
						@Override
						public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
							super.renderToBuffer(poseStack, getTranslucentBuffer(buffer, getArmorTexture(null, null, null, null)), packedLight, packedOverlay, color);
						}
					}
					</#if>;
				}
				return armorModel;
			}
			</#if>

			@Override public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type, EquipmentClientInfo.Layer layer, Identifier original) {
				return armorTexture;
			}
		}, ${JavaModName}Items.${REGISTRYNAME}_BOOTS.get());
		</#if>
	}

	<#if translucentBufferUsed>
	private static VertexConsumer getTranslucentBuffer(VertexConsumer original, Identifier texture) {
		if (Minecraft.getInstance().gameRenderer.featureRenderDispatcher().featureRenderers.get(ModelFeatureRenderer.TYPE) instanceof RenderTypeFeatureRenderer<?> featureRenderer && featureRenderer.currentGroup != null)
			return featureRenderer.getVertexBuilder(RenderTypes.entityTranslucent(texture));
		return original;
	}
	</#if>

}
<#-- @formatter:on -->