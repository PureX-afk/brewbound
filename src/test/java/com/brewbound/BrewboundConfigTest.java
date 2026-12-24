package com.brewbound;

import com.brewbound.config.BrewboundConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class BrewboundConfigTest {
	@Test
	void defaultsMatchSpec() {
		BrewboundConfig cfg = new BrewboundConfig();
		assertEquals(16, cfg.potionMaxStackSize);
		assertEquals(15, cfg.splashThrowCooldownTicks);
		assertTrue(cfg.pouchReturnEmptyBottle);
		assertEquals(32, cfg.pouchCapacityLeather);
		assertEquals(64, cfg.pouchCapacityReinforced);
		assertEquals(128, cfg.pouchCapacityNetherite);
		assertEquals(3, cfg.freeformMaxEffects);
		assertEquals(3, cfg.freeformTwoEffectXpLevels);
		assertEquals(7, cfg.freeformThreeEffectXpLevels);
		assertEquals(5, cfg.maxBrewablePotencyLevel);
		assertTrue(cfg.allowPotencySurgeOvercap);
		assertEquals(4, cfg.maxResistanceLevel);
		assertTrue(cfg.taperHighInstantPotions);
		assertFalse(cfg.selectiveSplashAllPlayersAreAllies);
	}

	@Test
	void clampingProtectsBounds() {
		BrewboundConfig cfg = new BrewboundConfig();
		cfg.potionMaxStackSize = 999;
		cfg.splashThrowCooldownTicks = -5;
		cfg.pouchCapacityLeather = 10;
		cfg.pouchCapacityReinforced = 5;
		cfg.pouchCapacityNetherite = 2;
		cfg.maxResistanceLevel = 9;
		cfg.durationMultiplierLong2 = Double.NaN;
		cfg.durationMultiplierLong3 = 0.5;
		cfg.clamp();

		assertEquals(64, cfg.potionMaxStackSize);
		assertEquals(0, cfg.splashThrowCooldownTicks);
		assertEquals(10, cfg.pouchCapacityLeather);
		assertEquals(10, cfg.pouchCapacityReinforced);
		assertEquals(10, cfg.pouchCapacityNetherite);
		assertEquals(5, cfg.maxResistanceLevel);
		assertEquals(1.5, cfg.durationMultiplierLong2);
		assertEquals(1.5, cfg.durationMultiplierLong3);
	}

	@Test
	void roundTripsJson(@TempDir Path tempDir) {
		Path file = tempDir.resolve("brewbound.json");
		BrewboundConfig orig = new BrewboundConfig();
		orig.splashThrowCooldownTicks = 25;
		orig.selectiveSplashAllPlayersAreAllies = true;
		BrewboundConfig.saveToPath(file, orig);

		assertTrue(Files.exists(file));
		BrewboundConfig reloaded = BrewboundConfig.loadFromPath(file);
		assertEquals(25, reloaded.splashThrowCooldownTicks);
		assertTrue(reloaded.selectiveSplashAllPlayersAreAllies);
	}
}
