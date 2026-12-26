<#include "mcelements.ftl">
<#-- @formatter:off -->
if (!world.isClientSide() && world.getServer() != null) {
	BlockPos _bpLootTblWorld = ${toBlockPos(input$x, input$y, input$z)};
	for (ItemStack itemstackiterator : world.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ${toIdentifier(input$location)}))
			.getRandomItems(new LootParams((ServerLevel) world, ContextMap.builder()
					.set(LootContextParams.ORIGIN, Vec3.atCenterOf(_bpLootTblWorld))
					.set(LootContextParams.BLOCK_STATE, world.getBlockState(_bpLootTblWorld))
					.set(LootContextParams.BLOCK_ENTITY, world.getBlockEntity(_bpLootTblWorld))
					.build(), Map.of(), 0))) {
		${statement$foreach}
	}
}
<#-- @formatter:on -->