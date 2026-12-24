package com.brewbound.mixin;

import com.brewbound.alchemy.BrewingUpgradeEngine;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BrewingStandMenu.class)
public abstract class BrewingStandMenuMixin extends AbstractContainerMenu {
	protected BrewingStandMenuMixin(MenuType<?> menuType, int containerId) {
		super(menuType, containerId);
	}

	/**
	 * When shift-clicking a stack of potions from player inventory (slots >= 5),
	 * distribute 1 bottle into each empty brewing slot (0..2) without losing or over-stacking items.
	 */
	@Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
	private void brewbound$distributePotionStack(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
		if (index < 5 || index >= slots.size()) {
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

		ItemStack original = source.copy();
		boolean movedAny = false;
		for (int targetIndex = 0; targetIndex < 3 && !source.isEmpty(); targetIndex++) {
			Slot targetSlot = slots.get(targetIndex);
			if (!targetSlot.hasItem() && targetSlot.mayPlace(source)) {
				targetSlot.setByPlayer(source.split(1));
				targetSlot.setChanged();
				movedAny = true;
			}
		}

		if (movedAny) {
			if (source.isEmpty()) {
				sourceSlot.setByPlayer(ItemStack.EMPTY);
			} else {
				sourceSlot.setChanged();
			}
			broadcastChanges();
			cir.setReturnValue(original);
		} else {
			// If all 3 bottle slots are full, avoid moving a stack of potions into hotbar/inv incorrectly.
			cir.setReturnValue(ItemStack.EMPTY);
		}
	}
}
