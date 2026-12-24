package com.brewbound;

import com.brewbound.config.BrewboundConfig;
import com.brewbound.effect.ModEffects;
import com.brewbound.network.ModNetworking;
import com.brewbound.recipe.ModRecipes;
import com.brewbound.registry.ModBlocks;
import com.brewbound.registry.ModCreativeTabs;
import com.brewbound.registry.ModDataComponents;
import com.brewbound.registry.ModItems;
import com.brewbound.registry.ModMenus;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class BrewboundMod implements ModInitializer {
	public static final String MOD_ID = "brewbound";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		BrewboundConfig.load();
		ModDataComponents.init();
		ModEffects.init();
		ModBlocks.init();
		ModItems.init();
		ModMenus.init();
		ModRecipes.init();
		ModCreativeTabs.init();
		ModNetworking.init();

		DefaultItemComponentEvents.MODIFY.register(context -> {
			int stackSize = BrewboundConfig.get().potionMaxStackSize;
			context.modify(
					List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION),
					(builder, item) -> {
						builder.set(DataComponents.MAX_STACK_SIZE, stackSize);
						builder.set(DataComponents.ENCHANTABLE, new Enchantable(15));
					}
			);
		});

		LOGGER.info("Brewbound initialized (maxStack={}, cooldown={}t)",
				BrewboundConfig.get().potionMaxStackSize,
				BrewboundConfig.get().splashThrowCooldownTicks);
	}
}
