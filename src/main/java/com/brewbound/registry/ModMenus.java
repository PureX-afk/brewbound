package com.brewbound.registry;

import com.brewbound.BrewboundMod;
import com.brewbound.menu.AlchemyTableMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
	public static final MenuType<AlchemyTableMenu> ALCHEMY_TABLE = Registry.register(
			BuiltInRegistries.MENU,
			BrewboundMod.id("alchemy_table"),
			new MenuType<>(AlchemyTableMenu::new, FeatureFlags.VANILLA_SET)
	);

	private ModMenus() {
	}

	public static void init() {
		// Triggers static registration.
	}
}
