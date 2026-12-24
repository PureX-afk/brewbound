package com.brewbound.mixin;

import com.brewbound.alchemy.AllyHelper;
import com.brewbound.alchemy.PotionEffectResolver;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ThrownSplashPotion.class)
public abstract class ThrownSplashPotionMixin extends AbstractThrownPotion {
	protected ThrownSplashPotionMixin(EntityType<? extends AbstractThrownPotion> entityType, Level level) {
		super(entityType, level);
	}

	@Inject(method = "onHitAsPotion", at = @At("HEAD"), cancellable = true)
	private void brewbound$applyResolvedSplash(ServerLevel level, ItemStack stack, HitResult hitResult, CallbackInfo ci) {
		List<MobEffectInstance> effects = PotionEffectResolver.resolveEffects(stack);
		if (effects.isEmpty()) {
			ci.cancel();
			return;
		}
		float durationScale = stack.getOrDefault(DataComponents.POTION_DURATION_SCALE, 1.0f);
		boolean selective = PotionEffectResolver.isSelectiveSplash(stack);
		Entity owner = getOwner();
		Entity effectSource = getEffectSource();

		AABB impactBox = getBoundingBox().move(hitResult.getLocation().subtract(position()));
		AABB searchBox = impactBox.inflate(4.0, 2.0, 4.0);
		List<LivingEntity> targets = level().getEntitiesOfClass(LivingEntity.class, searchBox);
		float margin = ProjectileUtil.computeMargin(this);

		for (LivingEntity target : targets) {
			if (!target.isAffectedByPotions()) {
				continue;
			}
			double distSqr = impactBox.distanceToSqr(target.getBoundingBox().inflate(margin));
			if (distSqr >= 16.0) {
				continue;
			}
			double proximity = target == (hitResult instanceof net.minecraft.world.phys.EntityHitResult ehr ? ehr.getEntity() : null)
					? 1.0
					: 1.0 - Math.sqrt(distSqr) / 4.0;
			if (proximity <= 0.0) {
				continue;
			}

			for (MobEffectInstance inst : effects) {
				if (!AllyHelper.shouldAffect(owner, target, inst, selective)) {
					continue;
				}
				Holder<MobEffect> holder = inst.getEffect();
				if (holder.value().isInstantenous()) {
					holder.value().applyInstantenousEffect(level, this, owner, target, inst.getAmplifier(), proximity);
				} else {
					int dur = (int) (proximity * inst.getDuration() * durationScale + 0.5);
					MobEffectInstance applied = new MobEffectInstance(holder, dur, inst.getAmplifier(), inst.isAmbient(), inst.isVisible(), inst.showIcon());
					if (!applied.endsWithin(20)) {
						target.addEffect(applied, effectSource);
					}
				}
			}
		}
		ci.cancel();
	}
}
