package com.brewbound.alchemy;

import com.brewbound.component.BrewMetadata;
import com.brewbound.config.BrewboundConfig;
import com.brewbound.recipe.AlchemyComboRecipe;
import com.brewbound.recipe.ModRecipes;
import com.brewbound.registry.ModDataComponents;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Evaluates Alchemy Table inputs (2-3 potion slots + catalyst) into either a curated
 * special combination or a freeform multi-effect potion.
 */
public final class AlchemyMixingEngine {
	public record MixResult(ItemStack output, int xpCost, AlchemyMixingMath.Status status) {
		public boolean isValid() {
			return !output.isEmpty() && status == AlchemyMixingMath.Status.OK;
		}
	}

	private AlchemyMixingEngine() {
	}

	public static MixResult evaluate(Level level, List<ItemStack> potionInputs, ItemStack catalyst) {
		List<ItemStack> nonEmpty = new ArrayList<>();
		for (ItemStack s : potionInputs) {
			if (!s.isEmpty()) {
				nonEmpty.add(s);
			}
		}
		if (nonEmpty.size() < 2) {
			return new MixResult(ItemStack.EMPTY, 0, AlchemyMixingMath.Status.EMPTY);
		}

		Item form = nonEmpty.get(0).getItem();
		if (!BrewingUpgradeEngine.isPotionContainer(nonEmpty.get(0))) {
			return new MixResult(ItemStack.EMPTY, 0, AlchemyMixingMath.Status.EMPTY);
		}
		for (ItemStack s : nonEmpty) {
			if (!BrewingUpgradeEngine.isPotionContainer(s) || s.getItem() != form) {
				return new MixResult(ItemStack.EMPTY, 0, AlchemyMixingMath.Status.FORM_MISMATCH);
			}
		}

		Set<String> presentEffectIds = new LinkedHashSet<>();
		List<String> formNames = new ArrayList<>();
		List<List<AlchemyMixingMath.EffectSpec>> perBottleSpecs = new ArrayList<>();
		Map<String, Holder<MobEffect>> effectHolders = new LinkedHashMap<>();
		List<Integer> colors = new ArrayList<>();

		for (ItemStack s : nonEmpty) {
			formNames.add(BuiltInRegistries.ITEM.getKey(s.getItem()).toString());
			PotionContents contents = s.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
			colors.add(contents.getColor());
			List<AlchemyMixingMath.EffectSpec> bottleSpecs = new ArrayList<>();
			for (MobEffectInstance inst : contents.getAllEffects()) {
				String effId = inst.getEffect().unwrapKey().map(k -> k.identifier().toString()).orElse("");
				if (!effId.isEmpty()) {
					presentEffectIds.add(effId);
					effectHolders.putIfAbsent(effId, inst.getEffect());
					bottleSpecs.add(new AlchemyMixingMath.EffectSpec(effId, inst.getDuration(), inst.getAmplifier()));
				}
			}
			perBottleSpecs.add(bottleSpecs);
		}

		BrewboundConfig cfg = BrewboundConfig.get();

		// 1. Check curated combo recipes when exactly 2 bottles are present.
		if (nonEmpty.size() == 2 && !catalyst.isEmpty()) {
			if (level instanceof ServerLevel serverLevel) {
				for (RecipeHolder<?> holder : serverLevel.getServer().getRecipeManager().getRecipes()) {
					if (holder.value() instanceof AlchemyComboRecipe recipe && recipe.matchesEffects(presentEffectIds, catalyst)) {
						ItemStack out = recipe.createOutput(form);
						if (!out.isEmpty()) {
							return new MixResult(out, cfg.curatedComboXpLevels, AlchemyMixingMath.Status.OK);
						}
					}
				}
			}
			for (CuratedBrewCatalog.CuratedBrewDef def : CuratedBrewCatalog.all()) {
				if (def.matchesInputs(presentEffectIds, catalyst)) {
					return new MixResult(def.createStack(form), cfg.curatedComboXpLevels, AlchemyMixingMath.Status.OK);
				}
			}
		}

		// 2. Fallback to freeform mixing (2-3 effects, full duration, conflicting allowed).
		String catalystId = catalyst.isEmpty() ? "" : BuiltInRegistries.ITEM.getKey(catalyst.getItem()).toString();
		AlchemyMixingMath.FreeformPlan plan = AlchemyMixingMath.evaluateFreeform(
				formNames,
				perBottleSpecs,
				catalystId,
				cfg.freeformMaxEffects,
				cfg.freeformTwoEffectXpLevels,
				cfg.freeformThreeEffectXpLevels
		);
		if (plan.status() != AlchemyMixingMath.Status.OK) {
			return new MixResult(ItemStack.EMPTY, plan.xpCost(), plan.status());
		}

		List<MobEffectInstance> mergedInstances = new ArrayList<>();
		for (AlchemyMixingMath.EffectSpec spec : plan.mergedEffects()) {
			Holder<MobEffect> holder = effectHolders.get(spec.id());
			if (holder != null) {
				mergedInstances.add(new MobEffectInstance(holder, spec.duration(), spec.amplifier()));
			}
		}

		int blendedColor = AlchemyMixingMath.blendColors(colors);
		ItemStack result = new ItemStack(form);
		result.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.of(blendedColor), mergedInstances, Optional.empty()));
		result.set(ModDataComponents.BREW_META, new BrewMetadata(1, 0, Optional.empty(), true));
		result.set(DataComponents.ITEM_NAME, BrewingUpgradeEngine.formatBrewName(form, Component.translatable("brewbound.brew.mixed_potion")));
		return new MixResult(result, plan.xpCost(), AlchemyMixingMath.Status.OK);
	}

	public static boolean isKnownAlchemyCatalyst(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		if (stack.is(Items.AMETHYST_SHARD) || stack.is(Items.GHAST_TEAR) || stack.is(Items.DRAGON_BREATH)) {
			return true;
		}
		for (CuratedBrewCatalog.CuratedBrewDef def : CuratedBrewCatalog.all()) {
			if (stack.is(def.catalyst())) {
				return true;
			}
		}
		return false;
	}
}
