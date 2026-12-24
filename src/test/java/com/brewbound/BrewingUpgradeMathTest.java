package com.brewbound;

import com.brewbound.alchemy.BrewingUpgradeMath;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BrewingUpgradeMathTest {
	@Test
	void potencyLadderAdvancesStepByStep() {
		assertTrue(BrewingUpgradeMath.canUpgradePotency(1, 0, "minecraft:glowstone_dust", true, 5));
		assertTrue(BrewingUpgradeMath.canUpgradePotency(2, 0, "minecraft:glowstone", true, 5));
		assertTrue(BrewingUpgradeMath.canUpgradePotency(3, 0, "minecraft:echo_shard", true, 5));
		assertTrue(BrewingUpgradeMath.canUpgradePotency(4, 0, "minecraft:nether_star", true, 5));
		// Cannot skip tiers or exceed V
		assertFalse(BrewingUpgradeMath.canUpgradePotency(1, 0, "minecraft:nether_star", true, 5));
		assertFalse(BrewingUpgradeMath.canUpgradePotency(5, 0, "minecraft:nether_star", true, 5));
	}

	@Test
	void durationLadderAdvancesAndIsMutuallyExclusiveWithPotency() {
		assertTrue(BrewingUpgradeMath.canUpgradeDuration(1, 0, "minecraft:redstone", true));
		assertTrue(BrewingUpgradeMath.canUpgradeDuration(1, 1, "minecraft:redstone_block", true));
		assertTrue(BrewingUpgradeMath.canUpgradeDuration(1, 2, "minecraft:amethyst_cluster", true));
		assertFalse(BrewingUpgradeMath.canUpgradeDuration(1, 3, "minecraft:amethyst_cluster", true));
		// Mutual exclusivity
		assertFalse(BrewingUpgradeMath.canUpgradeDuration(2, 0, "minecraft:redstone_block", true));
		assertFalse(BrewingUpgradeMath.canUpgradePotency(1, 1, "minecraft:glowstone_dust", true, 5));
	}

	@Test
	void nonScalableAndInstantRules() {
		assertFalse(BrewingUpgradeMath.isScalable("minecraft:fire_resistance"));
		assertFalse(BrewingUpgradeMath.isScalable("minecraft:night_vision"));
		assertTrue(BrewingUpgradeMath.isScalable("minecraft:strength"));
		assertFalse(BrewingUpgradeMath.canUpgradePotency(2, 0, "minecraft:glowstone", false, 5));
		assertFalse(BrewingUpgradeMath.canUpgradeDuration(1, 0, "minecraft:redstone", false));
	}

	@Test
	void resistanceIsCappedAtFour() {
		assertEquals(1, BrewingUpgradeMath.scaleAmplifier("minecraft:resistance", 0, 4));
		assertEquals(2, BrewingUpgradeMath.scaleAmplifier("minecraft:resistance", 1, 4));
		assertEquals(3, BrewingUpgradeMath.scaleAmplifier("minecraft:resistance", 2, 4));
		assertEquals(3, BrewingUpgradeMath.scaleAmplifier("minecraft:resistance", 3, 4));
		assertEquals(4, BrewingUpgradeMath.scaleAmplifier("minecraft:strength", 3, 4));
	}

	@Test
	void durationScalingMatchesExpectedRanges() {
		int long2 = BrewingUpgradeMath.durationAfterDurationStep(9600, 1, 2, false, 4.5, 7.0);
		int long3 = BrewingUpgradeMath.durationAfterDurationStep(long2, 2, 3, false, 4.5, 7.0);
		assertTrue(long2 > 15000 && long2 < 17000, "Expected ~4.5x base (16200), got " + long2);
		assertTrue(long3 > 24000 && long3 < 26000, "Expected ~7.0x base (25200), got " + long3);
		assertEquals(BrewingUpgradeMath.MIN_UPGRADED_DURATION_TICKS, BrewingUpgradeMath.durationAfterPotencyStep(400, false));
	}
}
