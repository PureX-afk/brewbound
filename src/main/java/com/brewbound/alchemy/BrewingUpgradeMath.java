package com.brewbound.alchemy;

import java.util.Set;

/**
 * Pure brewing upgrade ladder logic (Potency II-V, Duration I-III, mutual exclusivity, caps)
 * shared by runtime Brewing Stand logic and JUnit tests.
 */
public final class BrewingUpgradeMath {
	public static final int MIN_UPGRADED_DURATION_TICKS = 400; // 20s floor

	private static final Set<String> NON_SCALABLE_IDS = Set.of(
			"minecraft:fire_resistance",
			"minecraft:night_vision",
			"minecraft:water_breathing",
			"minecraft:invisibility",
			"minecraft:slow_falling"
	);

	private BrewingUpgradeMath() {
	}

	public enum UpgradeKind {
		NONE,
		POTENCY,
		DURATION
	}

	public static boolean isScalable(String effectId) {
		return !NON_SCALABLE_IDS.contains(effectId);
	}

	public static UpgradeKind classifyIngredient(String itemId) {
		return switch (itemId) {
			case "minecraft:glowstone_dust", "minecraft:glowstone", "minecraft:echo_shard", "minecraft:nether_star" -> UpgradeKind.POTENCY;
			case "minecraft:redstone", "minecraft:redstone_block", "minecraft:amethyst_cluster" -> UpgradeKind.DURATION;
			default -> UpgradeKind.NONE;
		};
	}

	public static int targetTierForCatalyst(String itemId) {
		return switch (itemId) {
			case "minecraft:glowstone_dust" -> 2;
			case "minecraft:glowstone" -> 3;
			case "minecraft:echo_shard" -> 4;
			case "minecraft:nether_star" -> 5;
			case "minecraft:redstone" -> 1;
			case "minecraft:redstone_block" -> 2;
			case "minecraft:amethyst_cluster" -> 3;
			default -> 0;
		};
	}

	public static boolean canUpgradePotency(int currentPotencyTier, int currentDurationTier, String catalystItemId, boolean hasScalableEffect, int maxBrewablePotency) {
		if (!hasScalableEffect || currentDurationTier > 0) {
			return false;
		}
		int target = targetTierForCatalyst(catalystItemId);
		if (target < 2 || target > maxBrewablePotency) {
			return false;
		}
		return currentPotencyTier == target - 1;
	}

	public static boolean canUpgradeDuration(int currentPotencyTier, int currentDurationTier, String catalystItemId, boolean hasTimedEffect) {
		if (!hasTimedEffect || currentPotencyTier > 1) {
			return false;
		}
		int target = targetTierForCatalyst(catalystItemId);
		if (target < 1 || target > 3) {
			return false;
		}
		return currentDurationTier == target - 1;
	}

	public static int scaleAmplifier(String effectId, int currentAmp, int maxResistanceLevel) {
		if (!isScalable(effectId)) {
			return currentAmp;
		}
		int next = currentAmp + 1;
		if ("minecraft:resistance".equals(effectId)) {
			return Math.min(next, Math.max(0, maxResistanceLevel - 1));
		}
		return next;
	}

	public static int durationAfterPotencyStep(int currentDuration, boolean isInstant) {
		if (isInstant || currentDuration <= 0) {
			return currentDuration;
		}
		// Gentle vanilla-inspired trade-off with a 20s minimum floor.
		return Math.max(MIN_UPGRADED_DURATION_TICKS, (int) Math.round(currentDuration * 0.75));
	}

	public static int durationAfterDurationStep(int currentDuration, int currentDurationTier, int targetDurationTier, boolean isInstant, double long2Mult, double long3Mult) {
		if (isInstant || currentDuration <= 0) {
			return currentDuration;
		}
		// Infer approximate base duration assuming Long I is ~2.667x base (e.g. 3:00 -> 8:00).
		double currentFactor = switch (currentDurationTier) {
			case 0 -> 1.0;
			case 1 -> 8.0 / 3.0;
			case 2 -> long2Mult;
			default -> long3Mult;
		};
		double targetFactor = switch (targetDurationTier) {
			case 1 -> 8.0 / 3.0;
			case 2 -> long2Mult;
			case 3 -> long3Mult;
			default -> currentFactor;
		};
		return Math.max(currentDuration + 20, (int) Math.round(currentDuration * (targetFactor / currentFactor)));
	}
}
