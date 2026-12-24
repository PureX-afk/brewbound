package com.brewbound.registry;

import com.brewbound.BrewboundMod;
import com.brewbound.block.AlchemyTableBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {
	public static final ResourceKey<Block> ALCHEMY_TABLE_KEY = ResourceKey.create(Registries.BLOCK, BrewboundMod.id("alchemy_table"));

	public static final Block ALCHEMY_TABLE = Registry.register(
			BuiltInRegistries.BLOCK,
			ALCHEMY_TABLE_KEY,
			new AlchemyTableBlock(BlockBehaviour.Properties.of()
					.setId(ALCHEMY_TABLE_KEY)
					.mapColor(MapColor.WOOD)
					.strength(2.5f, 3.5f)
					.sound(SoundType.WOOD))
	);

	private ModBlocks() {
	}

	public static void init() {
		// Triggers static registration.
	}
}
