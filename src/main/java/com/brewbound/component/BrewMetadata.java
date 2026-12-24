package com.brewbound.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;

/**
 * Tracks Brewbound upgrade and combination metadata on a potion stack.
 * Stored as a data component so identically upgraded/combined potions still stack cleanly.
 */
public record BrewMetadata(int potencyTier, int durationTier, Optional<String> curatedId, boolean combined) {
	public static final BrewMetadata DEFAULT = new BrewMetadata(1, 0, Optional.empty(), false);

	public static final Codec<BrewMetadata> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.optionalFieldOf("potency_tier", 1).forGetter(BrewMetadata::potencyTier),
			Codec.INT.optionalFieldOf("duration_tier", 0).forGetter(BrewMetadata::durationTier),
			Codec.STRING.optionalFieldOf("curated_id").forGetter(BrewMetadata::curatedId),
			Codec.BOOL.optionalFieldOf("combined", false).forGetter(BrewMetadata::combined)
	).apply(instance, BrewMetadata::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, BrewMetadata> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, BrewMetadata::potencyTier,
			ByteBufCodecs.VAR_INT, BrewMetadata::durationTier,
			ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), BrewMetadata::curatedId,
			ByteBufCodecs.BOOL, BrewMetadata::combined,
			BrewMetadata::new
	);

	public BrewMetadata withPotencyTier(int newPotencyTier) {
		return new BrewMetadata(newPotencyTier, durationTier, curatedId, combined);
	}

	public BrewMetadata withDurationTier(int newDurationTier) {
		return new BrewMetadata(potencyTier, newDurationTier, curatedId, combined);
	}

	public BrewMetadata withCombined(boolean newCombined) {
		return new BrewMetadata(potencyTier, durationTier, curatedId, newCombined);
	}

	public BrewMetadata withCuratedId(String id) {
		return new BrewMetadata(potencyTier, durationTier, Optional.ofNullable(id), true);
	}

	public boolean isDefault() {
		return potencyTier == 1 && durationTier == 0 && curatedId.isEmpty() && !combined;
	}
}
