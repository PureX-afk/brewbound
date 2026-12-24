package com.brewbound.mixin;

import com.brewbound.alchemy.BrewingUpgradeEngine;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {
	protected AnvilMenuMixin(MenuType<?> menuType, int containerId, Inventory inventory, ContainerLevelAccess access, ItemCombinerMenuSlotDefinition definition) {
		super(menuType, containerId, inventory, access, definition);
	}

	/**
	 * Block applying/combining enchantments onto potions in an Anvil while keeping
	 * standalone renaming (empty additional slot) working normally.
	 */
	@Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
	private void brewbound$blockPotionAnvilCombine(CallbackInfo ci) {
		ItemStack left = inputSlots.getItem(0);
		ItemStack right = inputSlots.getItem(1);
		if (BrewingUpgradeEngine.isPotionContainer(left) && !right.isEmpty()) {
			resultSlots.setItem(0, ItemStack.EMPTY);
			broadcastChanges();
			ci.cancel();
		}
	}
}
