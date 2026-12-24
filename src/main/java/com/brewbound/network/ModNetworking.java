package com.brewbound.network;

import com.brewbound.component.PotionPouchContents;
import com.brewbound.item.PotionPouchItem;
import com.brewbound.registry.ModDataComponents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class ModNetworking {
	private ModNetworking() {
	}

	public static void init() {
		PayloadTypeRegistry.serverboundPlay().register(CyclePouchPayload.TYPE, CyclePouchPayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(SelectPouchTooltipPayload.TYPE, SelectPouchTooltipPayload.STREAM_CODEC);

		ServerPlayNetworking.registerGlobalReceiver(CyclePouchPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			context.server().execute(() -> handleCyclePouch(player, payload));
		});

		ServerPlayNetworking.registerGlobalReceiver(SelectPouchTooltipPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			context.server().execute(() -> handleSelectTooltip(player, payload));
		});
	}

	private static void handleCyclePouch(ServerPlayer player, CyclePouchPayload payload) {
		ItemStack stack = player.getItemInHand(payload.hand());
		if (!(stack.getItem() instanceof PotionPouchItem)) {
			return;
		}
		int step = Integer.signum(payload.delta());
		if (step == 0) {
			return;
		}
		PotionPouchContents contents = stack.getOrDefault(ModDataComponents.POTION_POUCH_CONTENTS, PotionPouchContents.EMPTY);
		if (contents.isEmpty()) {
			player.sendOverlayMessage(Component.translatable("message.brewbound.pouch.empty"));
			return;
		}
		PotionPouchContents updated = contents.cycleSelection(step);
		stack.set(ModDataComponents.POTION_POUCH_CONTENTS, updated);
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BUNDLE_INSERT, SoundSource.PLAYERS, 0.45f, 1.25f);
		ItemStack selected = updated.selectedStack();
		if (!selected.isEmpty()) {
			player.sendOverlayMessage(Component.translatable("message.brewbound.pouch.selected", selected.getHoverName(), selected.getCount()));
		}
	}

	private static void handleSelectTooltip(ServerPlayer player, SelectPouchTooltipPayload payload) {
		if (player.containerMenu.containerId != payload.containerId()) {
			return;
		}
		int slotIndex = payload.slotIndex();
		if (slotIndex < 0 || slotIndex >= player.containerMenu.slots.size()) {
			return;
		}
		Slot slot = player.containerMenu.getSlot(slotIndex);
		ItemStack stack = slot.getItem();
		if (!(stack.getItem() instanceof PotionPouchItem)) {
			return;
		}
		int step = Integer.signum(payload.delta());
		if (step == 0) {
			return;
		}
		PotionPouchContents contents = stack.getOrDefault(ModDataComponents.POTION_POUCH_CONTENTS, PotionPouchContents.EMPTY);
		if (contents.isEmpty()) {
			return;
		}
		stack.set(ModDataComponents.POTION_POUCH_CONTENTS, contents.cycleSelection(step));
		slot.setChanged();
	}
}
