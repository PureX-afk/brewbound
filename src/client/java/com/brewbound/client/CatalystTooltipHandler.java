package com.brewbound.client;

import com.brewbound.alchemy.BrewboundEnchantmentKeys;
import com.brewbound.alchemy.BrewingUpgradeEngine;
import com.brewbound.alchemy.PotionEffectResolver;
import com.brewbound.component.BrewMetadata;
import com.brewbound.registry.ModDataComponents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Map;

public final class CatalystTooltipHandler {
	private static final Map<String, String> CATALYST_KEYS = Map.ofEntries(
			Map.entry("minecraft:glowstone_dust", "tooltip.brewbound.catalyst.glowstone_dust"),
			Map.entry("minecraft:glowstone", "tooltip.brewbound.catalyst.glowstone"),
			Map.entry("minecraft:echo_shard", "tooltip.brewbound.catalyst.echo_shard"),
			Map.entry("minecraft:nether_star", "tooltip.brewbound.catalyst.nether_star"),
			Map.entry("minecraft:redstone", "tooltip.brewbound.catalyst.redstone"),
			Map.entry("minecraft:redstone_block", "tooltip.brewbound.catalyst.redstone_block"),
			Map.entry("minecraft:amethyst_cluster", "tooltip.brewbound.catalyst.amethyst_cluster"),
			Map.entry("minecraft:amethyst_shard", "tooltip.brewbound.catalyst.amethyst_shard"),
			Map.entry("minecraft:ghast_tear", "tooltip.brewbound.catalyst.ghast_tear"),
			Map.entry("minecraft:dragon_breath", "tooltip.brewbound.catalyst.dragon_breath"),
			Map.entry("minecraft:blaze_rod", "tooltip.brewbound.catalyst.blaze_rod"),
			Map.entry("minecraft:golden_apple", "tooltip.brewbound.catalyst.golden_apple"),
			Map.entry("minecraft:phantom_membrane", "tooltip.brewbound.catalyst.phantom_membrane"),
			Map.entry("minecraft:prismarine_crystals", "tooltip.brewbound.catalyst.prismarine_crystals"),
			Map.entry("minecraft:packed_ice", "tooltip.brewbound.catalyst.packed_ice"),
			Map.entry("minecraft:obsidian", "tooltip.brewbound.catalyst.obsidian"),
			Map.entry("minecraft:golden_carrot", "tooltip.brewbound.catalyst.golden_carrot"),
			Map.entry("minecraft:magma_cream", "tooltip.brewbound.catalyst.magma_cream")
	);

	private CatalystTooltipHandler() {
	}

	public static void init() {
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
			String itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
			String hintKey = CATALYST_KEYS.get(itemId);
			if (hintKey != null) {
				Minecraft mc = Minecraft.getInstance();
				if (mc != null && mc.hasShiftDown()) {
					lines.add(Component.translatable(hintKey).withStyle(ChatFormatting.GOLD));
				} else {
					lines.add(Component.translatable("tooltip.brewbound.shift_hint").withStyle(ChatFormatting.DARK_GRAY));
				}
			}

			if (BrewingUpgradeEngine.isPotionContainer(stack)) {
				appendPotionMetaTooltips(stack, lines);
			}
		});
	}

	private static void appendPotionMetaTooltips(ItemStack stack, List<Component> lines) {
		BrewMetadata meta = stack.get(ModDataComponents.BREW_META);
		if (meta != null) {
			if (meta.potencyTier() > 1) {
				lines.add(Component.translatable("tooltip.brewbound.tier.potency", roman(meta.potencyTier())).withStyle(ChatFormatting.GOLD));
			}
			if (meta.durationTier() > 0) {
				lines.add(Component.translatable("tooltip.brewbound.tier.duration", roman(meta.durationTier())).withStyle(ChatFormatting.AQUA));
			}
		}

		if (PotionEffectResolver.getEnchantmentLevel(stack, BrewboundEnchantmentKeys.POTENCY_SURGE) > 0) {
			lines.add(Component.translatable("tooltip.brewbound.perk.potency_surge").withStyle(ChatFormatting.LIGHT_PURPLE));
		}
		int chronos = PotionEffectResolver.getEnchantmentLevel(stack, BrewboundEnchantmentKeys.CHRONOS);
		if (chronos > 0) {
			int pct = (int) Math.round((PotionEffectResolver.chronosMultiplier(chronos) - 1.0) * 100.0);
			lines.add(Component.translatable("tooltip.brewbound.perk.chronos", pct).withStyle(ChatFormatting.LIGHT_PURPLE));
		}
		if (PotionEffectResolver.getEnchantmentLevel(stack, BrewboundEnchantmentKeys.QUICK_SIP) > 0) {
			lines.add(Component.translatable("tooltip.brewbound.perk.quick_sip").withStyle(ChatFormatting.LIGHT_PURPLE));
		}
		if (PotionEffectResolver.getEnchantmentLevel(stack, BrewboundEnchantmentKeys.SELECTIVE_SPLASH) > 0) {
			lines.add(Component.translatable("tooltip.brewbound.perk.selective_splash").withStyle(ChatFormatting.LIGHT_PURPLE));
		}
	}

	private static String roman(int n) {
		return switch (n) {
			case 1 -> "I";
			case 2 -> "II";
			case 3 -> "III";
			case 4 -> "IV";
			case 5 -> "V";
			case 6 -> "VI";
			default -> String.valueOf(n);
		};
	}
}
