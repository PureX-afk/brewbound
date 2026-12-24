package com.brewbound.client.mixin;

import com.brewbound.item.PotionPouchItem;
import com.brewbound.network.CyclePouchPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
	private void brewbound$cycleHeldPouch(long window, double xOffset, double yOffset, CallbackInfo ci) {
		if (yOffset == 0.0) {
			return;
		}
		if (window != this.minecraft.getWindow().handle()) {
			return;
		}
		if (this.minecraft.getOverlay() != null || this.minecraft.screen != null || this.minecraft.player == null) {
			return;
		}
		if (!this.minecraft.player.isShiftKeyDown()) {
			return;
		}
		InteractionHand hand = null;
		if (this.minecraft.player.getMainHandItem().getItem() instanceof PotionPouchItem) {
			hand = InteractionHand.MAIN_HAND;
		} else if (this.minecraft.player.getOffhandItem().getItem() instanceof PotionPouchItem) {
			hand = InteractionHand.OFF_HAND;
		}
		if (hand == null) {
			return;
		}
		int delta = yOffset > 0 ? -1 : 1;
		ClientPlayNetworking.send(new CyclePouchPayload(hand, delta));
		ci.cancel();
	}
}
