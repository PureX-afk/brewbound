package com.brewbound.alchemy;

import com.brewbound.component.BrewMetadata;
import com.brewbound.config.BrewboundConfig;
import com.brewbound.registry.ModDataComponents;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Runtime Brewing Stand upgrade handler for Potency II-V, Duration I-III,
 * and Splash/Lingering conversion of combined/upgraded potions.
 */
public final class BrewingUpgradeEngine {
	private BrewingUpgradeEngine() {
	}

	public static boolean isCustomIngredient(ItemStack ingredient) {
		if (ingredient.isEmpty()) {
			return false;
		}
		if (ingredient.is(Items.GLOWSTONE) || ingredient.is(Items.ECHO_SHARD) || ingredient.is(Items.NETHER_STAR)
				|| ingredient.is(Items.REDSTONE_BLOCK) || ingredient.is(Items.AMETHYST_CLUSTER)
				|| ingredient.is(Items.GLOWSTONE_DUST) || ingredient.is(Items.REDSTONE)
				|| ingredient.is(Items.GUNPOWDER) || ingredient.is(Items.DRAGON_BREATH)) {
			return true;
		}
		return false;
	}

	public static boolean isPotionContainer(ItemStack stack) {
		return !stack.isEmpty() && (stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION));
	}

	private static String itemId(ItemStack stack) {
		return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
	}

	private static String effectId(Holder<MobEffect> effect) {
		return effect.unwrapKey().map(k -> k.identifier().toString()).orElse("unknown");
	}

	public static BrewMetadata inferMetadata(ItemStack potion) {
		BrewMetadata explicit = potion.get(ModDataComponents.BREW_META);
		if (explicit != null) {
			return explicit;
		}
		PotionContents contents = potion.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
		Optional<Holder<Potion>> holderOpt = contents.potion();
		if (holderOpt.isPresent()) {
			String key = holderOpt.get().unwrapKey().map(k -> k.identifier().getPath()).orElse("");
			if (key.startsWith("strong_")) {
				return new BrewMetadata(2, 0, Optional.empty(), false);
			}
			if (key.startsWith("long_")) {
				return new BrewMetadata(1, 1, Optional.empty(), false);
			}
		}
		return BrewMetadata.DEFAULT;
	}

	public static boolean hasCustomMix(ItemStack potion, ItemStack ingredient) {
		if (!isPotionContainer(potion) || ingredient.isEmpty()) {
			return false;
		}
		// Form conversion for custom/upgraded potions (vanilla handles plain potion holders).
		if (isCustomOrUpgraded(potion)) {
			if (ingredient.is(Items.GUNPOWDER) && potion.is(Items.POTION)) {
				return true;
			}
			if (ingredient.is(Items.DRAGON_BREATH) && potion.is(Items.SPLASH_POTION)) {
				return true;
			}
		}

		PotionContents contents = potion.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
		if (!contents.hasEffects()) {
			return false;
		}

		BrewMetadata meta = inferMetadata(potion);
		String catId = itemId(ingredient);
		BrewboundConfig cfg = BrewboundConfig.get();

		// Vanilla handles plain tier 1 -> 2 Glowstone Dust & 0 -> 1 Redstone Dust,
		// so only intercept those for custom/combined potions.
		if ((ingredient.is(Items.GLOWSTONE_DUST) || ingredient.is(Items.REDSTONE)) && !isCustomOrUpgraded(potion)) {
			return false;
		}

		BrewingUpgradeMath.UpgradeKind kind = BrewingUpgradeMath.classifyIngredient(catId);
		if (kind == BrewingUpgradeMath.UpgradeKind.POTENCY) {
			return BrewingUpgradeMath.canUpgradePotency(
					meta.potencyTier(),
					meta.durationTier(),
					catId,
					PotionEffectResolver.hasAnyScalableEffect(potion),
					cfg.maxBrewablePotencyLevel
			);
		}
		if (kind == BrewingUpgradeMath.UpgradeKind.DURATION) {
			return BrewingUpgradeMath.canUpgradeDuration(
					meta.potencyTier(),
					meta.durationTier(),
					catId,
					PotionEffectResolver.hasAnyTimedEffect(potion)
			);
		}
		return false;
	}

	private static boolean isCustomOrUpgraded(ItemStack potion) {
		BrewMetadata explicit = potion.get(ModDataComponents.BREW_META);
		if (explicit != null && (explicit.combined() || explicit.curatedId().isPresent() || explicit.potencyTier() > 2 || explicit.durationTier() > 1)) {
			return true;
		}
		PotionContents contents = potion.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
		return contents.potion().isEmpty() && !contents.customEffects().isEmpty();
	}

	public static ItemStack applyCustomMix(ItemStack ingredient, ItemStack potion) {
		if (!hasCustomMix(potion, ingredient)) {
			return ItemStack.EMPTY;
		}

		// Handle Splash / Lingering conversion while preserving all components.
		if (ingredient.is(Items.GUNPOWDER) && potion.is(Items.POTION)) {
			return convertForm(potion, Items.SPLASH_POTION);
		}
		if (ingredient.is(Items.DRAGON_BREATH) && potion.is(Items.SPLASH_POTION)) {
			return convertForm(potion, Items.LINGERING_POTION);
		}

		PotionContents contents = potion.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
		BrewMetadata meta = inferMetadata(potion);
		BrewboundConfig cfg = BrewboundConfig.get();
		String catId = itemId(ingredient);
		BrewingUpgradeMath.UpgradeKind kind = BrewingUpgradeMath.classifyIngredient(catId);
		int targetTier = BrewingUpgradeMath.targetTierForCatalyst(catId);

		List<MobEffectInstance> newEffects = new ArrayList<>();
		for (MobEffectInstance inst : contents.getAllEffects()) {
			String effId = effectId(inst.getEffect());
			boolean instant = inst.getEffect().value().isInstantenous();
			int amp = inst.getAmplifier();
			int dur = inst.getDuration();

			if (kind == BrewingUpgradeMath.UpgradeKind.POTENCY) {
				amp = BrewingUpgradeMath.scaleAmplifier(effId, amp, cfg.maxResistanceLevel);
				dur = BrewingUpgradeMath.durationAfterPotencyStep(dur, instant);
			} else if (kind == BrewingUpgradeMath.UpgradeKind.DURATION) {
				dur = BrewingUpgradeMath.durationAfterDurationStep(dur, meta.durationTier(), targetTier, instant, cfg.durationMultiplierLong2, cfg.durationMultiplierLong3);
			}
			newEffects.add(new MobEffectInstance(inst.getEffect(), dur, amp, inst.isAmbient(), inst.isVisible(), inst.showIcon()));
		}

		int color = contents.customColor().orElseGet(contents::getColor);
		BrewMetadata newMeta = kind == BrewingUpgradeMath.UpgradeKind.POTENCY
				? meta.withPotencyTier(targetTier)
				: meta.withDurationTier(targetTier);

		ItemStack result = new ItemStack(potion.getItem());
		result.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.of(color), newEffects, contents.customName()));
		result.set(ModDataComponents.BREW_META, newMeta);

		// Preserve player custom name; otherwise carry/compute upright ITEM_NAME.
		Component customName = potion.get(DataComponents.CUSTOM_NAME);
		Component itemName = potion.get(DataComponents.ITEM_NAME);
		if (customName != null) {
			result.set(DataComponents.CUSTOM_NAME, customName.copy());
		} else if (itemName != null) {
			result.set(DataComponents.ITEM_NAME, itemName.copy());
		} else {
			result.set(DataComponents.ITEM_NAME, buildCleanUpgradedName(potion, contents));
		}
		ItemEnchantments ench = potion.get(DataComponents.ENCHANTMENTS);
		if (ench != null && !ench.isEmpty()) {
			result.set(DataComponents.ENCHANTMENTS, ench);
		}
		return result;
	}

	private static Component buildCleanUpgradedName(ItemStack stack, PotionContents contents) {
		if (stack.is(Items.SPLASH_POTION)) {
			return contents.getName("item.minecraft.splash_potion.effect.");
		}
		if (stack.is(Items.LINGERING_POTION)) {
			return contents.getName("item.minecraft.lingering_potion.effect.");
		}
		return contents.getName("item.minecraft.potion.effect.");
	}

	private static ItemStack convertForm(ItemStack source, Item targetItem) {
		ItemStack result = new ItemStack(targetItem);
		PotionContents contents = source.get(DataComponents.POTION_CONTENTS);
		if (contents != null) {
			result.set(DataComponents.POTION_CONTENTS, contents);
		}
		BrewMetadata meta = source.get(ModDataComponents.BREW_META);
		if (meta != null) {
			result.set(ModDataComponents.BREW_META, meta);
		}
		ItemEnchantments ench = source.get(DataComponents.ENCHANTMENTS);
		if (ench != null && !ench.isEmpty()) {
			result.set(DataComponents.ENCHANTMENTS, ench);
		}
		Component customName = source.get(DataComponents.CUSTOM_NAME);
		Component itemName = source.get(DataComponents.ITEM_NAME);
		if (customName != null) {
			result.set(DataComponents.CUSTOM_NAME, customName.copy());
		}
		// Update Splash/Lingering prefix cleanly for curated/mixed brews.
		if (meta != null && meta.curatedId().isPresent()) {
			String key = "brewbound.brew." + meta.curatedId().get();
			result.set(DataComponents.ITEM_NAME, formatBrewName(targetItem, Component.translatable(key)));
		} else if (meta != null && meta.combined()) {
			result.set(DataComponents.ITEM_NAME, formatBrewName(targetItem, Component.translatable("brewbound.brew.mixed_potion")));
		} else if (itemName != null) {
			result.set(DataComponents.ITEM_NAME, itemName.copy());
		}
		return result;
	}

	public static Component formatBrewName(Item form, Component baseName) {
		if (form == Items.SPLASH_POTION) {
			return Component.translatable("brewbound.prefix.splash", baseName);
		}
		if (form == Items.LINGERING_POTION) {
			return Component.translatable("brewbound.prefix.lingering", baseName);
		}
		return baseName;
	}

	/**
	 * Stamps BrewMetadata onto vanilla Glowstone Dust / Redstone Dust brewing results
	 * so subsequent upgrades to Glowstone Block (III) / Redstone Block (Long II) work seamlessly.
	 */
	public static void stampVanillaMetadata(ItemStack ingredient, ItemStack result) {
		if (result.isEmpty() || !isPotionContainer(result) || result.has(ModDataComponents.BREW_META)) {
			return;
		}
		if (ingredient.is(Items.GLOWSTONE_DUST)) {
			result.set(ModDataComponents.BREW_META, new BrewMetadata(2, 0, Optional.empty(), false));
		} else if (ingredient.is(Items.REDSTONE)) {
			result.set(ModDataComponents.BREW_META, new BrewMetadata(1, 1, Optional.empty(), false));
		}
	}
}
