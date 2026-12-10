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

<#assign keyframeAnimations = data.animations?filter(a -> a.animation.getUnmappedValue() != "EVOKER_ILLUSIONER_SPELLCASTING")>

<#assign humanoid = false>
<#assign model = "HumanoidModel<HumanoidRenderState>">
<#assign renderState = "HumanoidRenderState">
<#assign armorLayer = "PLAYER_ARMOR">
<#assign armorModel = "HumanoidModel">
<#assign illager = data.mobModelName == "Pillager" || data.mobModelName == "Vindicator"
	|| data.mobModelName == "Evoker" || data.mobModelName == "Illusioner">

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
<#elseif data.mobModelName == "Skeleton">
	<#assign rootPart = "context.bakeLayer(ModelLayers.SKELETON)">
	<#assign model = "net.minecraft.client.model.monster.skeleton.SkeletonModel<net.minecraft.client.renderer.entity.state.SkeletonRenderState>">
	<#assign renderState = "net.minecraft.client.renderer.entity.state.SkeletonRenderState">
	<#assign armorLayer = "SKELETON_ARMOR">
	<#assign armorModel = "net.minecraft.client.model.monster.skeleton.SkeletonModel">
	<#assign humanoid = true>
<#elseif data.mobModelName == "Zombie">
	<#assign rootPart = "context.bakeLayer(ModelLayers.ZOMBIE)">
	<#assign model = "net.minecraft.client.model.monster.zombie.ZombieModel<net.minecraft.client.renderer.entity.state.ZombieRenderState>">
	<#assign renderState = "net.minecraft.client.renderer.entity.state.ZombieRenderState">
	<#assign armorLayer = "ZOMBIE_ARMOR">
	<#assign armorModel = "net.minecraft.client.model.monster.zombie.ZombieModel">
	<#assign humanoid = true>
<#elseif illager>
	<#assign rootPart = "context.bakeLayer(ModelLayers." + data.mobModelName?upper_case + ")">
	<#assign model = "net.minecraft.client.model.monster.illager.IllagerModel<net.minecraft.client.renderer.entity.state.IllagerRenderState>">
	<#assign renderState = "net.minecraft.client.renderer.entity.state.IllagerRenderState">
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

<#assign animAfterModel = humanoid || illager>

<#assign stateForAnimations = renderState>
<#if data.mobModelName == "Slime" || data.mobModelName == "Silverfish"> <#-- special handling for silverfish and slime -->
	<#assign stateForAnimations = "EntityRenderState">
</#if>

<#assign needsEntityInState = false>

<@javacompress>
public class ${name}Renderer extends <#if humanoid>Humanoid</#if>MobRenderer<${name}Entity, ${renderState}, ${model}> {

	private final Identifier entityTexture = Identifier.parse("${modid}:textures/entities/${data.mobModelTexture}");

	public ${name}Renderer(EntityRendererProvider.Context context) {
		super(context, new <#if keyframeAnimations?has_content>AnimatedModel<#else>${model}</#if>(${rootPart}), ${data.modelShadowSize}f);

		<#if humanoid>
		this.addLayer(new HumanoidArmorLayer(this, ArmorModelSet.bake(ModelLayers.${armorLayer}, context.getModelSet(), ${armorModel}::new), context.getEquipmentRenderer()));
		<#elseif data.mobModelName == "Villager" || data.mobModelName == "Witch">
		this.addLayer(new CrossedArmsItemLayer<>(this));
		</#if>

		<#if illager>
		this.addLayer(new net.minecraft.client.renderer.entity.layers.CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
		<#if data.mobModelName == "Illusioner">
		this.model.getHat().visible = true;
		</#if>
		<#if data.mobModelName != "Pillager">
		this.addLayer(new net.minecraft.client.renderer.entity.layers.ItemInHandLayer<${renderState}, ${model}>(this) {
			@Override public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, ${renderState} state, float yRot, float xRot) {
				if (state.armPose != net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose.CROSSED)
					super.submit(poseStack, submitNodeCollector, light, state, yRot, xRot);
			}
		});
		<#else>
		this.addLayer(new net.minecraft.client.renderer.entity.layers.ItemInHandLayer<>(this));
		</#if>
		</#if>

		<#list data.modelLayers as layer>
		this.addLayer(new RenderLayer<>(this) {
			final Identifier LAYER_TEXTURE = Identifier.parse("${modid}:textures/entities/${layer.texture}");
			final RenderType RENDER_TYPE = RenderTypes.<#if layer.glow>eyes<#else>entityCutout</#if>(LAYER_TEXTURE);
			<#if layer.model != "Default">
				final EntityModel LAYER_MODEL = new ${layer.model}(Minecraft.getInstance().getEntityModels().bakeLayer(${layer.model}.LAYER_LOCATION));
			</#if>

			<@javacompress>
			@Override public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, ${renderState} state, float headYaw, float headPitch) {
				<#if layer.syncedDataCondition??>
				<#assign needsEntityInState = true>
				if (state.getRenderData(ENTITY_KEY).getEntityData().get(${name}Entity.DATA_${layer.syncedDataCondition})) {
				<#elseif hasProcedure(layer.condition)>
				<#assign needsEntityInState = true>
				Entity entity = state.getRenderData(ENTITY_KEY);
				Level world = entity.level();
				double x = entity.getX();
				double y = entity.getY();
				double z = entity.getZ();
				if (<@procedureOBJToConditionCode layer.condition/>) {
				</#if>

				<#if layer.model != "Default">
					LAYER_MODEL.setupAnim(state);
					submitNodeCollector.submitModel(LAYER_MODEL, state, poseStack, RENDER_TYPE, light,
						<#if layer.disableHurtOverlay>OverlayTexture.NO_OVERLAY<#else>LivingEntityRenderer.getOverlayCoords(state, 0)</#if>, state.outlineColor);
				<#else>
					submitNodeCollector.submitModel(this.getParentModel(), state, poseStack, RENDER_TYPE, light,
						<#if layer.disableHurtOverlay>OverlayTexture.NO_OVERLAY<#else>LivingEntityRenderer.getOverlayCoords(state, 0)</#if>, state.outlineColor);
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
		<#if data.mobModelName == "Skeleton">
		state.isAggressive = entity.isAggressive();
		state.isHoldingBow = entity.getMainHandItem().is(net.minecraft.world.item.Items.BOW);
		<#elseif data.mobModelName == "Zombie">
		state.isAggressive = entity.isAggressive();
		<#elseif illager>
		net.minecraft.client.renderer.entity.state.ArmedEntityRenderState.extractArmedEntityRenderState(entity, state, this.itemModelResolver, partialTicks);
		state.isRiding = entity.isPassenger();
		state.mainArm = entity.getMainArm();
		state.armPose = getIllagerArmPose(entity);
		state.maxCrossbowChargeDuration = state.armPose == net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose.CROSSBOW_CHARGE ?
				net.minecraft.world.item.CrossbowItem.getChargeDuration(entity.getUseItem(), entity) : 0;
		state.ticksUsingItem = entity.getTicksUsingItem(partialTicks);
		state.isAggressive = entity.isAggressive();
		</#if>
		<#if data.mobModelName == "Villager" || data.mobModelName == "Witch">
		if (state instanceof HoldingEntityRenderState holdingState) {
			this.itemModelResolver.updateForLiving(holdingState.heldItem, entity.getMainHandItem(), ItemDisplayContext.GROUND, entity);
		}
		</#if>
	}

	<#if data.mobModelName == "Skeleton">
	@Override protected HumanoidModel.ArmPose getArmPose(${name}Entity mob, net.minecraft.world.entity.HumanoidArm arm) {
		return mob.getMainArm() == arm && mob.isAggressive() && mob.getMainHandItem().is(net.minecraft.world.item.Items.BOW) ?
				HumanoidModel.ArmPose.BOW_AND_ARROW : super.getArmPose(mob, arm);
	}

	<#elseif illager>
	private static net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose getIllagerArmPose(${name}Entity entity) {
		<#if data.mobModelName == "Evoker" || data.mobModelName == "Illusioner">
			<#list data.animations?filter(a -> a.animation.getUnmappedValue() == "EVOKER_ILLUSIONER_SPELLCASTING") as animation>
			<#if animation.syncedDataCondition??>
			if (entity.getEntityData().get(${name}Entity.DATA_${animation.syncedDataCondition}))
			<#elseif hasProcedure(animation.condition)>
			if (<@procedureCode animation.condition, {
				"x": "entity.getX()",
				"y": "entity.getY()",
				"z": "entity.getZ()",
				"entity": "entity",
				"world": "entity.level()"
			}, false/>)
			<#else>
			if (true)
			</#if>
				return net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose.SPELLCASTING;
			</#list>
		</#if>
		<#if (data.mobModelName == "Vindicator" || data.mobModelName == "Evoker") && data.mobBehaviourType == "Raider">
		if (entity.isCelebrating())
			return net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose.CELEBRATING;
		</#if>
		<#if data.mobModelName == "Evoker">
		return net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose.CROSSED;
		<#else>
		net.minecraft.world.item.ItemStack mainHand = entity.getMainHandItem();
		if (entity.isUsingItem() && entity.getUseItem().getItem() instanceof net.minecraft.world.item.CrossbowItem)
			return net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose.CROSSBOW_CHARGE;
		<#if data.mobModelName == "Vindicator" || data.mobModelName == "Illusioner">
		if (!entity.isAggressive())
			return net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose.CROSSED;
		</#if>
		if (mainHand.getItem() instanceof net.minecraft.world.item.CrossbowItem)
			return net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose.CROSSBOW_HOLD;
		if (entity.isAggressive())
			return mainHand.getItem() instanceof net.minecraft.world.item.BowItem ?
					net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose.BOW_AND_ARROW :
					net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose.ATTACKING;
		return net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose.NEUTRAL;
		</#if>
	}

	</#if>
	@Override public Identifier getTextureLocation(${renderState} state) {
		return entityTexture;
	}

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

	<#if keyframeAnimations?has_content>
	private static final class AnimatedModel extends ${model} {

		<#list keyframeAnimations as animation>
		private final KeyframeAnimation keyframeAnimation${animation?index};
		</#list>

		public AnimatedModel(ModelPart root) {
			super(root);
			<#list keyframeAnimations as animation>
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
			<#if animAfterModel>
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
	<#if !animAfterModel> <#-- HumanoidModel resets its pose in its setupAnim which is called before this one for this special case -->
	this.root().getAllParts().forEach(ModelPart::resetPose);
	</#if>
	<#list keyframeAnimations as animation>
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