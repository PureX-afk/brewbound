package com.brewbound.alchemy;

import com.brewbound.BrewboundMod;
import com.brewbound.component.BrewMetadata;
import com.brewbound.effect.ModEffects;
import com.brewbound.registry.ModDataComponents;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Authoritative catalog of the 10 curated Brewbound potion combinations.
 * Used both for Alchemy Table matching/display and Creative Tab population.
 */
public final class CuratedBrewCatalog {
	public record EffectEntry(Holder<MobEffect> effect, int durationTicks, int amplifier) {
	}

	public record CuratedBrewDef(
			String id,
			String effectAId,
			String effectBId,
			Item catalyst,
			int color,
			List<EffectEntry> outputs
	) {
		public String translationKey() {
			return "brewbound.brew." + id;
		}

		public boolean matchesInputs(Set<String> presentEffects, ItemStack catalystStack) {
			if (!catalystStack.is(catalyst)) {
				return false;
			}
			return presentEffects.contains(effectAId) && presentEffects.contains(effectBId);
		}

		public ItemStack createStack(Item form) {
			List<MobEffectInstance> effects = new ArrayList<>();
			for (EffectEntry entry : outputs) {
				effects.add(new MobEffectInstance(entry.effect(), entry.durationTicks(), entry.amplifier()));
			}
			ItemStack stack = new ItemStack(form);
			stack.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.of(color), effects, Optional.empty()));
			stack.set(ModDataComponents.BREW_META, new BrewMetadata(1, 0, Optional.of(id), true));
			stack.set(DataComponents.ITEM_NAME, BrewingUpgradeEngine.formatBrewName(form, Component.translatable(translationKey())));
			return stack;
		}
	}

	private static List<CuratedBrewDef> all;

	private CuratedBrewCatalog() {
	}

	public static List<CuratedBrewDef> all() {
		if (all == null) {
			all = List.of(
					new CuratedBrewDef(
							"berserkers_brew",
							"minecraft:strength",
							"minecraft:speed",
							Items.BLAZE_ROD,
							0xC83228,
							List.of(
									new EffectEntry(MobEffects.STRENGTH, 2400, 0),
									new EffectEntry(MobEffects.HASTE, 2400, 0),
									new EffectEntry(ModEffects.LIFESTEAL, 1800, 0)
							)
					),
					new CuratedBrewDef(
							"phoenix_draught",
							"minecraft:fire_resistance",
							"minecraft:regeneration",
							Items.GOLDEN_APPLE,
							0xFF8C2A,
							List.of(
									new EffectEntry(MobEffects.FIRE_RESISTANCE, 3600, 0),
									new EffectEntry(MobEffects.REGENERATION, 1200, 0),
									new EffectEntry(MobEffects.ABSORPTION, 2400, 1)
							)
					),
					new CuratedBrewDef(
							"phantom_tonic",
							"minecraft:invisibility",
							"minecraft:slow_falling",
							Items.PHANTOM_MEMBRANE,
							0x6B74B5,
							List.of(
									new EffectEntry(MobEffects.INVISIBILITY, 3600, 0),
									new EffectEntry(MobEffects.SLOW_FALLING, 2400, 0),
									new EffectEntry(MobEffects.NIGHT_VISION, 3600, 0)
							)
					),
					new CuratedBrewDef(
							"tidecallers_elixir",
							"minecraft:water_breathing",
							"minecraft:speed",
							Items.PRISMARINE_CRYSTALS,
							0x28B8C8,
							List.of(
									new EffectEntry(MobEffects.WATER_BREATHING, 4800, 0),
									new EffectEntry(MobEffects.DOLPHINS_GRACE, 2400, 0),
									new EffectEntry(MobEffects.NIGHT_VISION, 4800, 0)
							)
					),
					new CuratedBrewDef(
							"frostbite_flask",
							"minecraft:slowness",
							"minecraft:weakness",
							Items.PACKED_ICE,
							0x6BD4FF,
							List.of(
									new EffectEntry(MobEffects.SLOWNESS, 1200, 1),
									new EffectEntry(ModEffects.FROST_AURA, 600, 0)
							)
					),
					new CuratedBrewDef(
							"panacea",
							"minecraft:regeneration",
							"minecraft:instant_health",
							Items.GHAST_TEAR,
							0xF5E6A8,
							List.of(
									new EffectEntry(MobEffects.INSTANT_HEALTH, 1, 1),
									new EffectEntry(ModEffects.CLEANSING, 600, 0)
							)
					),
					new CuratedBrewDef(
							"titans_draught",
							"minecraft:resistance",
							"minecraft:strength",
							Items.OBSIDIAN,
							0x5E4B7A,
							List.of(
									new EffectEntry(MobEffects.RESISTANCE, 1800, 0),
									new EffectEntry(MobEffects.ABSORPTION, 2400, 1),
									new EffectEntry(MobEffects.STRENGTH, 1800, 0)
							)
					),
					new CuratedBrewDef(
							"feast_elixir",
							"minecraft:regeneration",
							"minecraft:speed",
							Items.GOLDEN_CARROT,
							0xE6B84C,
							List.of(
									new EffectEntry(MobEffects.SATURATION, 40, 0),
									new EffectEntry(MobEffects.HASTE, 3600, 0),
									new EffectEntry(MobEffects.SPEED, 3600, 0)
							)
					),
					new CuratedBrewDef(
							"wardens_ichor",
							"minecraft:night_vision",
							"minecraft:strength",
							Items.ECHO_SHARD,
							0x16808A,
							List.of(
									new EffectEntry(MobEffects.STRENGTH, 2400, 0),
									new EffectEntry(ModEffects.TRUE_SIGHT, 2400, 0)
							)
					),
					new CuratedBrewDef(
							"volatile_venom",
							"minecraft:poison",
							"minecraft:instant_damage",
							Items.MAGMA_CREAM,
							0x78C832,
							List.of(
									new EffectEntry(MobEffects.POISON, 600, 0),
									new EffectEntry(ModEffects.CORROSION, 900, 0)
							)
					)
			);
		}
		return all;
	}

	public static Optional<Holder<MobEffect>> resolveEffect(String id) {
		Identifier ident = Identifier.tryParse(id);
		if (ident == null) {
			return Optional.empty();
		}
		return BuiltInRegistries.MOB_EFFECT.get(ident).map(h -> h);
	}

	public static Optional<CuratedBrewDef> byId(String id) {
		for (CuratedBrewDef def : all()) {
			if (def.id().equals(id)) {
				return Optional.of(def);
			}
		}
		return Optional.empty();
	}

	public static Identifier catalystIconId(Item item) {
		return BuiltInRegistries.ITEM.getKey(item);
	}

	public static ItemStack effectPreviewPotion(String effectId) {
		Optional<Holder<MobEffect>> holder = resolveEffect(effectId);
		ItemStack stack = new ItemStack(Items.POTION);
		if (holder.isPresent()) {
			int color = holder.get().value().getColor();
			stack.set(DataComponents.POTION_CONTENTS, new PotionContents(
					Optional.empty(),
					Optional.of(color),
					List.of(new MobEffectInstance(holder.get(), 1200, 0)),
					Optional.empty()
			));
		} else {
			BrewboundMod.LOGGER.warn("Unknown preview effect id: {}", effectId);
		}
		return stack;
	}
}
