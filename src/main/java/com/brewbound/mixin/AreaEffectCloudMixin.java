package com.brewbound.mixin;

import com.brewbound.alchemy.AllyHelper;
import com.brewbound.alchemy.AreaEffectCloudSelective;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mixin(AreaEffectCloud.class)
public abstract class AreaEffectCloudMixin extends Entity implements AreaEffectCloudSelective {
	@Unique
	private static final String SELECTIVE_KEY = "brewbound_selective";

	@Unique
	private boolean brewbound$selective;

	@Shadow
	private PotionContents potionContents;

	@Shadow
	private float potionDurationScale;

	@Shadow
	@Final
	private Map<Entity, Integer> victims;

	@Shadow
	private int duration;

	@Shadow
	private int waitTime;

	@Shadow
	private int reapplicationDelay;

	@Shadow
	private float radiusPerTick;

	@Shadow
	private float radiusOnUse;

	@Shadow
	private int durationOnUse;

	@Shadow
	public abstract boolean isWaiting();

	@Shadow
	protected abstract void setWaiting(boolean waiting);

	@Shadow
	public abstract float getRadius();

	@Shadow
	public abstract void setRadius(float radius);

	@Shadow
	public abstract LivingEntity getOwner();

	protected AreaEffectCloudMixin(EntityType<?> entityType, Level level) {
		super(entityType, level);
	}

	@Override
	public boolean brewbound$isSelective() {
		return brewbound$selective;
	}

	@Override
	public void brewbound$setSelective(boolean selective) {
		this.brewbound$selective = selective;
	}

	@Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
	private void brewbound$readSelective(ValueInput input, CallbackInfo ci) {
		this.brewbound$selective = input.getBooleanOr(SELECTIVE_KEY, false);
	}

	@Inject(method = "addAdditionalSaveData", at = @At("RETURN"))
	private void brewbound$writeSelective(ValueOutput output, CallbackInfo ci) {
		if (this.brewbound$selective) {
			output.putBoolean(SELECTIVE_KEY, true);
		}
	}

	@Inject(method = "serverTick", at = @At("HEAD"), cancellable = true)
	private void brewbound$selectiveServerTick(ServerLevel level, CallbackInfo ci) {
		if (!this.brewbound$selective) {
			return;
		}
		if (this.duration != -1 && this.tickCount - this.waitTime >= this.duration) {
			discard();
			ci.cancel();
			return;
		}
		boolean waiting = isWaiting();
		boolean shouldWait = this.tickCount < this.waitTime;
		if (waiting != shouldWait) {
			setWaiting(shouldWait);
		}
		if (shouldWait) {
			ci.cancel();
			return;
		}
		float radius = getRadius();
		if (this.radiusPerTick != 0.0f) {
			radius += this.radiusPerTick;
			if (radius < 0.5f) {
				discard();
				ci.cancel();
				return;
			}
			setRadius(radius);
		}
		if (this.tickCount % 5 == 0) {
			this.victims.entrySet().removeIf(entry -> this.tickCount >= entry.getValue());
			if (!this.potionContents.hasEffects()) {
				this.victims.clear();
			} else {
				List<MobEffectInstance> effects = new ArrayList<>();
				this.potionContents.forEachEffect(effects::add, this.potionDurationScale);
				List<LivingEntity> entities = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox());
				LivingEntity owner = getOwner();
				for (LivingEntity target : entities) {
					if (this.victims.containsKey(target) || !target.isAffectedByPotions()) {
						continue;
					}
					double dx = target.getX() - getX();
					double dz = target.getZ() - getZ();
					if (dx * dx + dz * dz > radius * radius) {
						continue;
					}
					boolean appliedAny = false;
					for (MobEffectInstance inst : effects) {
						if (!AllyHelper.shouldAffect(owner, target, inst, true)) {
							continue;
						}
						if (inst.getEffect().value().isInstantenous()) {
							inst.getEffect().value().applyInstantenousEffect(level, this, owner, target, inst.getAmplifier(), 0.5);
							appliedAny = true;
						} else if (target.canBeAffected(inst)) {
							target.addEffect(new MobEffectInstance(inst), this);
							appliedAny = true;
						}
					}
					if (appliedAny) {
						this.victims.put(target, this.tickCount + this.reapplicationDelay);
						if (this.radiusOnUse != 0.0f) {
							radius += this.radiusOnUse;
							if (radius < 0.5f) {
								discard();
								ci.cancel();
								return;
							}
							setRadius(radius);
						}
						if (this.durationOnUse != 0 && this.duration != -1) {
							this.duration += this.durationOnUse;
							if (this.duration <= 0) {
								discard();
								ci.cancel();
								return;
							}
						}
					}
				}
			}
		}
		ci.cancel();
	}
}
