package com.brewbound.alchemy;

import com.brewbound.BrewboundMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

public final class BrewboundEnchantmentKeys {
	public static final ResourceKey<Enchantment> POTENCY_SURGE = key("potency_surge");
	public static final ResourceKey<Enchantment> CHRONOS = key("chronos");
	public static final ResourceKey<Enchantment> QUICK_SIP = key("quick_sip");
	public static final ResourceKey<Enchantment> SELECTIVE_SPLASH = key("selective_splash");

	private BrewboundEnchantmentKeys() {
	}

	private static ResourceKey<Enchantment> key(String name) {
		return ResourceKey.create(Registries.ENCHANTMENT, BrewboundMod.id(name));
	}
}
