package com.brewbound.mixin;

import com.brewbound.alchemy.BrewingUpgradeEngine;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PotionBrewing.class)
public abstract class PotionBrewingMixin {
	@Inject(method = "isIngredient", at = @At("RETURN"), cancellable = true)
	private void brewbound$allowCustomIngredients(ItemStack ingredient, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValue() && BrewingUpgradeEngine.isCustomIngredient(ingredient)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "hasMix", at = @At("RETURN"), cancellable = true)
	private void brewbound$allowCustomMixes(ItemStack potion, ItemStack ingredient, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValue() && BrewingUpgradeEngine.hasCustomMix(potion, ingredient)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "mix", at = @At("HEAD"), cancellable = true)
	private void brewbound$applyCustomMix(ItemStack ingredient, ItemStack potion, CallbackInfoReturnable<ItemStack> cir) {
		if (BrewingUpgradeEngine.hasCustomMix(potion, ingredient)) {
			ItemStack result = BrewingUpgradeEngine.applyCustomMix(ingredient, potion);
			if (!result.isEmpty()) {
				cir.setReturnValue(result);
			}
		}
	}

	@Inject(method = "mix", at = @At("RETURN"))
	private void brewbound$stampVanillaResult(ItemStack ingredient, ItemStack potion, CallbackInfoReturnable<ItemStack> cir) {
		ItemStack result = cir.getReturnValue();
		if (result != potion && !result.isEmpty()) {
			BrewingUpgradeEngine.stampVanillaMetadata(ingredient, result);
		}
	}
}
