package com.brewbound.alchemy;

import com.brewbound.config.BrewboundConfig;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Determines who counts as an ally for Selective Splash potions and per-effect targeting.
 */
public final class AllyHelper {
	private AllyHelper() {
	}

	public static boolean isAlly(Entity owner, LivingEntity target) {
		return isAlly(owner, target, BrewboundConfig.get().selectiveSplashAllPlayersAreAllies);
	}

	public static boolean isAlly(Entity owner, LivingEntity target, boolean allPlayersAreAllies) {
		if (owner == null || target == null) {
			return false;
		}
		if (target == owner || target.getUUID().equals(owner.getUUID())) {
			return true;
		}
		if (target instanceof OwnableEntity ownable) {
			LivingEntity petOwner = ownable.getOwner();
			if (petOwner != null && petOwner.getUUID().equals(owner.getUUID())) {
				return true;
			}
		}
		if (owner.isAlliedTo(target)) {
			return true;
		}
		return allPlayersAreAllies && target instanceof Player;
	}

	public static boolean shouldAffect(Entity owner, LivingEntity target, MobEffectInstance effect, boolean selective) {
		if (!selective || owner == null) {
			return true;
		}
		return shouldAffectPure(isAlly(owner, target), effect.getEffect().value().isBeneficial(), true);
	}

	/**
	 * Pure boolean predicate for Selective Splash targeting.
	 * Beneficial effects affect allies only; non-beneficial effects affect non-allies only.
	 */
	public static boolean shouldAffectPure(boolean targetIsAlly, boolean effectIsBeneficial, boolean selective) {
		if (!selective) {
			return true;
		}
		return effectIsBeneficial ? targetIsAlly : !targetIsAlly;
	}
}
