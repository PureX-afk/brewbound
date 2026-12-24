package com.brewbound.alchemy;

import com.brewbound.config.BrewboundConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Resolves potion effects after applying Brewbound potion enchantments and safety caps.
 */
public final class PotionEffectResolver {
	/**
	 * Vanilla effects whose amplifier has no gameplay scaling (pure binary buffs).
	 */
	private static final Set<String> NON_SCALABLE_IDS = Set.of(
			"minecraft:fire_resistance",
			"minecraft:night_vision",
			"minecraft:water_breathing",
			"minecraft:invisibility",
			"minecraft:slow_falling"
	);

	private PotionEffectResolver() {
	}

	public static int getEnchantmentLevel(ItemStack stack, ResourceKey<Enchantment> key) {
		ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
		for (Holder<Enchantment> holder : enchantments.keySet()) {
			if (holder.is(key)) {
				return enchantments.getLevel(holder);
			}
		}
		return 0;
	}

	public static boolean isScalable(Holder<MobEffect> effect) {
		return effect.unwrapKey().map(k -> !NON_SCALABLE_IDS.contains(k.identifier().toString())).orElse(true);
	}

	public static boolean isScalableId(String effectId) {
		return !NON_SCALABLE_IDS.contains(effectId);
	}

	public static boolean hasAnyScalableEffect(ItemStack stack) {
		PotionContents contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
		for (MobEffectInstance inst : contents.getAllEffects()) {
			if (isScalable(inst.getEffect())) {
				return true;
			}
		}
		return false;
	}

	public static boolean hasAnyTimedEffect(ItemStack stack) {
		PotionContents contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
		for (MobEffectInstance inst : contents.getAllEffects()) {
			if (!inst.getEffect().value().isInstantenous() && inst.getDuration() > 0) {
				return true;
			}
		}
		return false;
	}

	public static boolean hasAnyEffects(ItemStack stack) {
		return stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).hasEffects();
	}

	public static boolean isSelectiveSplash(ItemStack stack) {
		return getEnchantmentLevel(stack, BrewboundEnchantmentKeys.SELECTIVE_SPLASH) > 0;
	}

	public static int getDrinkDurationTicks(ItemStack stack, int baseTicks) {
		if (getEnchantmentLevel(stack, BrewboundEnchantmentKeys.QUICK_SIP) > 0) {
			return Math.max(8, baseTicks / 2);
		}
		return baseTicks;
	}

	public static double chronosMultiplier(int chronosLevel) {
		return switch (chronosLevel) {
			case 1 -> 1.35;
			case 2 -> 1.65;
			case 3 -> 2.0;
			default -> chronosLevel > 3 ? 2.0 + 0.35 * (chronosLevel - 3) : 1.0;
		};
	}

	public static List<MobEffectInstance> resolveEffects(ItemStack stack) {
		PotionContents contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
		int potencySurge = getEnchantmentLevel(stack, BrewboundEnchantmentKeys.POTENCY_SURGE);
		int chronosLevel = getEnchantmentLevel(stack, BrewboundEnchantmentKeys.CHRONOS);
		double durationMult = chronosMultiplier(chronosLevel);
		BrewboundConfig cfg = BrewboundConfig.get();

		List<MobEffectInstance> result = new ArrayList<>();
		for (MobEffectInstance inst : contents.getAllEffects()) {
			Holder<MobEffect> effect = inst.getEffect();
			int amp = inst.getAmplifier();
			int dur = inst.getDuration();

			if (potencySurge > 0 && isScalable(effect)) {
				int maxAmp = cfg.allowPotencySurgeOvercap ? 5 : Math.max(0, cfg.maxBrewablePotencyLevel - 1);
				amp = Math.min(maxAmp, amp + potencySurge);
			}
			if (effect.is(MobEffects.RESISTANCE)) {
				amp = Math.min(amp, Math.max(0, cfg.maxResistanceLevel - 1));
			}
			if (!effect.value().isInstantenous() && dur > 0 && durationMult > 1.0) {
				dur = Math.max(1, (int) Math.round(dur * durationMult));
			}

			result.add(new MobEffectInstance(effect, dur, amp, inst.isAmbient(), inst.isVisible(), inst.showIcon()));
		}
		return result;
	}

	public static PotionContents resolveContents(ItemStack stack) {
		PotionContents original = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
		if (!original.hasEffects()) {
			return original;
		}
		return new PotionContents(
				java.util.Optional.empty(),
				original.customColor().or(() -> java.util.Optional.of(original.getColor())),
				resolveEffects(stack),
				original.customName()
		);
	}
}
