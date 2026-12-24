package com.brewbound.network;

import com.brewbound.BrewboundMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

public record CyclePouchPayload(boolean mainHand, int delta) implements CustomPacketPayload {
	public static final Type<CyclePouchPayload> TYPE = new Type<>(BrewboundMod.id("cycle_pouch"));

	public static final StreamCodec<RegistryFriendlyByteBuf, CyclePouchPayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.BOOL, CyclePouchPayload::mainHand,
			ByteBufCodecs.VAR_INT, CyclePouchPayload::delta,
			CyclePouchPayload::new
	);

	public CyclePouchPayload(InteractionHand hand, int delta) {
		this(hand == InteractionHand.MAIN_HAND, delta);
	}

	public InteractionHand hand() {
		return mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
