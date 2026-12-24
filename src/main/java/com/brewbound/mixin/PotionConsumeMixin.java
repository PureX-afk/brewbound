package com.brewbound.mixin;

import com.brewbound.alchemy.PotionEffectResolver;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PotionContents.class)
public abstract class PotionConsumeMixin {
	@Inject(method = "onConsume", at = @At("HEAD"), cancellable = true)
	private void brewbound$applyResolvedEffectsOnConsume(Level level, LivingEntity entity, ItemStack stack, Consumable consumable, CallbackInfo ci) {
		if (!(level instanceof ServerLevel serverLevel)) {
			ci.cancel();
			return;
		}
		float durationScale = stack.getOrDefault(DataComponents.POTION_DURATION_SCALE, 1.0f);
		Player sourcePlayer = entity instanceof Player p ? p : null;
		for (MobEffectInstance inst : PotionEffectResolver.resolveEffects(stack)) {
			if (inst.getEffect().value().isInstantenous()) {
				inst.getEffect().value().applyInstantenousEffect(serverLevel, sourcePlayer, sourcePlayer, entity, inst.getAmplifier(), 1.0);
			} else {
				int dur = durationScale == 1.0f ? inst.getDuration() : Math.max(1, Math.round(inst.getDuration() * durationScale));
				entity.addEffect(new MobEffectInstance(inst.getEffect(), dur, inst.getAmplifier(), inst.isAmbient(), inst.isVisible(), inst.showIcon()));
			}
		}
		ci.cancel();
	}
}
