package com.brewbound.alchemy;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure JVM rules for Alchemy Table freeform mixing and color blending.
 */
public final class AlchemyMixingMath {
	public record EffectSpec(String id, int duration, int amplifier) {
	}

	public enum Status {
		OK,
		EMPTY,
		FORM_MISMATCH,
		NO_EFFECTS,
		SAME_EFFECT,
		TOO_MANY_EFFECTS,
		NEED_CATALYST,
		NEED_XP
	}

	public record FreeformPlan(Status status, List<EffectSpec> mergedEffects, int xpCost) {
	}

	private AlchemyMixingMath() {
	}

	public static FreeformPlan evaluateFreeform(
			List<String> bottleForms,
			List<List<EffectSpec>> perBottleEffects,
			String catalystItemId,
			int maxEffects,
			int twoEffectXp,
			int threeEffectXp
	) {
		if (bottleForms.size() < 2) {
			return new FreeformPlan(Status.EMPTY, List.of(), 0);
		}
		String firstForm = bottleForms.get(0);
		for (String form : bottleForms) {
			if (!firstForm.equals(form)) {
				return new FreeformPlan(Status.FORM_MISMATCH, List.of(), 0);
			}
		}

		Map<String, EffectSpec> merged = new LinkedHashMap<>();
		for (List<EffectSpec> effects : perBottleEffects) {
			if (effects.isEmpty()) {
				return new FreeformPlan(Status.NO_EFFECTS, List.of(), 0);
			}
			for (EffectSpec spec : effects) {
				EffectSpec existing = merged.get(spec.id());
				if (existing == null) {
					merged.put(spec.id(), spec);
				} else {
					merged.put(spec.id(), new EffectSpec(
							spec.id(),
							Math.max(existing.duration(), spec.duration()),
							Math.max(existing.amplifier(), spec.amplifier())
					));
				}
			}
		}

		int distinctCount = merged.size();
		if (distinctCount < 2) {
			return new FreeformPlan(Status.SAME_EFFECT, List.of(), 0);
		}
		if (distinctCount > maxEffects) {
			return new FreeformPlan(Status.TOO_MANY_EFFECTS, List.of(), 0);
		}

		int xpCost;
		boolean validCatalyst;
		if (distinctCount == 2) {
			xpCost = twoEffectXp;
			validCatalyst = "minecraft:amethyst_shard".equals(catalystItemId);
		} else {
			xpCost = threeEffectXp;
			validCatalyst = "minecraft:ghast_tear".equals(catalystItemId) || "minecraft:dragon_breath".equals(catalystItemId);
		}

		if (!validCatalyst) {
			return new FreeformPlan(Status.NEED_CATALYST, List.copyOf(merged.values()), xpCost);
		}
		return new FreeformPlan(Status.OK, List.copyOf(merged.values()), xpCost);
	}

	/**
	 * Blends RGB integer colors cleanly by averaging each channel.
	 */
	public static int blendColors(Collection<Integer> colors) {
		if (colors.isEmpty()) {
			return 0x385DC6;
		}
		long r = 0, g = 0, b = 0;
		for (int c : colors) {
			r += (c >> 16) & 0xFF;
			g += (c >> 8) & 0xFF;
			b += c & 0xFF;
		}
		int n = colors.size();
		int rr = (int) (r / n);
		int gg = (int) (g / n);
		int bb = (int) (b / n);
		return (rr << 16) | (gg << 8) | bb;
	}
}
