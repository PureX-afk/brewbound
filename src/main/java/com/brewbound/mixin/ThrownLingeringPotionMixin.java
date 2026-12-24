package com.brewbound.mixin;

import com.brewbound.alchemy.AreaEffectCloudSelective;
import com.brewbound.alchemy.PotionEffectResolver;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownLingeringPotion.class)
public abstract class ThrownLingeringPotionMixin extends AbstractThrownPotion {
	protected ThrownLingeringPotionMixin(EntityType<? extends AbstractThrownPotion> entityType, Level level) {
		super(entityType, level);
	}

	@Inject(method = "onHitAsPotion", at = @At("HEAD"), cancellable = true)
	private void brewbound$spawnResolvedCloud(ServerLevel level, ItemStack stack, HitResult hitResult, CallbackInfo ci) {
		AreaEffectCloud cloud = new AreaEffectCloud(level(), getX(), getY(), getZ());
		if (getOwner() instanceof LivingEntity owner) {
			cloud.setOwner(owner);
		}
		cloud.setRadius(3.0f);
		cloud.setRadiusOnUse(-0.5f);
		cloud.setDuration(600);
		cloud.setWaitTime(10);
		cloud.setRadiusPerTick(-cloud.getRadius() / (float) cloud.getDuration());
		cloud.applyComponentsFromItemStack(stack);
		cloud.setPotionContents(PotionEffectResolver.resolveContents(stack));
		((AreaEffectCloudSelective) cloud).brewbound$setSelective(PotionEffectResolver.isSelectiveSplash(stack));
		level.addFreshEntity(cloud);
		ci.cancel();
	}
}
