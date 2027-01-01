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
<#include "mcitems.ftl">
<#include "procedures.java.ftl">
<#include "triggers.java.ftl">

package ${package}.item;

<@javacompress>
<#if modifiesDefaultComponents(data.toolType)>
@EventBusSubscriber
</#if>
<#if data.toolType == "Pickaxe" || data.toolType == "Axe" || data.toolType == "Sword" || data.toolType == "Spade"
		|| data.toolType == "Hoe" || data.toolType == "Shears" || data.toolType == "Shield" || data.toolType == "Mace" || data.toolType == "MultiTool">
public class ${name}Item extends <#if data.toolType == "Shears" || data.toolType == "Shield" || data.toolType == "Mace">${data.toolType}Item<#else>Item</#if> {

	<#if data.toolType == "Pickaxe" || data.toolType == "Axe" || data.toolType == "Sword" || data.toolType == "Spade" || data.toolType == "Hoe" || data.toolType == "MultiTool">
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(
		<#if data.blockDropsTier == "WOOD">BlockTags.INCORRECT_FOR_WOODEN_TOOL
		<#elseif data.blockDropsTier == "STONE">BlockTags.INCORRECT_FOR_STONE_TOOL
		<#elseif data.blockDropsTier == "IRON">BlockTags.INCORRECT_FOR_IRON_TOOL
		<#elseif data.blockDropsTier == "DIAMOND">BlockTags.INCORRECT_FOR_DIAMOND_TOOL
		<#elseif data.blockDropsTier == "GOLD">BlockTags.INCORRECT_FOR_GOLD_TOOL
		<#else>BlockTags.INCORRECT_FOR_NETHERITE_TOOL
		</#if>,
		${data.usageCount},
		${data.efficiency}f,
		0,
		${data.enchantability},
		TagKey.create(Registries.ITEM, Identifier.parse("${modid}:${registryname}_repair_items")) <#-- data.repairItems are put into a tag -->
	);
	</#if>

	public ${name}Item (Item.Properties properties) {
		super(
			<#if data.toolType == "MultiTool">
			TOOL_MATERIAL.applyToolProperties(properties, BlockTags.MINEABLE_WITH_PICKAXE, ${data.damageVsEntity - 1}f, ${data.attackSpeed - 4}f, 0)
			<#else>
			properties
			</#if>
			<#if data.toolType == "Pickaxe">
			.pickaxe(TOOL_MATERIAL, ${data.damageVsEntity - 1}f, ${data.attackSpeed - 4}f)
			<#elseif data.toolType == "Axe">
			.axe(TOOL_MATERIAL, ${data.damageVsEntity - 1}f, ${data.attackSpeed - 4}f)
			<#elseif data.toolType == "Spade">
			.shovel(TOOL_MATERIAL, ${data.damageVsEntity - 1}f, ${data.attackSpeed - 4}f)
			<#elseif data.toolType == "Hoe">
			.hoe(TOOL_MATERIAL, ${data.damageVsEntity - 1}f, ${data.attackSpeed - 4}f)
			<#elseif data.toolType == "Sword">
			.sword(TOOL_MATERIAL, ${data.damageVsEntity - 1}f, ${data.attackSpeed - 4}f)
			<#elseif data.toolType == "Mace">
			.component(DataComponents.TOOL, MaceItem.createToolProperties())
			.component(DataComponents.WEAPON, new Weapon(1))
			<#if data.repairItems?has_content>
			.repairable(TagKey.create(Registries.ITEM, Identifier.parse("${modid}:${registryname}_repair_items")))
			</#if>
			<#elseif data.toolType == "MultiTool">
			.attributes(<@itemAttributeModifiers true/>)
			<#elseif data.toolType == "Shield">
			.repairable(TagKey.create(Registries.ITEM, Identifier.parse("${modid}:${registryname}_repair_items")))
			.component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK)
			.equippableUnswappable(EquipmentSlot.OFFHAND)
			.delayedComponent(DataComponents.BLOCKS_ATTACKS, context -> new BlocksAttacks(
				0.25f,
				1,
				List.of(new BlocksAttacks.DamageReduction(90.0f, Optional.empty(), 0, 1)),
				new BlocksAttacks.ItemDamageFunction(3, 1, 1),
				Optional.of(context.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
				Optional.of(SoundEvents.SHIELD_BLOCK),
				Optional.of(SoundEvents.SHIELD_BREAK)
			))
			<#elseif data.toolType == "Shears">
			.component(DataComponents.TOOL, ShearsItem.createToolProperties())
				<#if data.repairItems?has_content>
				.repairable(TagKey.create(Registries.ITEM, Identifier.parse("${modid}:${registryname}_repair_items")))
				</#if>
			</#if>
			<#if data.toolType == "Shears" || data.toolType == "Shield" || data.toolType == "Mace">
				<#if data.usageCount != 0>
				.durability(${data.usageCount})
				<#else>
				.stacksTo(1)
				</#if>
			</#if>
			<#if data.rarity != "COMMON">
			.rarity(Rarity.${data.rarity})
			</#if>
			<#if data.immuneToFire>
			.fireResistant()
			</#if>
			<#if data.enchantability != 0 && (data.toolType=="Shears" || data.toolType=="Mace")>
			.enchantable(${data.enchantability})
			</#if>
			<#if data.stayInGridWhenCrafting && data.usageCount != 0>
			.setNoCombineRepair()
			</#if>
			<#if ((data.attributeModifiers?size gt 0) && data.toolType != "MultiTool") || data.toolType == "Mace">
			.attributes(<@itemAttributeModifiers (data.toolType != "Shears" && data.toolType != "Shield")/>)
			</#if>
		);
	}

	<#if modifiesDefaultComponents(data.toolType)>
	@SubscribeEvent public static void modifyDefaultComponents(ModifyDefaultComponentsEvent event) {
		event.modify(${JavaModName}Items.${REGISTRYNAME}.get(), (builder, _, _) -> builder.set(DataComponents.MAX_DAMAGE, null));
	}
	</#if>

	<#if hasProcedure(data.additionalDropCondition) && data.toolType!="MultiTool">
	@Override public boolean isCorrectToolForDrops(ItemStack itemstack, BlockState blockstate) {
		return super.isCorrectToolForDrops(itemstack, blockstate) && <@procedureCode data.additionalDropCondition, {
		"itemstack": "itemstack",
		"blockstate": "blockstate"
		}, false/>;
	}
	</#if>

	<#if data.toolType=="Shears">
		@Override public float getDestroySpeed(ItemStack stack, BlockState blockstate) {
			float speed = super.getDestroySpeed(stack, blockstate);
			return speed > 1 ? Math.max(1, speed * ${data.efficiency / 5}f) : speed;
		}
	<#elseif data.toolType=="MultiTool">
		@Override public boolean isCorrectToolForDrops(ItemStack itemstack, BlockState blockstate) {
			<#if hasProcedure(data.additionalDropCondition)>
				if(!<@procedureCode data.additionalDropCondition, {
					"itemstack": "itemstack",
					"blockstate": "blockstate"
				}, false/>) return false;
			</#if>

			<#if data.blockDropsTier == "WOOD" || data.blockDropsTier == "GOLD">
			return !blockstate.is(BlockTags.NEEDS_STONE_TOOL) && !blockstate.is(BlockTags.NEEDS_IRON_TOOL) && !blockstate.is(BlockTags.NEEDS_DIAMOND_TOOL);
			<#elseif data.blockDropsTier == "STONE">
			return !blockstate.is(BlockTags.NEEDS_IRON_TOOL) && !blockstate.is(BlockTags.NEEDS_DIAMOND_TOOL);
			<#elseif data.blockDropsTier == "IRON">
			return !blockstate.is(BlockTags.NEEDS_DIAMOND_TOOL);
			<#else>
			return blockstate.is(BlockTags.MINEABLE_WITH_AXE) || blockstate.is(BlockTags.MINEABLE_WITH_HOE) || blockstate.is(BlockTags.MINEABLE_WITH_PICKAXE) || blockstate.is(BlockTags.MINEABLE_WITH_SHOVEL);
			</#if>
		}

		@Override public boolean canPerformAction(ItemInstance stack, ItemAbility toolAction) {
			return toolAction == ItemAbilities.SHOVEL_DOUSE || toolAction == ItemAbilities.SWORD_SWEEP || super.canPerformAction(stack, toolAction);
		}

		@Override public float getDestroySpeed(ItemStack itemstack, BlockState blockstate) {
			return ${data.efficiency}f;
		}

		@Override public InteractionResult useOn(UseOnContext context) {
			Registry<BlockTransformer> transformers = context.getLevel().registryAccess().lookupOrThrow(Registries.BLOCK_TRANSFORMER);
			InteractionResult result = InteractionResult.PASS;
			for (ResourceKey<BlockTransformer> transformer : List.of(BlockTransformers.AXE, BlockTransformers.HOE, BlockTransformers.SHOVEL)) {
				result = transformers.getOrThrow(transformer).value().transformBlock(context);
				if (result != InteractionResult.PASS)
					break;
			}
			<#if hasProcedure(data.onRightClickedOnBlock)>
			<@procedureCodeWithOptResult data.onRightClickedOnBlock, "actionresulttype", "InteractionResult.SUCCESS", {
				"world": "context.getLevel()",
				"x": "context.getClickedPos().getX()",
				"y": "context.getClickedPos().getY()",
				"z": "context.getClickedPos().getZ()",
				"blockstate": "context.getLevel().getBlockState(context.getClickedPos())",
				"entity": "context.getPlayer()",
				"direction": "context.getClickedFace()",
				"itemstack": "context.getItemInHand()"
			}/>
			<#else>
			return result;
			</#if>
		}
	</#if>

	<#if data.toolType=="MultiTool">
		<@onBlockDestroyedWith data.onBlockDestroyedWithTool, true/>

		<@onEntityHitWith data.onEntityHitWith, true/>
	<#else>
		<@onBlockDestroyedWith data.onBlockDestroyedWithTool/>

		<@onEntityHitWith data.onEntityHitWith/>
	</#if>

	<@onRightClickedInAir data.onRightClickedInAir/>

	<@commonMethods/>

}
<#elseif data.toolType=="Special">
public class ${name}Item extends Item {

	public ${name}Item(Item.Properties properties) {
		super(properties
			<#if data.usageCount != 0>
			.durability(${data.usageCount})
			<#else>
			.stacksTo(1)
			</#if>
			<#if data.rarity != "COMMON">
			.rarity(Rarity.${data.rarity})
			</#if>
			<#if data.immuneToFire>
			.fireResistant()
			</#if>
			<#if data.repairItems?has_content>
			.repairable(TagKey.create(Registries.ITEM, Identifier.parse("${modid}:${registryname}_repair_items")))
			</#if>
			.attributes(<@itemAttributeModifiers true/>)
			<#if data.enchantability != 0>
			.enchantable(${data.enchantability})
			</#if>
			<#if data.stayInGridWhenCrafting && data.usageCount != 0>
			.setNoCombineRepair()
			</#if>
		);
	}

	@Override public float getDestroySpeed(ItemStack itemstack, BlockState blockstate) {
		return <#if data.blocksAffected?has_content>${containsAnyOfBlocks(data.blocksAffected "blockstate")} ? ${data.efficiency}f : </#if>1;
	}

	<@onBlockDestroyedWith data.onBlockDestroyedWithTool, true/>

	<@onEntityHitWith data.onEntityHitWith, true/>

	<@onRightClickedInAir data.onRightClickedInAir/>

	<@commonMethods/>
}
<#elseif data.toolType=="Fishing rod">
public class ${name}Item extends FishingRodItem {

	public ${name}Item(Item.Properties properties) {
		super(properties
			<#if data.usageCount != 0>
			.durability(${data.usageCount})
			<#else>
			.stacksTo(1)
			</#if>
			<#if data.rarity != "COMMON">
			.rarity(Rarity.${data.rarity})
			</#if>
			<#if data.immuneToFire>
			.fireResistant()
			</#if>
			.repairable(TagKey.create(Registries.ITEM, Identifier.parse("${modid}:${registryname}_repair_items")))
			<#if data.enchantability != 0>
			.enchantable(${data.enchantability})
			</#if>
			<#if data.stayInGridWhenCrafting && data.usageCount != 0>
			.setNoCombineRepair()
			</#if>
			<#if data.attributeModifiers?size gt 0>
			.attributes(<@itemAttributeModifiers/>)
			</#if>
		);
	}

	<@onBlockDestroyedWith data.onBlockDestroyedWithTool/>

	<@onEntityHitWith data.onEntityHitWith/>

	<#if hasProcedure(data.onRightClickedInAir)>
	@Override public InteractionResult use(Level world, Player entity, InteractionHand hand) {
		super.use(world, entity, hand);
		ItemStack itemstack = entity.getItemInHand(hand);
		<@procedureCode data.onRightClickedInAir, {
			"x": "entity.getX()",
			"y": "entity.getY()",
			"z": "entity.getZ()",
			"world": "world",
			"entity": "entity",
			"itemstack": "itemstack"
		}/>

		return InteractionResult.SUCCESS;
	}
	</#if>

	<@commonMethods/>
}
</#if>
</@javacompress>

<#function modifiesDefaultComponents toolType>
	<#return data.usageCount == 0 && (toolType == "Pickaxe" || toolType == "Axe" || toolType == "Sword" || toolType == "Spade" || toolType == "Hoe" || toolType == "MultiTool")>
</#function>

<#macro itemAttributeModifiers includeMeleeAttributes=false>
	ItemAttributeModifiers.builder()
	<#if includeMeleeAttributes>
	.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, ${data.damageVsEntity - 1}, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
	.add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, ${data.attackSpeed - 4}, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
	</#if>
	<#list data.attributeModifiers as modifier>
	.add(${modifier.attribute}, new AttributeModifier(
			Identifier.fromNamespaceAndPath(${JavaModName}.MODID, "${registryname}_${modifier?index}"),
			${modifier.amount}, AttributeModifier.Operation.${modifier.operation}),
			<#if modifier.equipmentSlot.getUnmappedValue() == "default">EquipmentSlotGroup.MAINHAND<#else>${modifier.equipmentSlot}</#if>)
	</#list>
	.build()
</#macro>

<#macro commonMethods>
	<#if data.stayInGridWhenCrafting>
		<#if data.damageOnCrafting && data.usageCount != 0>
			@Override public ItemStackTemplate getCraftingRemainder(ItemInstance itemInstance) {
				ItemStack retval = new ItemStack(this);
				retval.setDamageValue(itemInstance.getOrDefault(DataComponents.DAMAGE, 0) + 1);
				if(retval.getDamageValue() >= retval.getMaxDamage()) {
					return null;
				}
				return ItemStackTemplate.fromNonEmptyStack(retval);
			}
		<#else>
			@Override public ItemStackTemplate getCraftingRemainder(ItemInstance itemInstance) {
				return new ItemStackTemplate(this);
			}
		</#if>
	</#if>

	<@addSpecialInformation data.specialInformation, "item." + modid + "." + registryname/>

	<#-- MultiTool defines its own useOn that applies block transformers before running the procedure -->
	<#if data.toolType != "MultiTool">
	<@onItemUsedOnBlock data.onRightClickedOnBlock/>
	</#if>

	<@onCrafted data.onCrafted/>

	<@onEntitySwing data.onEntitySwing/>

	<@onItemTick data.onItemInUseTick, data.onItemInInventoryTick/>

	<@onDroppedByPlayer data.onDroppedByPlayer/>

	<@onItemEntityDestroyed data.onItemEntityDestroyed/>

	<@hasGlow data.glowCondition/>

</#macro>
<#-- @formatter:on -->