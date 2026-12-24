package com.brewbound.mixin;

import com.brewbound.alchemy.BrewingUpgradeEngine;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin extends AbstractContainerMenu {
	@Shadow
	@Final
	private Container enchantSlots;

	protected EnchantmentMenuMixin(MenuType<?> menuType, int containerId) {
		super(menuType, containerId);
	}

	@Inject(method = "clickMenuButton", at = @At("HEAD"), cancellable = true)
	private void brewbound$rejectStackedPotionEnchant(Player player, int id, CallbackInfoReturnable<Boolean> cir) {
		ItemStack target = enchantSlots.getItem(0);
		if (BrewingUpgradeEngine.isPotionContainer(target) && target.getCount() > 1) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
	private void brewbound$shiftClickSinglePotion(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
		if (index < 2 || index >= slots.size()) {
			return;
		}
		Slot sourceSlot = slots.get(index);
		if (!sourceSlot.hasItem()) {
			return;
		}
		ItemStack source = sourceSlot.getItem();
		if (!BrewingUpgradeEngine.isPotionContainer(source) || source.getCount() <= 1) {
			return;
		}
		Slot targetSlot = slots.get(0);
		if (targetSlot.hasItem() || !targetSlot.mayPlace(source)) {
			return;
		}
		ItemStack original = source.copy();
		targetSlot.setByPlayer(source.split(1));
		targetSlot.setChanged();
		if (source.isEmpty()) {
			sourceSlot.setByPlayer(ItemStack.EMPTY);
		} else {
			sourceSlot.setChanged();
		}
		broadcastChanges();
		cir.setReturnValue(original);
	}
}
