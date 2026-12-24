package com.brewbound.client.mixin;

import com.brewbound.item.PotionPouchItem;
import com.brewbound.network.SelectPouchTooltipPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> {
	@Shadow
	protected Slot hoveredSlot;

	@Shadow
	@Final
	protected T menu;

	@Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
	private void brewbound$scrollSelectPouch(double mouseX, double mouseY, double xOffset, double yOffset, CallbackInfoReturnable<Boolean> cir) {
		if (yOffset == 0.0 || this.hoveredSlot == null || !this.hoveredSlot.hasItem()) {
			return;
		}
		if (!(this.hoveredSlot.getItem().getItem() instanceof PotionPouchItem)) {
			return;
		}
		if (PotionPouchItem.getContents(this.hoveredSlot.getItem()).isEmpty()) {
			return;
		}
		int delta = yOffset > 0 ? -1 : 1;
		ClientPlayNetworking.send(new SelectPouchTooltipPayload(this.menu.containerId, this.hoveredSlot.index, delta));
		cir.setReturnValue(true);
	}
}
