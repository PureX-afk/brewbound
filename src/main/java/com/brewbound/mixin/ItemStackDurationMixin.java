package com.brewbound.mixin;

import com.brewbound.alchemy.PotionEffectResolver;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackDurationMixin {
	@Inject(method = "getUseDuration", at = @At("RETURN"), cancellable = true)
	private void brewbound$applyQuickSipDuration(LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
		ItemStack self = (ItemStack) (Object) this;
		if (self.is(Items.POTION)) {
			int base = cir.getReturnValue();
			if (base > 0) {
				cir.setReturnValue(PotionEffectResolver.getDrinkDurationTicks(self, base));
			}
		}
	}
}
