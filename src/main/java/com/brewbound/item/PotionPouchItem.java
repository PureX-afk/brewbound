package com.brewbound.item;

import com.brewbound.alchemy.PotionEffectResolver;
import com.brewbound.component.PotionPouchContents;
import com.brewbound.config.BrewboundConfig;
import com.brewbound.registry.ModDataComponents;
import com.brewbound.tooltip.PotionPouchTooltipData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.ARGB;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.Optional;
import java.util.function.Consumer;

public class PotionPouchItem extends Item {
	private final PouchTier tier;

	public PotionPouchItem(PouchTier tier, Properties properties) {
		super(properties);
		this.tier = tier;
	}

	public PouchTier getTier() {
		return tier;
	}

	public int getCapacity() {
		return tier.getCapacity();
	}

	public static PotionPouchContents getContents(ItemStack stack) {
		return stack.getOrDefault(ModDataComponents.POTION_POUCH_CONTENTS, PotionPouchContents.EMPTY);
	}

	public static void setContents(ItemStack stack, PotionPouchContents contents) {
		if (contents.isEmpty()) {
			stack.remove(ModDataComponents.POTION_POUCH_CONTENTS);
		} else {
			stack.set(ModDataComponents.POTION_POUCH_CONTENTS, contents);
		}
	}

	@Override
	public boolean overrideStackedOnOther(ItemStack pouch, Slot slot, ClickAction action, Player player) {
		if (action != ClickAction.SECONDARY) {
			return false;
		}
		ItemStack target = slot.getItem();
		PotionPouchContents contents = getContents(pouch);
		if (target.isEmpty()) {
			if (!contents.isEmpty()) {
				PotionPouchContents.ExtractResult res = contents.extractSelectedStack();
				ItemStack remaining = slot.safeInsert(res.extracted());
				if (remaining.getCount() < res.extracted().getCount()) {
					PotionPouchContents next = res.contents();
					if (!remaining.isEmpty()) {
						next = next.insert(remaining, getCapacity()).contents();
					}
					setContents(pouch, next);
					player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8f, 0.8f + player.getRandom().nextFloat() * 0.4f);
					return true;
				}
			}
			return false;
		}
		if (PotionPouchContents.isAllowedPotion(target)) {
			PotionPouchContents.InsertResult res = contents.insert(target, getCapacity());
			if (res.insertedCount() > 0) {
				target.shrink(res.insertedCount());
				slot.setChanged();
				setContents(pouch, res.contents());
				player.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, 0.8f + player.getRandom().nextFloat() * 0.4f);
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean overrideOtherStackedOnMe(ItemStack pouch, ItemStack carried, Slot slot, ClickAction action, Player player, SlotAccess carriedAccess) {
		if (action != ClickAction.SECONDARY) {
			return false;
		}
		PotionPouchContents contents = getContents(pouch);
		if (carried.isEmpty()) {
			if (!contents.isEmpty()) {
				PotionPouchContents.ExtractResult res = contents.extractSelectedStack();
				if (!res.extracted().isEmpty()) {
					carriedAccess.set(res.extracted());
					setContents(pouch, res.contents());
					slot.setChanged();
					player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8f, 0.8f + player.getRandom().nextFloat() * 0.4f);
					return true;
				}
			}
			return false;
		}
		if (PotionPouchContents.isAllowedPotion(carried)) {
			PotionPouchContents.InsertResult res = contents.insert(carried, getCapacity());
			if (res.insertedCount() > 0) {
				carried.shrink(res.insertedCount());
				setContents(pouch, res.contents());
				slot.setChanged();
				player.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, 0.8f + player.getRandom().nextFloat() * 0.4f);
				return true;
			}
		}
		return false;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack pouch = player.getItemInHand(hand);
		PotionPouchContents contents = getContents(pouch);
		if (contents.isEmpty()) {
			if (!level.isClientSide()) {
				player.sendOverlayMessage(Component.translatable("message.brewbound.pouch.empty"));
			}
			return InteractionResult.FAIL;
		}

		ItemStack selected = contents.selectedStack();
		if (selected.is(Items.SPLASH_POTION) || selected.is(Items.LINGERING_POTION)) {
			int cd = BrewboundConfig.get().splashThrowCooldownTicks;
			if (player.getCooldowns().isOnCooldown(selected) || player.getCooldowns().isOnCooldown(pouch)) {
				return InteractionResult.FAIL;
			}
			boolean lingering = selected.is(Items.LINGERING_POTION);
			level.playSound(
					null,
					player.getX(),
					player.getY(),
					player.getZ(),
					lingering ? SoundEvents.LINGERING_POTION_THROW : SoundEvents.SPLASH_POTION_THROW,
					SoundSource.PLAYERS,
					0.5f,
					0.4f / (level.getRandom().nextFloat() * 0.4f + 0.8f)
			);
			if (level instanceof ServerLevel serverLevel) {
				ItemStack single = selected.copyWithCount(1);
				Projectile.spawnProjectileFromRotation(
						lingering
								? (lvl, owner, stack) -> new ThrownLingeringPotion(lvl, owner, stack)
								: (lvl, owner, stack) -> new ThrownSplashPotion(lvl, owner, stack),
						serverLevel,
						single,
						player,
						-20.0f,
						0.5f,
						1.0f
				);
				if (!player.hasInfiniteMaterials()) {
					PotionPouchContents.ExtractResult res = contents.extractSelectedOne();
					setContents(pouch, res.contents());
				}
			}
			if (cd > 0) {
				player.getCooldowns().addCooldown(new ItemStack(Items.SPLASH_POTION), cd);
				player.getCooldowns().addCooldown(new ItemStack(Items.LINGERING_POTION), cd);
				player.getCooldowns().addCooldown(pouch, cd);
			}
			player.awardStat(Stats.ITEM_USED.get(this));
			return InteractionResult.SUCCESS;
		}

		if (selected.is(Items.POTION)) {
			player.startUsingItem(hand);
			return InteractionResult.CONSUME;
		}
		return InteractionResult.PASS;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		ItemStack selected = getContents(stack).selectedStack();
		if (selected.is(Items.POTION)) {
			return ItemUseAnimation.DRINK;
		}
		return ItemUseAnimation.NONE;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity entity) {
		ItemStack selected = getContents(stack).selectedStack();
		if (selected.is(Items.POTION)) {
			return PotionEffectResolver.getDrinkDurationTicks(selected, 32);
		}
		return 0;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack pouch, Level level, LivingEntity entity) {
		PotionPouchContents contents = getContents(pouch);
		if (contents.isEmpty()) {
			return pouch;
		}
		ItemStack selected = contents.selectedStack();
		if (!selected.is(Items.POTION)) {
			return pouch;
		}
		if (level instanceof ServerLevel serverLevel) {
			for (MobEffectInstance inst : PotionEffectResolver.resolveEffects(selected)) {
				if (inst.getEffect().value().isInstantenous()) {
					inst.getEffect().value().applyInstantenousEffect(serverLevel, entity, entity, entity, inst.getAmplifier(), 1.0);
				} else {
					entity.addEffect(new MobEffectInstance(inst));
				}
			}
			if (entity instanceof Player player) {
				player.awardStat(Stats.ITEM_USED.get(this));
				if (!player.hasInfiniteMaterials()) {
					PotionPouchContents.ExtractResult res = contents.extractSelectedOne();
					setContents(pouch, res.contents());
					if (BrewboundConfig.get().pouchReturnEmptyBottle) {
						ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
						if (!player.getInventory().add(bottle)) {
							player.drop(bottle, false);
						}
					}
				}
			}
		}
		level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.GENERIC_DRINK, entity.getSoundSource(), 0.7f, 0.95f + level.getRandom().nextFloat() * 0.1f);
		entity.gameEvent(GameEvent.DRINK);
		return pouch;
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return getContents(stack).totalCount() > 0;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		int count = getContents(stack).totalCount();
		int cap = Math.max(1, getCapacity());
		return Math.min(13, Math.round(13.0f * count / cap));
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return switch (tier) {
			case LEATHER -> ARGB.color(255, 198, 148, 72);
			case REINFORCED -> ARGB.color(255, 183, 114, 245);
			case NETHERITE -> ARGB.color(255, 224, 178, 78);
		};
	}

	@Override
	public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
		return Optional.of(new PotionPouchTooltipData(getContents(stack), getCapacity()));
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
		PotionPouchContents contents = getContents(stack);
		tooltip.accept(Component.translatable("tooltip.brewbound.pouch.capacity", contents.totalCount(), getCapacity()).withStyle(ChatFormatting.GRAY));
		if (contents.isEmpty()) {
			tooltip.accept(Component.translatable("tooltip.brewbound.pouch.empty").withStyle(ChatFormatting.DARK_GRAY));
		} else {
			ItemStack selected = contents.selectedStack();
			tooltip.accept(Component.translatable("tooltip.brewbound.pouch.selected", selected.getHoverName(), selected.getCount()).withStyle(ChatFormatting.GOLD));
			tooltip.accept(Component.translatable("tooltip.brewbound.pouch.controls").withStyle(ChatFormatting.DARK_GRAY));
		}
		if (stack.has(DataComponents.CUSTOM_NAME)) {
			// keeps standard formatting cleanly
		}
	}
}
