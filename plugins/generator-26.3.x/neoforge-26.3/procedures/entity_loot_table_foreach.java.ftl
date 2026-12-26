<#include "mcelements.ftl">
<#-- @formatter:off -->
if (${input$entity} instanceof LivingEntity _entLootTbl && _entLootTbl.level().getServer() != null) {
	DamageSource _dsLootTbl = _entLootTbl.getLastDamageSource();
	if (_dsLootTbl == null) _dsLootTbl = _entLootTbl.damageSources().generic();
	for (ItemStack itemstackiterator : _entLootTbl.level().getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ${toIdentifier(input$location)}))
			.getRandomItems(new LootParams((ServerLevel) _entLootTbl.level(), ContextMap.builder()
					.set(LootContextParams.THIS_ENTITY, _entLootTbl)
					.set(LootContextParams.LAST_DAMAGE_PLAYER, _entLootTbl.getLastHurtByMob() instanceof Player _player ?  _player : null)
					.set(LootContextParams.DAMAGE_SOURCE, _dsLootTbl)
					.set(LootContextParams.ATTACKING_ENTITY, _dsLootTbl.getEntity())
					.set(LootContextParams.DIRECT_ATTACKING_ENTITY, _dsLootTbl.getDirectEntity())
					.set(LootContextParams.ORIGIN, _entLootTbl.position())
					.set(LootContextParams.BLOCK_STATE, _entLootTbl.level().getBlockState(_entLootTbl.blockPosition()))
					.set(LootContextParams.BLOCK_ENTITY, _entLootTbl.level().getBlockEntity(_entLootTbl.blockPosition()))
					.set(LootContextParams.TOOL, _entLootTbl instanceof Player _player ? _player.getInventory().getSelectedItem() : _entLootTbl.getUseItem())
					.set(LootContextParams.EXPLOSION_RADIUS, 0f)
					.build(), Map.of(), _entLootTbl instanceof Player _player ? _player.getLuck() : 0))) {
		${statement$foreach}
	}
}
<#-- @formatter:on -->