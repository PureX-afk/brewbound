package com.brewbound.item;

import com.brewbound.config.BrewboundConfig;

public enum PouchTier {
	LEATHER,
	REINFORCED,
	NETHERITE;

	public int getCapacity() {
		BrewboundConfig cfg = BrewboundConfig.get();
		return switch (this) {
			case LEATHER -> cfg.pouchCapacityLeather;
			case REINFORCED -> cfg.pouchCapacityReinforced;
			case NETHERITE -> cfg.pouchCapacityNetherite;
		};
	}

	public boolean isFireproof() {
		return this == NETHERITE;
	}
}
