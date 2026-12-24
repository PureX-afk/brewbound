package com.brewbound;

import com.brewbound.alchemy.AllyHelper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AllyHelperTest {
	@Test
	void selectiveSplashSeparatesBeneficialAndHarmfulEffects() {
		// Ally gets buffs, avoids debuffs
		assertTrue(AllyHelper.shouldAffectPure(true, true, true));
		assertFalse(AllyHelper.shouldAffectPure(true, false, true));

		// Enemy gets debuffs, avoids buffs
		assertFalse(AllyHelper.shouldAffectPure(false, true, true));
		assertTrue(AllyHelper.shouldAffectPure(false, false, true));

		// Non-selective hits everyone
		assertTrue(AllyHelper.shouldAffectPure(true, false, false));
		assertTrue(AllyHelper.shouldAffectPure(false, true, false));
	}
}
