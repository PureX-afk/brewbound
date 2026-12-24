package com.brewbound.mixin;

import com.brewbound.config.BrewboundConfig;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ThrowablePotionItem.class)
public abstract class ThrowablePotionItemMixin {
	@Inject(method = "use", at = @At("RETURN"))
	private void brewbound$applyThrowCooldown(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
		int cd = BrewboundConfig.get().splashThrowCooldownTicks;
		if (cd > 0 && cir.getReturnValue().consumesAction()) {
			player.getCooldowns().addCooldown(new ItemStack(Items.SPLASH_POTION), cd);
			player.getCooldowns().addCooldown(new ItemStack(Items.LINGERING_POTION), cd);
		}
	}
}
