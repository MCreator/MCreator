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
<#assign model = "HumanoidModel">
<#assign armorLayer = "PLAYER">
<#assign illager = data.mobModelName == "Pillager" || data.mobModelName == "Vindicator"
	|| data.mobModelName == "Evoker" || data.mobModelName == "Illusioner">

<#if data.mobModelName == "Chicken">
	<#assign rootPart = "context.bakeLayer(ModelLayers.CHICKEN)">
	<#assign model = "ChickenModel">
<#elseif data.mobModelName == "Cod">
	<#assign rootPart = "context.bakeLayer(ModelLayers.COD)">
	<#assign model = "CodModel">
<#elseif data.mobModelName == "Cow">
	<#assign rootPart = "context.bakeLayer(ModelLayers.COW)">
	<#assign model = "CowModel">
<#elseif data.mobModelName == "Creeper">
	<#assign rootPart = "context.bakeLayer(ModelLayers.CREEPER)">
	<#assign model = "CreeperModel">
<#elseif data.mobModelName == "Ghast">
	<#assign rootPart = "context.bakeLayer(ModelLayers.GHAST)">
	<#assign model = "GhastModel">
<#elseif data.mobModelName == "Ocelot">
	<#assign rootPart = "context.bakeLayer(ModelLayers.OCELOT)">
	<#assign model = "OcelotModel">
<#elseif data.mobModelName == "Pig">
	<#assign rootPart = "context.bakeLayer(ModelLayers.PIG)">
	<#assign model = "PigModel">
<#elseif data.mobModelName == "Piglin">
	<#assign rootPart = "context.bakeLayer(ModelLayers.PIGLIN)">
	<#assign model = "PiglinModel">
<#elseif data.mobModelName == "Slime">
	<#assign rootPart = "context.bakeLayer(ModelLayers.SLIME)">
	<#assign model = "SlimeModel">
<#elseif data.mobModelName == "Salmon">
	<#assign rootPart = "context.bakeLayer(ModelLayers.SALMON)">
	<#assign model = "SalmonModel">
<#elseif data.mobModelName == "Spider">
	<#assign rootPart = "context.bakeLayer(ModelLayers.SPIDER)">
	<#assign model = "SpiderModel">
<#elseif data.mobModelName == "Villager">
	<#assign rootPart = "context.bakeLayer(ModelLayers.VILLAGER)">
	<#assign model = "VillagerModel">
<#elseif data.mobModelName == "Silverfish">
	<#assign rootPart = "context.bakeLayer(ModelLayers.SILVERFISH)">
	<#assign model = "SilverfishModel">
<#elseif data.mobModelName == "Witch">
	<#assign rootPart = "context.bakeLayer(ModelLayers.WITCH)">
	<#assign model = "WitchModel">
<#elseif data.mobModelName == "Skeleton">
	<#assign rootPart = "context.bakeLayer(ModelLayers.SKELETON)">
	<#assign model = name + "Renderer.GenericSkeletonModel">
	<#assign armorLayer = "SKELETON">
	<#assign humanoid = true>
<#elseif data.mobModelName == "Zombie">
	<#assign rootPart = "context.bakeLayer(ModelLayers.ZOMBIE)">
	<#assign model = name + "Renderer.GenericZombieModel">
	<#assign armorLayer = "ZOMBIE">
	<#assign humanoid = true>
<#elseif illager>
	<#assign rootPart = "context.bakeLayer(ModelLayers." + data.mobModelName?upper_case + ")">
	<#assign model = name + "Renderer.GenericIllagerModel">
<#elseif !data.isBuiltInModel()>
	<#assign rootPart = "context.bakeLayer(${data.mobModelName}.LAYER_LOCATION)">
	<#assign model = data.mobModelName>
<#else>
	<#assign rootPart = "context.bakeLayer(ModelLayers.PLAYER)">
	<#assign model = "HumanoidModel">
	<#assign humanoid = true>
</#if>

<#assign animAfterModel = humanoid || illager>

<#assign model = model + "<" + name + "Entity>">

<@javacompress>
public class ${name}Renderer extends <#if humanoid>Humanoid</#if>MobRenderer<${name}Entity, ${model}> {

	private final ResourceLocation entityTexture = ResourceLocation.parse("${modid}:textures/entities/${data.mobModelTexture}");

	public ${name}Renderer(EntityRendererProvider.Context context) {
		super(context, new <#if keyframeAnimations?has_content>AnimatedModel<#else>${model}</#if>(${rootPart}), ${data.modelShadowSize}f);

		<#if humanoid>
		this.addLayer(new HumanoidArmorLayer(this, new HumanoidModel(context.bakeLayer(ModelLayers.${armorLayer}_INNER_ARMOR)),
				new HumanoidModel(context.bakeLayer(ModelLayers.${armorLayer}_OUTER_ARMOR)), context.getModelManager()));
		<#elseif data.mobModelName == "Villager" || data.mobModelName == "Witch">
		this.addLayer(new CrossedArmsItemLayer<>(this, context.getItemInHandRenderer()));
		<#elseif illager>
		this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getItemInHandRenderer()));
		<#if data.mobModelName != "Pillager">
		this.addLayer(new ItemInHandLayer<${name}Entity, ${model}>(this, context.getItemInHandRenderer()) {
			@Override public void render(PoseStack poseStack, MultiBufferSource bufferSource, int light, ${name}Entity entity,
					float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
				if (!this.getParentModel().areArmsCrossed())
					super.render(poseStack, bufferSource, light, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
			}
		});
		<#else>
		this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
		</#if>
		</#if>

		<#list data.modelLayers as layer>
		this.addLayer(new RenderLayer<${name}Entity, ${model}>(this) {
			final ResourceLocation LAYER_TEXTURE = ResourceLocation.parse("${modid}:textures/entities/${layer.texture}");
			<#if layer.model != "Default">
				final EntityModel LAYER_MODEL = new ${layer.model}(Minecraft.getInstance().getEntityModels().bakeLayer(${layer.model}.LAYER_LOCATION));
			</#if>

			<@javacompress>
			@Override public void render(PoseStack poseStack, MultiBufferSource bufferSource, int light,
						${name}Entity entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
				<#if layer.syncedDataCondition??>
				if (entity.getEntityData().get(${name}Entity.DATA_${layer.syncedDataCondition})) {
				<#elseif hasProcedure(layer.condition)>
				Level world = entity.level();
				double x = entity.getX();
				double y = entity.getY();
				double z = entity.getZ();
				if (<@procedureOBJToConditionCode layer.condition/>) {
				</#if>

				VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.<#if layer.glow>eyes<#else>entityCutoutNoCull</#if>(LAYER_TEXTURE));
				<#if layer.model != "Default">
					this.getParentModel().copyPropertiesTo(LAYER_MODEL);
					LAYER_MODEL.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
					LAYER_MODEL.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
					LAYER_MODEL.renderToBuffer(poseStack, vertexConsumer, light,
						<#if layer.disableHurtOverlay>OverlayTexture.NO_OVERLAY<#else>LivingEntityRenderer.getOverlayCoords(entity, 0)</#if>);
				<#else>
					this.getParentModel().renderToBuffer(poseStack, vertexConsumer, light,
						<#if layer.disableHurtOverlay>OverlayTexture.NO_OVERLAY<#else>LivingEntityRenderer.getOverlayCoords(entity, 0)</#if>);
				</#if>

				<#if layer.syncedDataCondition?? || hasProcedure(layer.condition)>}</#if>
			}
			</@javacompress>
		});
		</#list>
	}

	<#if data.mobModelName == "Villager" || illager || data.breedable || (data.visualScale?? && (data.visualScale.getFixedValue() != 1 || hasProcedure(data.visualScale)))>
	@Override protected void scale(${name}Entity entity, PoseStack poseStack, float f) {
		<#if hasProcedure(data.visualScale)>
			Level world = entity.level();
			double x = entity.getX();
			double y = entity.getY();
			double z = entity.getZ();
			float scale = (float) <@procedureOBJToNumberCode data.visualScale/>;
			poseStack.scale(scale, scale, scale);
		<#elseif data.visualScale?? && data.visualScale.getFixedValue() != 1>
			poseStack.scale(${data.visualScale.getFixedValue()}f, ${data.visualScale.getFixedValue()}f, ${data.visualScale.getFixedValue()}f);
		</#if>
		<#if data.mobModelName == "Villager" || illager>
			poseStack.scale(0.9375f, 0.9375f, 0.9375f);
		</#if>
		<#if data.breedable>
			poseStack.scale(entity.getAgeScale(), entity.getAgeScale(), entity.getAgeScale());

		</#if>
	}
	</#if>

	@Override public ResourceLocation getTextureLocation(${name}Entity entity) {
		return entityTexture;
	}

	<#if data.transparentModelCondition?? && (hasProcedure(data.transparentModelCondition) || data.transparentModelCondition.getFixedValue())>
	@Override protected boolean isBodyVisible(${name}Entity entity) {
		<#if hasProcedure(data.transparentModelCondition)>
		Level world = entity.level();
		double x = entity.getX();
		double y = entity.getY();
		double z = entity.getZ();
		</#if>
		return <@procedureOBJToConditionCode data.transparentModelCondition false true/>;
	}
	</#if>

	<#if data.isShakingCondition?? && (hasProcedure(data.isShakingCondition) || data.isShakingCondition.getFixedValue())>
	@Override protected boolean isShaking(${name}Entity entity) {
		<#if hasProcedure(data.isShakingCondition)>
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

		private final ModelPart root;

		private final HierarchicalModel animator = new HierarchicalModel<${name}Entity>() {
			@Override public ModelPart root() {
				return root;
			}

			@Override public void setupAnim(${name}Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
				<#if !animAfterModel> <#-- HumanoidModel resets its pose in its setupAnim which is called before this one for this special case -->
				this.root().getAllParts().forEach(ModelPart::resetPose);
				</#if>
				<#list keyframeAnimations as animation>
					<#if !animation.walking>
						this.animate(entity.animationState${animation?index}, ${animation.animation}, ageInTicks, ${animation.speed}f);
					<#else>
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
						</#if>
						this.animateWalk(${animation.animation}, limbSwing, limbSwingAmount, ${animation.speed}f, ${animation.amplitude}f);
					</#if>
				</#list>
			}
		};

		public AnimatedModel(ModelPart root) {
			super(root);
			this.root = root;
		}

		@Override public void setupAnim(${name}Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
			<#if animAfterModel>
			super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
			animator.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
			<#else>
			animator.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
			super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
			</#if>
		}

	}
	</#if>

	<#if data.mobModelName == "Skeleton">
	public static class GenericSkeletonModel<T extends net.minecraft.world.entity.Mob> extends HumanoidModel<T> {

		public GenericSkeletonModel(ModelPart root) {
			super(root);
		}

		@Override public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
			this.rightArmPose = HumanoidModel.ArmPose.EMPTY;
			this.leftArmPose = HumanoidModel.ArmPose.EMPTY;
			if (entity.isAggressive() && entity.getMainHandItem().is(net.minecraft.world.item.Items.BOW)) {
				if (entity.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT)
					this.rightArmPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
				else
					this.leftArmPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
			}
			super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
		}

		@Override public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
			super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
			if (entity.isAggressive() && !entity.getMainHandItem().is(net.minecraft.world.item.Items.BOW)) {
				float swing = net.minecraft.util.Mth.sin(this.attackTime * (float) Math.PI);
				float swingEased = net.minecraft.util.Mth.sin((1.0F - (1.0F - this.attackTime) * (1.0F - this.attackTime)) * (float) Math.PI);
				this.rightArm.zRot = 0.0F;
				this.leftArm.zRot = 0.0F;
				this.rightArm.yRot = -(0.1F - swing * 0.6F);
				this.leftArm.yRot = 0.1F - swing * 0.6F;
				this.rightArm.xRot = (float) (-Math.PI / 2);
				this.leftArm.xRot = (float) (-Math.PI / 2);
				this.rightArm.xRot -= swing * 1.2F - swingEased * 0.4F;
				this.leftArm.xRot -= swing * 1.2F - swingEased * 0.4F;
				net.minecraft.client.model.AnimationUtils.bobArms(this.rightArm, this.leftArm, ageInTicks);
			}
		}

		@Override public void translateToHand(net.minecraft.world.entity.HumanoidArm arm, com.mojang.blaze3d.vertex.PoseStack poseStack) {
			float offset = arm == net.minecraft.world.entity.HumanoidArm.RIGHT ? 1.0F : -1.0F;
			ModelPart part = this.getArm(arm);
			part.x += offset;
			part.translateAndRotate(poseStack);
			part.x -= offset;
		}

	}
	<#elseif data.mobModelName == "Zombie">
	public static class GenericZombieModel<T extends net.minecraft.world.entity.Mob> extends HumanoidModel<T> {

		public GenericZombieModel(ModelPart root) {
			super(root);
		}

		@Override public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
			super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
			net.minecraft.client.model.AnimationUtils.animateZombieArms(this.leftArm, this.rightArm, entity.isAggressive(), this.attackTime, ageInTicks);
		}

	}
	<#elseif illager>
	public static class GenericIllagerModel<T extends net.minecraft.world.entity.Mob> extends net.minecraft.client.model.HierarchicalModel<T>
			implements net.minecraft.client.model.ArmedModel, net.minecraft.client.model.HeadedModel {

		private final ModelPart root;
		private final ModelPart head;
		private final ModelPart hat;
		private final ModelPart arms;
		private final ModelPart leftLeg;
		private final ModelPart rightLeg;
		private final ModelPart rightArm;
		private final ModelPart leftArm;

		public GenericIllagerModel(ModelPart root) {
			this.root = root;
			this.head = root.getChild("head");
			this.hat = this.head.getChild("hat");
			this.hat.visible = <#if data.mobModelName == "Illusioner">true<#else>false</#if>;
			this.arms = root.getChild("arms");
			this.leftLeg = root.getChild("left_leg");
			this.rightLeg = root.getChild("right_leg");
			this.leftArm = root.getChild("left_arm");
			this.rightArm = root.getChild("right_arm");
		}

		@Override public ModelPart root() {
			return this.root;
		}

		private net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose getArmPose(T entity) {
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
					return net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose.SPELLCASTING;
				</#list>
			</#if>
			<#if (data.mobModelName == "Vindicator" || data.mobModelName == "Evoker") && data.mobBehaviourType == "Raider">
			if (entity instanceof net.minecraft.world.entity.raid.Raider raider && raider.isCelebrating())
				return net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose.CELEBRATING;
			</#if>
			<#if data.mobModelName == "Evoker">
			return net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose.CROSSED;
			<#else>
			net.minecraft.world.item.ItemStack mainHand = entity.getMainHandItem();
			if (entity.isUsingItem() && entity.getUseItem().getItem() instanceof net.minecraft.world.item.CrossbowItem)
				return net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose.CROSSBOW_CHARGE;
			<#if data.mobModelName == "Vindicator" || data.mobModelName == "Illusioner">
			if (!entity.isAggressive())
				return net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose.CROSSED;
			</#if>
			if (mainHand.getItem() instanceof net.minecraft.world.item.CrossbowItem)
				return net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose.CROSSBOW_HOLD;
			if (entity.isAggressive())
				return mainHand.getItem() instanceof net.minecraft.world.item.BowItem ?
						net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose.BOW_AND_ARROW :
						net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose.ATTACKING;
			return net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose.NEUTRAL;
			</#if>
		}

		@Override public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
			this.root().getAllParts().forEach(ModelPart::resetPose);
			this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
			this.head.xRot = headPitch * ((float) Math.PI / 180F);
			if (this.riding) {
				this.rightArm.xRot = (-(float) Math.PI / 5F);
				this.rightArm.yRot = 0.0F;
				this.rightArm.zRot = 0.0F;
				this.leftArm.xRot = (-(float) Math.PI / 5F);
				this.leftArm.yRot = 0.0F;
				this.leftArm.zRot = 0.0F;
				this.rightLeg.xRot = -1.4137167F;
				this.rightLeg.yRot = ((float) Math.PI / 10F);
				this.rightLeg.zRot = 0.07853982F;
				this.leftLeg.xRot = -1.4137167F;
				this.leftLeg.yRot = (-(float) Math.PI / 10F);
				this.leftLeg.zRot = -0.07853982F;
			} else {
				this.rightArm.xRot = net.minecraft.util.Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 2.0F * limbSwingAmount * 0.5F;
				this.rightArm.yRot = 0.0F;
				this.rightArm.zRot = 0.0F;
				this.leftArm.xRot = net.minecraft.util.Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
				this.leftArm.yRot = 0.0F;
				this.leftArm.zRot = 0.0F;
				this.rightLeg.xRot = net.minecraft.util.Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount * 0.5F;
				this.rightLeg.yRot = 0.0F;
				this.rightLeg.zRot = 0.0F;
				this.leftLeg.xRot = net.minecraft.util.Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount * 0.5F;
				this.leftLeg.yRot = 0.0F;
				this.leftLeg.zRot = 0.0F;
			}

			net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose pose = this.getArmPose(entity);
			if (pose == net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose.ATTACKING) {
				if (entity.getMainHandItem().isEmpty()) {
					net.minecraft.client.model.AnimationUtils.animateZombieArms(this.leftArm, this.rightArm, true, this.attackTime, ageInTicks);
				} else {
					net.minecraft.client.model.AnimationUtils.swingWeaponDown(this.rightArm, this.leftArm, entity, this.attackTime, ageInTicks);
				}
			} else if (pose == net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose.BOW_AND_ARROW) {
				this.rightArm.yRot = -0.1F + this.head.yRot;
				this.rightArm.xRot = (-(float) Math.PI / 2F) + this.head.xRot;
				this.leftArm.xRot = -0.9424779F + this.head.xRot;
				this.leftArm.yRot = this.head.yRot - 0.4F;
				this.leftArm.zRot = ((float) Math.PI / 2F);
			} else if (pose == net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose.CROSSBOW_HOLD) {
				net.minecraft.client.model.AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, this.head, true);
			} else if (pose == net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose.CROSSBOW_CHARGE) {
				net.minecraft.client.model.AnimationUtils.animateCrossbowCharge(this.rightArm, this.leftArm, entity, true);
			} else if (pose == net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose.SPELLCASTING) {
				this.rightArm.z = 0.0F;
				this.rightArm.x = -5.0F;
				this.leftArm.z = 0.0F;
				this.leftArm.x = 5.0F;
				this.rightArm.xRot = net.minecraft.util.Mth.cos(ageInTicks * 0.6662F) * 0.25F;
				this.leftArm.xRot = net.minecraft.util.Mth.cos(ageInTicks * 0.6662F) * 0.25F;
				this.rightArm.zRot = 2.3561945F;
				this.leftArm.zRot = -2.3561945F;
				this.rightArm.yRot = 0.0F;
				this.leftArm.yRot = 0.0F;
			} else if (pose == net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose.CELEBRATING) {
				this.rightArm.z = 0.0F;
				this.rightArm.x = -5.0F;
				this.rightArm.xRot = net.minecraft.util.Mth.cos(ageInTicks * 0.6662F) * 0.05F;
				this.rightArm.zRot = 2.670354F;
				this.rightArm.yRot = 0.0F;
				this.leftArm.z = 0.0F;
				this.leftArm.x = 5.0F;
				this.leftArm.xRot = net.minecraft.util.Mth.cos(ageInTicks * 0.6662F) * 0.05F;
				this.leftArm.zRot = -2.3561945F;
				this.leftArm.yRot = 0.0F;
			}

			boolean crossedArms = pose == net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose.CROSSED;
			this.arms.visible = crossedArms;
			this.leftArm.visible = !crossedArms;
			this.rightArm.visible = !crossedArms;
		}

		private ModelPart getArm(net.minecraft.world.entity.HumanoidArm arm) {
			return arm == net.minecraft.world.entity.HumanoidArm.LEFT ? this.leftArm : this.rightArm;
		}

		public boolean areArmsCrossed() {
			return this.arms.visible;
		}

		public ModelPart getHat() {
			return this.hat;
		}

		@Override public ModelPart getHead() {
			return this.head;
		}

		@Override public void translateToHand(net.minecraft.world.entity.HumanoidArm arm, com.mojang.blaze3d.vertex.PoseStack poseStack) {
			this.getArm(arm).translateAndRotate(poseStack);
		}

	}
	</#if>

}
</@javacompress>
