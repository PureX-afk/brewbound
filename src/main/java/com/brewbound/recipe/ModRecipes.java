package com.brewbound.recipe;

import com.brewbound.BrewboundMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public final class ModRecipes {
	public static final RecipeType<AlchemyComboRecipe> ALCHEMY_MIXING_TYPE = Registry.register(
			BuiltInRegistries.RECIPE_TYPE,
			BrewboundMod.id("alchemy_mixing"),
			new RecipeType<>() {
				@Override
				public String toString() {
					return BrewboundMod.MOD_ID + ":alchemy_mixing";
				}
			}
	);

	public static final RecipeSerializer<AlchemyComboRecipe> ALCHEMY_MIXING_SERIALIZER = Registry.register(
			BuiltInRegistries.RECIPE_SERIALIZER,
			BrewboundMod.id("alchemy_mixing"),
			AlchemyComboRecipe.SERIALIZER
	);

	public static final RecipeSerializer<PouchUpgradeRecipe> POUCH_UPGRADE_SERIALIZER = Registry.register(
			BuiltInRegistries.RECIPE_SERIALIZER,
			BrewboundMod.id("pouch_upgrade"),
			PouchUpgradeRecipe.SERIALIZER
	);

	public static final RecipeBookCategory ALCHEMY_BOOK_CATEGORY = Registry.register(
			BuiltInRegistries.RECIPE_BOOK_CATEGORY,
			BrewboundMod.id("alchemy"),
			new RecipeBookCategory()
	);

	private ModRecipes() {
	}

	public static void init() {
		// Triggers static registration.
	}
}
