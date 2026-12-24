package com.brewbound.mixin;

import com.brewbound.config.BrewboundConfig;
import com.brewbound.effect.ModEffects;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Shadow
	public abstract boolean hasEffect(Holder<MobEffect> effect);

	@Shadow
	public abstract MobEffectInstance getEffect(Holder<MobEffect> effect);

	/**
	 * Clamps Resistance amplifier during damage absorption so Resistance never exceeds
	 * maxResistanceLevel (default IV = 80% reduction).
	 */
	@Redirect(
			method = "getDamageAfterMagicAbsorb",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffectInstance;getAmplifier()I")
	)
	private int brewbound$clampResistanceAmplifier(MobEffectInstance instance) {
		int amp = instance.getAmplifier();
		if (instance.getEffect().is(MobEffects.RESISTANCE)) {
			int maxAmp = Math.max(0, BrewboundConfig.get().maxResistanceLevel - 1);
			return Math.min(amp, maxAmp);
		}
		return amp;
	}

	@Inject(method = "canBeAffected", at = @At("HEAD"), cancellable = true)
	private void brewbound$applyImmunities(MobEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
		MobEffect value = effect.getEffect().value();
		if (hasEffect(ModEffects.CLEANSING) && value.getCategory() == MobEffectCategory.HARMFUL) {
			cir.setReturnValue(false);
			return;
		}
		if (hasEffect(ModEffects.TRUE_SIGHT) && (effect.getEffect().is(MobEffects.DARKNESS) || effect.getEffect().is(MobEffects.BLINDNESS))) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "hurtServer", at = @At("RETURN"))
	private void brewbound$applyLifesteal(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValue() || amount <= 0.0f) {
			return;
		}
		if (!(source.getEntity() instanceof LivingEntity attacker)) {
			return;
		}
		if (source.getDirectEntity() != attacker) {
			return;
		}
		if (!attacker.hasEffect(ModEffects.LIFESTEAL) || !attacker.isAlive()) {
			return;
		}
		MobEffectInstance lifesteal = attacker.getEffect(ModEffects.LIFESTEAL);
		if (lifesteal == null) {
			return;
		}
		float ratio = 0.12f + 0.06f * lifesteal.getAmplifier();
		float heal = Math.min(10.0f, amount * ratio);
		if (heal > 0.0f) {
			attacker.heal(heal);
		}
	}
}
