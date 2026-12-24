package com.brewbound.mixin;

import com.brewbound.alchemy.InstantPotionMath;
import com.brewbound.config.BrewboundConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.effect.HealOrHarmMobEffect")
public abstract class HealOrHarmMobEffectMixin {
	@Shadow
	@Final
	private boolean isHarm;

	@Inject(method = "applyEffectTick", at = @At("HEAD"), cancellable = true)
	private void brewbound$taperApplyEffectTick(ServerLevel level, LivingEntity entity, int amplifier, CallbackInfoReturnable<Boolean> cir) {
		if (amplifier < 2 || !BrewboundConfig.get().taperHighInstantPotions) {
			return;
		}
		boolean shouldHeal = this.isHarm == entity.isInvertedHealAndHarm();
		float amount = (float) InstantPotionMath.computeAmount(!shouldHeal, amplifier, true);
		if (shouldHeal) {
			entity.heal(Math.max(0.0f, amount));
		} else {
			entity.hurtServer(level, entity.damageSources().magic(), amount);
		}
		cir.setReturnValue(true);
	}

	@Inject(method = "applyInstantenousEffect", at = @At("HEAD"), cancellable = true)
	private void brewbound$taperInstantEffect(ServerLevel level, Entity source, Entity indirectSource, LivingEntity entity, int amplifier, double health, CallbackInfo ci) {
		if (amplifier < 2 || !BrewboundConfig.get().taperHighInstantPotions) {
			return;
		}
		boolean shouldHeal = this.isHarm == entity.isInvertedHealAndHarm();
		int amount = (int) (InstantPotionMath.computeScaledAmount(!shouldHeal, amplifier, health, true) + 0.5);
		if (shouldHeal) {
			entity.heal(Math.max(0, amount));
		} else if (source == null) {
			entity.hurtServer(level, entity.damageSources().magic(), amount);
		} else {
			entity.hurtServer(level, entity.damageSources().indirectMagic(source, indirectSource), amount);
		}
		ci.cancel();
	}
}
