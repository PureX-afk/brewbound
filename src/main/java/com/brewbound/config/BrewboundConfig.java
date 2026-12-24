package com.brewbound.config;

import com.brewbound.BrewboundMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class BrewboundConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static BrewboundConfig instance = new BrewboundConfig();

	public int potionMaxStackSize = 16;
	public int splashThrowCooldownTicks = 15;
	public boolean pouchReturnEmptyBottle = true;
	public int pouchCapacityLeather = 32;
	public int pouchCapacityReinforced = 64;
	public int pouchCapacityNetherite = 128;
	public int freeformMaxEffects = 3;
	public int freeformTwoEffectXpLevels = 3;
	public int freeformThreeEffectXpLevels = 7;
	public int curatedComboXpLevels = 4;
	public int maxBrewablePotencyLevel = 5;
	public boolean allowPotencySurgeOvercap = true;
	public int maxResistanceLevel = 4;
	public boolean taperHighInstantPotions = true;
	public boolean selectiveSplashAllPlayersAreAllies = false;
	public double durationMultiplierLong2 = 4.5;
	public double durationMultiplierLong3 = 7.0;

	public static BrewboundConfig get() {
		return instance;
	}

	public static void setForTest(BrewboundConfig config) {
		config.clamp();
		instance = config;
	}

	public void clamp() {
		potionMaxStackSize = clampInt(potionMaxStackSize, 1, 64);
		splashThrowCooldownTicks = clampInt(splashThrowCooldownTicks, 0, 200);
		pouchCapacityLeather = clampInt(pouchCapacityLeather, 1, 512);
		pouchCapacityReinforced = clampInt(pouchCapacityReinforced, pouchCapacityLeather, 1024);
		pouchCapacityNetherite = clampInt(pouchCapacityNetherite, pouchCapacityReinforced, 2048);
		freeformMaxEffects = clampInt(freeformMaxEffects, 2, 6);
		freeformTwoEffectXpLevels = clampInt(freeformTwoEffectXpLevels, 0, 100);
		freeformThreeEffectXpLevels = clampInt(freeformThreeEffectXpLevels, 0, 100);
		curatedComboXpLevels = clampInt(curatedComboXpLevels, 0, 100);
		maxBrewablePotencyLevel = clampInt(maxBrewablePotencyLevel, 2, 6);
		maxResistanceLevel = clampInt(maxResistanceLevel, 1, 5);
		durationMultiplierLong2 = clampDouble(durationMultiplierLong2, 1.5, 20.0);
		durationMultiplierLong3 = clampDouble(durationMultiplierLong3, durationMultiplierLong2, 40.0);
	}

	private static int clampInt(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}

	private static double clampDouble(double value, double min, double max) {
		if (Double.isNaN(value) || Double.isInfinite(value)) {
			return min;
		}
		return Math.max(min, Math.min(max, value));
	}

	public static void load() {
		Path path = FabricLoader.getInstance().getConfigDir().resolve("brewbound.json");
		instance = loadFromPath(path);
	}

	public static BrewboundConfig loadFromPath(Path path) {
		BrewboundConfig config = new BrewboundConfig();
		if (Files.exists(path)) {
			try (Reader reader = Files.newBufferedReader(path)) {
				BrewboundConfig loaded = GSON.fromJson(reader, BrewboundConfig.class);
				if (loaded != null) {
					config = loaded;
				}
			} catch (Exception e) {
				BrewboundMod.LOGGER.warn("Failed to read brewbound config at {}, using defaults", path, e);
			}
		}
		config.clamp();
		saveToPath(path, config);
		return config;
	}

	public static void saveToPath(Path path, BrewboundConfig config) {
		try {
			Path parent = path.getParent();
			if (parent != null) {
				Files.createDirectories(parent);
			}
			try (Writer writer = Files.newBufferedWriter(path)) {
				GSON.toJson(config, writer);
			}
		} catch (IOException e) {
			BrewboundMod.LOGGER.warn("Failed to save brewbound config to {}", path, e);
		}
	}
}
