package com.brewbound.client;

import com.brewbound.client.mixin.MenuScreensAccessor;
import com.brewbound.client.screen.AlchemyTableScreen;
import com.brewbound.client.tooltip.PotionPouchTooltipComponent;
import com.brewbound.registry.ModMenus;
import com.brewbound.tooltip.PotionPouchTooltipData;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;

public class BrewboundClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MenuScreensAccessor.brewbound$register(ModMenus.ALCHEMY_TABLE, AlchemyTableScreen::new);
		ClientTooltipComponentCallback.EVENT.register(data -> {
			if (data instanceof PotionPouchTooltipData pouchData) {
				return new PotionPouchTooltipComponent(pouchData);
			}
			return null;
		});
		CatalystTooltipHandler.init();
	}
}
