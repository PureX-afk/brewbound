package com.brewbound.effect;

import com.brewbound.BrewboundMod;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

public final class ModEffects {
	public static final Holder<MobEffect> LIFESTEAL = register("lifesteal", new LifestealEffect());
	public static final Holder<MobEffect> FROST_AURA = register("frost_aura", new FrostAuraEffect());
	public static final Holder<MobEffect> CLEANSING = register("cleansing", new CleansingEffect());
	public static final Holder<MobEffect> TRUE_SIGHT = register("true_sight", new TrueSightEffect());
	public static final Holder<MobEffect> CORROSION = register("corrosion", new CorrosionEffect());

	private ModEffects() {
	}

	private static Holder<MobEffect> register(String name, MobEffect effect) {
		return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, BrewboundMod.id(name), effect);
	}

	public static void init() {
		// Triggers static registration.
	}

	public static final class LifestealEffect extends MobEffect {
		public LifestealEffect() {
			super(MobEffectCategory.BENEFICIAL, 0xB81D3A);
		}
	}

	public static final class FrostAuraEffect extends MobEffect {
		public FrostAuraEffect() {
			super(MobEffectCategory.HARMFUL, 0x6BD4FF, ParticleTypes.SNOWFLAKE);
		}

		@Override
		public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
			int interval = Math.max(10, 25 - amplifier * 3);
			return duration % interval == 0;
		}

		@Override
		public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
			entity.setTicksFrozen(Math.min(entity.getTicksRequiredToFreeze() + 40, entity.getTicksFrozen() + 30 + amplifier * 10));
			float damage = 1.0f + 0.5f * amplifier;
			entity.hurtServer(level, entity.damageSources().freeze(), damage);
			level.sendParticles(ParticleTypes.SNOWFLAKE, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(), 6, 0.5, 0.4, 0.5, 0.02);

			double radius = 2.5 + 0.5 * amplifier;
			AABB box = entity.getBoundingBox().inflate(radius, 1.5, radius);
			for (LivingEntity nearby : level.getEntitiesOfClass(LivingEntity.class, box)) {
				if (nearby != entity && nearby.isAlive()) {
					nearby.setTicksFrozen(Math.min(nearby.getTicksRequiredToFreeze(), nearby.getTicksFrozen() + 20 + amplifier * 8));
					nearby.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, Math.min(2, amplifier / 2), false, true));
				}
			}
			return true;
		}
	}

	public static final class CleansingEffect extends MobEffect {
		public CleansingEffect() {
			super(MobEffectCategory.BENEFICIAL, 0xF5E6A8);
		}

		@Override
		public void onEffectAdded(LivingEntity entity, int amplifier) {
			stripHarmfulEffects(entity);
		}

		@Override
		public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
			return duration % 10 == 0;
		}

		@Override
		public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
			stripHarmfulEffects(entity);
			return true;
		}

		public static void stripHarmfulEffects(LivingEntity entity) {
			List<Holder<MobEffect>> toRemove = new ArrayList<>();
			for (MobEffectInstance inst : entity.getActiveEffects()) {
				if (inst.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
					toRemove.add(inst.getEffect());
				}
			}
			for (Holder<MobEffect> holder : toRemove) {
				entity.removeEffect(holder);
			}
		}
	}

	public static final class TrueSightEffect extends MobEffect {
		public TrueSightEffect() {
			super(MobEffectCategory.BENEFICIAL, 0x22C7B8);
		}

		@Override
		public void onEffectAdded(LivingEntity entity, int amplifier) {
			entity.removeEffect(MobEffects.DARKNESS);
			entity.removeEffect(MobEffects.BLINDNESS);
		}

		@Override
		public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
			return duration % 10 == 0;
		}

		@Override
		public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
			entity.removeEffect(MobEffects.DARKNESS);
			entity.removeEffect(MobEffects.BLINDNESS);
			return true;
		}
	}

	public static final class CorrosionEffect extends MobEffect {
		public CorrosionEffect() {
			super(MobEffectCategory.HARMFUL, 0x78C832);
			addAttributeModifier(Attributes.ARMOR, BrewboundMod.id("corrosion_armor"), -3.0, AttributeModifier.Operation.ADD_VALUE);
			addAttributeModifier(Attributes.ARMOR_TOUGHNESS, BrewboundMod.id("corrosion_toughness"), -1.5, AttributeModifier.Operation.ADD_VALUE);
		}
	}
}
