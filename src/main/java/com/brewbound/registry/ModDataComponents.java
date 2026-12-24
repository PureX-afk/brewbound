package com.brewbound.registry;

import com.brewbound.BrewboundMod;
import com.brewbound.component.BrewMetadata;
import com.brewbound.component.PotionPouchContents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.function.UnaryOperator;

public final class ModDataComponents {
	public static final DataComponentType<BrewMetadata> BREW_META = register(
			"brew_meta",
			builder -> builder.persistent(BrewMetadata.CODEC).networkSynchronized(BrewMetadata.STREAM_CODEC)
	);

	public static final DataComponentType<PotionPouchContents> POTION_POUCH_CONTENTS = register(
			"potion_pouch_contents",
			builder -> builder.persistent(PotionPouchContents.CODEC).networkSynchronized(PotionPouchContents.STREAM_CODEC)
	);

	private ModDataComponents() {
	}

	private static <T> DataComponentType<T> register(String name, UnaryOperator<DataComponentType.Builder<T>> operator) {
		return Registry.register(
				BuiltInRegistries.DATA_COMPONENT_TYPE,
				BrewboundMod.id(name),
				operator.apply(DataComponentType.builder()).build()
		);
	}

	public static void init() {
		// Triggers static registration.
	}
}
