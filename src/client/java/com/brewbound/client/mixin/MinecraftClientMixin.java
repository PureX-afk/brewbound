package com.brewbound.client.mixin;

import com.brewbound.effect.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftClientMixin {
	@Shadow
	public LocalPlayer player;

	@Inject(method = "shouldEntityAppearGlowing", at = @At("RETURN"), cancellable = true)
	private void brewbound$trueSightHighlight(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValue() || this.player == null || entity == this.player || !(entity instanceof LivingEntity)) {
			return;
		}
		MobEffectInstance trueSight = this.player.getEffect(ModEffects.TRUE_SIGHT);
		if (trueSight == null) {
			return;
		}
		double range = 20.0 + 8.0 * trueSight.getAmplifier();
		if (entity.distanceToSqr(this.player) <= range * range) {
			cir.setReturnValue(true);
		}
	}
}
