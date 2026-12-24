package com.brewbound.registry;

import com.brewbound.BrewboundMod;
import com.brewbound.item.PouchTier;
import com.brewbound.item.PotionPouchItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public final class ModItems {
	public static final ResourceKey<Item> ALCHEMY_TABLE_KEY = key("alchemy_table");
	public static final ResourceKey<Item> LEATHER_POUCH_KEY = key("leather_potion_pouch");
	public static final ResourceKey<Item> REINFORCED_POUCH_KEY = key("reinforced_potion_pouch");
	public static final ResourceKey<Item> NETHERITE_POUCH_KEY = key("netherite_potion_pouch");

	public static final Item ALCHEMY_TABLE = register(
			ALCHEMY_TABLE_KEY,
			new BlockItem(ModBlocks.ALCHEMY_TABLE, new Item.Properties().setId(ALCHEMY_TABLE_KEY).useBlockDescriptionPrefix())
	);

	public static final Item LEATHER_POTION_POUCH = register(
			LEATHER_POUCH_KEY,
			new PotionPouchItem(PouchTier.LEATHER, new Item.Properties().setId(LEATHER_POUCH_KEY).stacksTo(1))
	);

	public static final Item REINFORCED_POTION_POUCH = register(
			REINFORCED_POUCH_KEY,
			new PotionPouchItem(PouchTier.REINFORCED, new Item.Properties().setId(REINFORCED_POUCH_KEY).stacksTo(1))
	);

	public static final Item NETHERITE_POTION_POUCH = register(
			NETHERITE_POUCH_KEY,
			new PotionPouchItem(PouchTier.NETHERITE, new Item.Properties().setId(NETHERITE_POUCH_KEY).stacksTo(1).fireResistant())
	);

	private ModItems() {
	}

	private static ResourceKey<Item> key(String name) {
		return ResourceKey.create(Registries.ITEM, BrewboundMod.id(name));
	}

	private static <T extends Item> T register(ResourceKey<Item> key, T item) {
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	public static void init() {
		// Triggers static registration.
	}
}
