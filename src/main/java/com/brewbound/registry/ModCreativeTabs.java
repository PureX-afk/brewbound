package com.brewbound.registry;

import com.brewbound.BrewboundMod;
import com.brewbound.alchemy.CuratedBrewCatalog;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ModCreativeTabs {
	public static final CreativeModeTab BREWBOUND_TAB = Registry.register(
			BuiltInRegistries.CREATIVE_MODE_TAB,
			BrewboundMod.id("brewbound"),
			FabricCreativeModeTab.builder()
					.title(Component.translatable("itemGroup.brewbound"))
					.icon(() -> new ItemStack(ModItems.REINFORCED_POTION_POUCH))
					.displayItems((params, output) -> {
						output.accept(ModItems.ALCHEMY_TABLE);
						output.accept(ModItems.LEATHER_POTION_POUCH);
						output.accept(ModItems.REINFORCED_POTION_POUCH);
						output.accept(ModItems.NETHERITE_POTION_POUCH);
						for (CuratedBrewCatalog.CuratedBrewDef def : CuratedBrewCatalog.all()) {
							output.accept(def.createStack(Items.POTION));
							output.accept(def.createStack(Items.SPLASH_POTION));
						}
					})
					.build()
	);

	private ModCreativeTabs() {
	}

	public static void init() {
		// Triggers static registration.
	}
}
