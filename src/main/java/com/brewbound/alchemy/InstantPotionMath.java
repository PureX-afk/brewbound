package com.brewbound.alchemy;

/**
 * Computes Instant Health / Instant Damage amounts with safe tapered scaling
 * above Level II so high-tier potions (III-VI) do not cause exponential one-shots.
 */
public final class InstantPotionMath {
	private InstantPotionMath() {
	}

	/**
	 * Base HP healed or damaged before splash proximity multiplier.
	 * Vanilla:
	 * - Heal: 4 * 2^amp (I=4, II=8)
	 * - Harm: 6 * 2^amp (I=6, II=12)
	 * Tapered (for amp >= 2, i.e., Level III+):
	 * - III=16, IV=20, V=24, VI=28 (16 + 4 * (amp - 2))
	 */
	public static double computeAmount(boolean isHarm, int amplifier, boolean taperHighLevels) {
		int amp = Math.max(0, amplifier);
		if (taperHighLevels && amp >= 2) {
			return 16.0 + 4.0 * (amp - 2);
		}
		double base = isHarm ? 6.0 : 4.0;
		return base * (1 << Math.min(amp, 20));
	}

	public static double computeScaledAmount(boolean isHarm, int amplifier, double proximityMultiplier, boolean taperHighLevels) {
		return computeAmount(isHarm, amplifier, taperHighLevels) * proximityMultiplier;
	}
}
