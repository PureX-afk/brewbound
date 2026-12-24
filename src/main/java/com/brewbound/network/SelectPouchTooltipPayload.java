package com.brewbound.network;

import com.brewbound.BrewboundMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SelectPouchTooltipPayload(int containerId, int slotIndex, int delta) implements CustomPacketPayload {
	public static final Type<SelectPouchTooltipPayload> TYPE = new Type<>(BrewboundMod.id("select_pouch_tooltip"));

	public static final StreamCodec<RegistryFriendlyByteBuf, SelectPouchTooltipPayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, SelectPouchTooltipPayload::containerId,
			ByteBufCodecs.VAR_INT, SelectPouchTooltipPayload::slotIndex,
			ByteBufCodecs.VAR_INT, SelectPouchTooltipPayload::delta,
			SelectPouchTooltipPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
