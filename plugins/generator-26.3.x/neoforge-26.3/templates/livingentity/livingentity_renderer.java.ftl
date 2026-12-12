<#--
 # MCreator (https://mcreator.net/)
 # Copyright (C) 2012-2020, Pylo
 # Copyright (C) 2020-2022, Pylo, opensource contributors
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

package ${package}.client.renderer;

<#assign humanoid = false>
<#assign model = "HumanoidModel<HumanoidRenderState>">
<#assign renderState = "HumanoidRenderState">

<#if data.mobModelName == "Chicken">
	<#assign rootPart = "context.bakeLayer(ModelLayers.CHICKEN)">
	<#assign model = "AdultChickenModel">
	<#assign renderState = "ChickenRenderState">
<#elseif data.mobModelName == "Cod">
	<#assign rootPart = "context.bakeLayer(ModelLayers.COD)">
	<#assign model = "CodModel">
	<#assign renderState = "LivingEntityRenderState">
<#elseif data.mobModelName == "Cow">
	<#assign rootPart = "context.bakeLayer(ModelLayers.COW)">
	<#assign model = "CowModel">
	<#assign renderState = "LivingEntityRenderState">
<#elseif data.mobModelName == "Creeper">
	<#assign rootPart = "context.bakeLayer(ModelLayers.CREEPER)">
	<#assign model = "CreeperModel">
	<#assign renderState = "CreeperRenderState">
<#elseif data.mobModelName == "Ghast">
	<#assign rootPart = "context.bakeLayer(ModelLayers.GHAST)">
	<#assign model = "GhastModel">
	<#assign renderState = "GhastRenderState">
<#elseif data.mobModelName == "Ocelot">
	<#assign rootPart = "context.bakeLayer(ModelLayers.OCELOT)">
	<#assign model = "AdultOcelotModel">
	<#assign renderState = "FelineRenderState">
<#elseif data.mobModelName == "Pig">
	<#assign rootPart = "context.bakeLayer(ModelLayers.PIG)">
	<#assign model = "PigModel">
	<#assign renderState = "LivingEntityRenderState">
<#elseif data.mobModelName == "Piglin">
	<#assign rootPart = "context.bakeLayer(ModelLayers.PIGLIN)">
	<#assign model = "AdultPiglinModel">
	<#assign renderState = "PiglinRenderState">
<#elseif data.mobModelName == "Slime">
	<#assign rootPart = "context.bakeLayer(ModelLayers.SLIME)">
	<#assign model = "SlimeModel">
	<#assign renderState = "LivingEntityRenderState">
<#elseif data.mobModelName == "Salmon">
	<#assign rootPart = "context.bakeLayer(ModelLayers.SALMON)">
	<#assign model = "SalmonModel">
	<#assign renderState = "SalmonRenderState">
<#elseif data.mobModelName == "Spider">
	<#assign rootPart = "context.bakeLayer(ModelLayers.SPIDER)">
	<#assign model = "SpiderModel">
	<#assign renderState = "LivingEntityRenderState">
<#elseif data.mobModelName == "Villager">
	<#assign rootPart = "context.bakeLayer(ModelLayers.VILLAGER)">
	<#assign model = "VillagerModel">
	<#assign renderState = "VillagerRenderState">
<#elseif data.mobModelName == "Silverfish">
	<#assign rootPart = "context.bakeLayer(ModelLayers.SILVERFISH)">
	<#assign model = "SilverfishModel">
	<#assign renderState = "LivingEntityRenderState">
<#elseif data.mobModelName == "Witch">
	<#assign rootPart = "context.bakeLayer(ModelLayers.WITCH)">
	<#assign model = "WitchModel">
	<#assign renderState = "WitchRenderState">
<#elseif !data.isBuiltInModel()>
	<#assign rootPart = "context.bakeLayer(${data.mobModelName}.LAYER_LOCATION)">
	<#assign model = data.mobModelName>
	<#assign renderState = "LivingEntityRenderState">
<#else>
	<#assign rootPart = "context.bakeLayer(ModelLayers.PLAYER)">
	<#assign model = "HumanoidModel<HumanoidRenderState>">
	<#assign renderState = "HumanoidRenderState">
	<#assign humanoid = true>
</#if>

<#assign stateForAnimations = renderState>
<#if data.mobModelName == "Slime" || data.mobModelName == "Silverfish"> <#-- special handling for silverfish and slime -->
	<#assign stateForAnimations = "EntityRenderState">
</#if>

<#assign needsEntityInState = false>

<@javacompress>
public class ${name}Renderer extends <#if humanoid>Humanoid</#if>MobRenderer<${name}Entity, ${renderState}, ${model}> {

	private final Identifier entityTexture = Identifier.parse("${modid}:textures/entities/${data.mobModelTexture}");

	public ${name}Renderer(EntityRendererProvider.Context context) {
		super(context, new <#if data.animations?has_content>AnimatedModel<#else>${model}</#if>(${rootPart}), ${data.modelShadowSize}f);

		<#if humanoid>
		this.addLayer(new HumanoidArmorLayer(this, ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel::new), context.getEquipmentRenderer()));
		<#elseif data.mobModelName == "Villager" || data.mobModelName == "Witch">
		this.addLayer(new CrossedArmsItemLayer<>(this));
		</#if>

		<#list data.modelLayers as layer>
		<#if layer.renderType == "glow">
			<#assign layerRenderType = "eyes">
		<#elseif layer.renderType == "translucent">
			<#assign layerRenderType = "entityTranslucent">
		<#elseif layer.renderType == "translucent_cull">
			<#assign layerRenderType = "entityTranslucentCull">
		<#elseif layer.renderType == "translucent_glow">
			<#assign layerRenderType = "entityTranslucentEmissive">
		<#else>
			<#assign layerRenderType = "entityCutout">
		</#if>
		this.addLayer(new RenderLayer<>(this) {
			final Identifier LAYER_TEXTURE = Identifier.parse("${modid}:textures/entities/${layer.texture}");
			final RenderType RENDER_TYPE = RenderTypes.${layerRenderType}(LAYER_TEXTURE);
			<#if layer.model != "Default">
				final EntityModel LAYER_MODEL = new ${layer.model}(Minecraft.getInstance().getEntityModels().bakeLayer(${layer.model}.LAYER_LOCATION));
			</#if>

			<@javacompress>
			@Override public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, ${renderState} state, float headYaw, float headPitch) {
				<#assign layerEntityDefined = false>
				<#if layer.syncedDataCondition??>
				<#assign needsEntityInState = true>
				if (state.getRenderData(ENTITY_KEY).getEntityData().get(${name}Entity.DATA_${layer.syncedDataCondition})) {
				<#elseif hasProcedure(layer.condition)>
				<#assign needsEntityInState = true>
				<#assign layerEntityDefined = true>
				Entity entity = state.getRenderData(ENTITY_KEY);
				Level world = entity.level();
				double x = entity.getX();
				double y = entity.getY();
				double z = entity.getZ();
				if (<@procedureOBJToConditionCode layer.condition/>) {
				</#if>

				<#if layer.isTranslucent()>
					<#if hasProcedure(layer.opacity)>
					<#if !layerEntityDefined>
					<#assign needsEntityInState = true>
					Entity entity = state.getRenderData(ENTITY_KEY);
					</#if>
					float alpha = (float) <@procedureToRetvalCode name=layer.opacity.getName() dependencies=layer.opacity.getDependencies(generator.getWorkspace())
						customVals={"x": "entity.getX()", "y": "entity.getY()", "z": "entity.getZ()", "world": "entity.level()", "entity": "entity"}/>;
					<#else>
					float alpha = ${layer.opacity.getFixedValue()}f;
					</#if>
					int layerColor = (Math.round(Math.max(0.0f, Math.min(1.0f, alpha)) * 255.0f) << 24) | 0x00FFFFFF;
				<#else>
					int layerColor = -1;
				</#if>

				<#if layer.model != "Default">
					LAYER_MODEL.setupAnim(state);
					submitNodeCollector.order(${layer?index + 1}).submitModel(LAYER_MODEL, state, poseStack, RENDER_TYPE, light,
						<#if layer.disableHurtOverlay>OverlayTexture.NO_OVERLAY<#else>LivingEntityRenderer.getOverlayCoords(state, 0)</#if>, layerColor, null, state.outlineColor);
				<#else>
					submitNodeCollector.order(${layer?index + 1}).submitModel(this.getParentModel(), state, poseStack, RENDER_TYPE, light,
						<#if layer.disableHurtOverlay>OverlayTexture.NO_OVERLAY<#else>LivingEntityRenderer.getOverlayCoords(state, 0)</#if>, layerColor, null, state.outlineColor);
				</#if>

				<#if layer.syncedDataCondition?? || hasProcedure(layer.condition)>}</#if>
			}
			</@javacompress>
		});
		</#list>
	}

	@Override public ${renderState} createRenderState() {
		return new ${renderState}();
	}

	@Override public void extractRenderState(${name}Entity entity, ${renderState} state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		<#if data.mobModelName == "Villager" || data.mobModelName == "Witch">
		if (state instanceof HoldingEntityRenderState holdingState) {
			this.itemModelResolver.updateForLiving(holdingState.heldItem, entity.getMainHandItem(), ItemDisplayContext.GROUND, entity);
		}
		</#if>
	}

	@Override public Identifier getTextureLocation(${renderState} state) {
		return entityTexture;
	}

	<#if data.modelRenderType?? && data.modelRenderType != "normal">
	<#assign modelRenderTypeMethod = {"glow": "eyes", "translucent": "entityTranslucent", "translucent_cull": "entityTranslucentCull", "translucent_glow": "entityTranslucentEmissive"}[data.modelRenderType]>
	@Override protected RenderType getRenderType(${renderState} state, boolean bodyVisible, boolean translucent, boolean glowing) {
		if (bodyVisible)
			return RenderTypes.${modelRenderTypeMethod}(this.getTextureLocation(state));
		return super.getRenderType(state, bodyVisible, translucent, glowing);
	}

	<#if data.modelRenderType?starts_with("translucent") && data.modelOpacity?? && (hasProcedure(data.modelOpacity) || data.modelOpacity.getFixedValue() != 1)>
	@Override protected int getModelTint(${renderState} state) {
		<#if hasProcedure(data.modelOpacity)>
		<#assign needsEntityInState = true>
		Entity entity = state.getRenderData(ENTITY_KEY);
		Level world = entity.level();
		double x = entity.getX();
		double y = entity.getY();
		double z = entity.getZ();
		float opacity = Math.max(0.0f, Math.min(1.0f, (float) <@procedureOBJToNumberCode data.modelOpacity/>));
		<#else>
		float opacity = ${data.modelOpacity.getFixedValue()}f;
		</#if>
		return (Math.round(opacity * 255.0f) << 24) | (super.getModelTint(state) & 0x00FFFFFF);
	}
	</#if>
	</#if>

	<#if data.mobModelName == "Villager" || data.breedable || (data.visualScale?? && (data.visualScale.getFixedValue() != 1 || hasProcedure(data.visualScale)))>
	@Override protected void scale(${renderState} state, PoseStack poseStack) {
		<#if hasProcedure(data.visualScale)>
			<#assign needsEntityInState = true>
			Entity entity = state.getRenderData(ENTITY_KEY);
			Level world = entity.level();
			double x = entity.getX();
			double y = entity.getY();
			double z = entity.getZ();
			float scale = (float) <@procedureOBJToNumberCode data.visualScale/>;
			poseStack.scale(scale, scale, scale);
		<#elseif data.visualScale?? && data.visualScale.getFixedValue() != 1>
			poseStack.scale(${data.visualScale.getFixedValue()}f, ${data.visualScale.getFixedValue()}f, ${data.visualScale.getFixedValue()}f);
		</#if>
		<#if data.mobModelName == "Villager">
			poseStack.scale(0.9375f, 0.9375f, 0.9375f);
		</#if>
		<#if data.breedable>
			poseStack.scale(state.ageScale, state.ageScale, state.ageScale);
		</#if>
	}
	</#if>

	<#if data.transparentModelCondition?? && (hasProcedure(data.transparentModelCondition) || data.transparentModelCondition.getFixedValue())>
	@Override protected boolean isBodyVisible(${renderState} state) {
		<#if hasProcedure(data.transparentModelCondition)>
		<#assign needsEntityInState = true>
		Entity entity = state.getRenderData(ENTITY_KEY);
		Level world = entity.level();
		double x = entity.getX();
		double y = entity.getY();
		double z = entity.getZ();
		</#if>
		return <@procedureOBJToConditionCode data.transparentModelCondition false true/>;
	}
	</#if>

	<#if data.isShakingCondition?? && (hasProcedure(data.isShakingCondition) || data.isShakingCondition.getFixedValue())>
	@Override protected boolean isShaking(${renderState} state) {
		<#if hasProcedure(data.isShakingCondition)>
		<#assign needsEntityInState = true>
		Entity entity = state.getRenderData(ENTITY_KEY);
		Level world = entity.level();
		double x = entity.getX();
		double y = entity.getY();
		double z = entity.getZ();
		</#if>
		return <@procedureOBJToConditionCode data.isShakingCondition/>;
	}
	</#if>

	<#if data.animations?has_content>
	private static final class AnimatedModel extends ${model} {

		<#list data.animations as animation>
		private final KeyframeAnimation keyframeAnimation${animation?index};
		</#list>

		public AnimatedModel(ModelPart root) {
			super(root);
			<#list data.animations as animation>
			this.keyframeAnimation${animation?index} = safeBake(${animation.animation});
			</#list>
		}

		<#-- ideally we would not do this, but many users use animations that animate parts
			 that don't exist in their model and then complain the game is crashing -->
		private KeyframeAnimation safeBake(AnimationDefinition source) {
			try {
				return source.bake(root);
			} catch (IllegalArgumentException e) {
				return new AnimationDefinition(0, false, Map.of()).bake(root);
			}
		}

		<#if stateForAnimations == "EntityRenderState"><#-- special handling for silverfish and slime -->
		@Override public void setupAnim(EntityRenderState originalState) {
			if (originalState instanceof LivingEntityRenderState state) {
				<@setupAnim/>
			}
			super.setupAnim(originalState);
		}
		<#else>
		@Override public void setupAnim(${stateForAnimations} state) {
			<#if humanoid>
				super.setupAnim(state);
				<@setupAnim/>
			<#else>
				<@setupAnim/>
				super.setupAnim(state);
			</#if>
		}
		</#if>
	}
	</#if>

	<#if needsEntityInState>
	public static final ContextKey<${name}Entity> ENTITY_KEY = new ContextKey<>(Identifier.parse("${modid}:${registryname}_entity"));

	@EventBusSubscriber(Dist.CLIENT) public static class EntityStateAdder {

		@SubscribeEvent private static void registerRenderStateModifiersEvent(RegisterRenderStateModifiersEvent event) {
			event.registerEntityModifier(${name}Renderer.class, (entity, state) -> state.setRenderData(ENTITY_KEY, entity));
		}

	}
	</#if>

}
</@javacompress>

<#macro ensureEntityReference>
	<#if !(entityReferenceCreated!false)>
		<#assign needsEntityInState = true>
		${name}Entity entity = state.getRenderData(ENTITY_KEY);
		<#assign entityReferenceCreated = true>
	</#if>
</#macro>

<#macro setupAnim>
	<#if !humanoid> <#-- HumanoidModel resets its pose in its setupAnim which is called before this one for this special case -->
	this.root().getAllParts().forEach(ModelPart::resetPose);
	</#if>
	<#list data.animations as animation>
		<#if !animation.walking>
			<@ensureEntityReference/>
			this.keyframeAnimation${animation?index}.apply(entity.animationState${animation?index}, state.ageInTicks, ${animation.speed}f);
		<#else>
			<#if animation.syncedDataCondition??>
			<@ensureEntityReference/>
			if (entity.getEntityData().get(${name}Entity.DATA_${animation.syncedDataCondition}))
			<#elseif hasProcedure(animation.condition)>
			<@ensureEntityReference/>
			if (<@procedureCode animation.condition, {
				"x": "entity.getX()",
				"y": "entity.getY()",
				"z": "entity.getZ()",
				"entity": "entity",
				"world": "entity.level()"
			}, false/>)
			</#if>
			this.keyframeAnimation${animation?index}.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, ${animation.speed}f, ${animation.amplitude}f);
		</#if>
	</#list>
</#macro>