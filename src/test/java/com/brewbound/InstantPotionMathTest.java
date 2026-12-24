package com.brewbound;

import com.brewbound.alchemy.InstantPotionMath;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InstantPotionMathTest {
	@Test
	void vanillaLevelsUnchanged() {
		assertEquals(4.0, InstantPotionMath.computeAmount(false, 0, true));
		assertEquals(8.0, InstantPotionMath.computeAmount(false, 1, true));
		assertEquals(6.0, InstantPotionMath.computeAmount(true, 0, true));
		assertEquals(12.0, InstantPotionMath.computeAmount(true, 1, true));
	}

	@Test
	void taperedHighLevelsPreventOneShots() {
		assertEquals(16.0, InstantPotionMath.computeAmount(true, 2, true));
		assertEquals(20.0, InstantPotionMath.computeAmount(true, 3, true));
		assertEquals(24.0, InstantPotionMath.computeAmount(true, 4, true));
		assertEquals(28.0, InstantPotionMath.computeAmount(true, 5, true));
		assertEquals(16.0, InstantPotionMath.computeAmount(false, 2, true));
		assertEquals(28.0, InstantPotionMath.computeAmount(false, 5, true));
	}

	@Test
	void untaperedUsesExponentialVanillaMath() {
		assertEquals(24.0, InstantPotionMath.computeAmount(true, 2, false));
		assertEquals(48.0, InstantPotionMath.computeAmount(true, 3, false));
		assertEquals(192.0, InstantPotionMath.computeAmount(true, 5, false));
	}

	@Test
	void proximityScalingAppliesCleanly() {
		assertEquals(12.0, InstantPotionMath.computeScaledAmount(true, 4, 0.5, true));
	}
}
