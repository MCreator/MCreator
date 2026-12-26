private static boolean hasEntityRecipe(Entity entity, ResourceLocation recipe) {
	if (entity instanceof ServerPlayer player)
		return player.getRecipeBook().contains(recipe);
	else if (entity.level().isClientSide() && entity instanceof LocalPlayer player)
		return player.getRecipeBook().contains(recipe);
	return false;
}