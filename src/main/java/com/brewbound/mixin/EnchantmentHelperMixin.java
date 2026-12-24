package com.brewbound.mixin;

import com.brewbound.alchemy.BrewboundEnchantmentKeys;
import com.brewbound.alchemy.BrewingUpgradeEngine;
import com.brewbound.alchemy.PotionEffectResolver;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.stream.Stream;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
	@Inject(method = "getAvailableEnchantmentResults", at = @At("RETURN"))
	private static void brewbound$filterPotionEnchantments(
			int level,
			ItemStack stack,
			Stream<Holder<Enchantment>> possibleEnchantments,
			CallbackInfoReturnable<List<EnchantmentInstance>> cir
	) {
		if (!BrewingUpgradeEngine.isPotionContainer(stack)) {
			return;
		}
		List<EnchantmentInstance> results = cir.getReturnValue();
		if (!PotionEffectResolver.hasAnyEffects(stack)) {
			results.clear();
			return;
		}
		boolean hasTimed = PotionEffectResolver.hasAnyTimedEffect(stack);
		boolean hasScalable = PotionEffectResolver.hasAnyScalableEffect(stack);
		results.removeIf(inst -> {
			if (!hasTimed && inst.enchantment().is(BrewboundEnchantmentKeys.CHRONOS)) {
				return true;
			}
			return !hasScalable && inst.enchantment().is(BrewboundEnchantmentKeys.POTENCY_SURGE);
		});
	}
}
