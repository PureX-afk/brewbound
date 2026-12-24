package com.brewbound;

import com.brewbound.alchemy.AlchemyMixingMath;
import com.brewbound.alchemy.AlchemyMixingMath.EffectSpec;
import com.brewbound.alchemy.AlchemyMixingMath.Status;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AlchemyMixingMathTest {
	@Test
	void twoEffectFreeformMixPreservesDurationAndRequiresAmethyst() {
		var res = AlchemyMixingMath.evaluateFreeform(
				List.of("minecraft:potion", "minecraft:potion"),
				List.of(
						List.of(new EffectSpec("minecraft:strength", 3600, 0)),
						List.of(new EffectSpec("minecraft:poison", 900, 0)) // conflicting effects allowed!
				),
				"minecraft:amethyst_shard",
				3, 3, 7
		);
		assertEquals(Status.OK, res.status());
		assertEquals(3, res.xpCost());
		assertEquals(2, res.mergedEffects().size());
		assertEquals(3600, res.mergedEffects().get(0).duration());
		assertEquals(900, res.mergedEffects().get(1).duration());
	}

	@Test
	void threeEffectMixRequiresGhastTearOrDragonBreath() {
		var bottles = List.of("minecraft:splash_potion", "minecraft:splash_potion", "minecraft:splash_potion");
		var effects = List.of(
				List.of(new EffectSpec("minecraft:speed", 3600, 0)),
				List.of(new EffectSpec("minecraft:strength", 3600, 0)),
				List.of(new EffectSpec("minecraft:jump_boost", 3600, 0))
		);
		assertEquals(Status.NEED_CATALYST, AlchemyMixingMath.evaluateFreeform(bottles, effects, "minecraft:amethyst_shard", 3, 3, 7).status());
		assertEquals(Status.OK, AlchemyMixingMath.evaluateFreeform(bottles, effects, "minecraft:ghast_tear", 3, 3, 7).status());
		var breath = AlchemyMixingMath.evaluateFreeform(bottles, effects, "minecraft:dragon_breath", 3, 3, 7);
		assertEquals(Status.OK, breath.status());
		assertEquals(7, breath.xpCost());
	}

	@Test
	void rejectsMismatchAndTooManyEffects() {
		var mismatch = AlchemyMixingMath.evaluateFreeform(
				List.of("minecraft:potion", "minecraft:splash_potion"),
				List.of(
						List.of(new EffectSpec("minecraft:speed", 1200, 0)),
						List.of(new EffectSpec("minecraft:strength", 1200, 0))
				),
				"minecraft:amethyst_shard",
				3, 3, 7
		);
		assertEquals(Status.FORM_MISMATCH, mismatch.status());

		var tooMany = AlchemyMixingMath.evaluateFreeform(
				List.of("minecraft:potion", "minecraft:potion"),
				List.of(
						List.of(new EffectSpec("a", 100, 0), new EffectSpec("b", 100, 0)),
						List.of(new EffectSpec("c", 100, 0), new EffectSpec("d", 100, 0))
				),
				"minecraft:ghast_tear",
				3, 3, 7
		);
		assertEquals(Status.TOO_MANY_EFFECTS, tooMany.status());
	}

	@Test
	void blendsRgbColorsProperly() {
		assertEquals(0x7F007F, AlchemyMixingMath.blendColors(List.of(0xFF0000, 0x0000FF)));
		assertEquals(0xFFFFFF, AlchemyMixingMath.blendColors(List.of(0xFFFFFF, 0xFFFFFF)));
	}
}
