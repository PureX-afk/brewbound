package com.brewbound.recipe;

import com.brewbound.alchemy.BrewingUpgradeEngine;
import com.brewbound.alchemy.CuratedBrewCatalog;
import com.brewbound.component.BrewMetadata;
import com.brewbound.registry.ModDataComponents;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Custom data-driven recipe type ({@code brewbound:alchemy_mixing}) for curated Alchemy Table brews.
 */
public record AlchemyComboRecipe(
		String brewId,
		String effectA,
		String effectB,
		Ingredient catalyst,
		int color,
		List<OutputEffect> outputs
) implements Recipe<RecipeInput> {
	public record OutputEffect(String effectId, int duration, int amplifier) {
		public static final Codec<OutputEffect> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.STRING.fieldOf("id").forGetter(OutputEffect::effectId),
				Codec.INT.fieldOf("duration").forGetter(OutputEffect::duration),
				Codec.INT.optionalFieldOf("amplifier", 0).forGetter(OutputEffect::amplifier)
		).apply(instance, OutputEffect::new));

		public static final StreamCodec<RegistryFriendlyByteBuf, OutputEffect> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, OutputEffect::effectId,
				ByteBufCodecs.VAR_INT, OutputEffect::duration,
				ByteBufCodecs.VAR_INT, OutputEffect::amplifier,
				OutputEffect::new
		);
	}

	public static final MapCodec<AlchemyComboRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Codec.STRING.fieldOf("brew_id").forGetter(AlchemyComboRecipe::brewId),
			Codec.STRING.fieldOf("effect_a").forGetter(AlchemyComboRecipe::effectA),
			Codec.STRING.fieldOf("effect_b").forGetter(AlchemyComboRecipe::effectB),
			Ingredient.CODEC.fieldOf("catalyst").forGetter(AlchemyComboRecipe::catalyst),
			Codec.INT.fieldOf("color").forGetter(AlchemyComboRecipe::color),
			OutputEffect.CODEC.listOf().fieldOf("outputs").forGetter(AlchemyComboRecipe::outputs)
	).apply(instance, AlchemyComboRecipe::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, AlchemyComboRecipe> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, AlchemyComboRecipe::brewId,
			ByteBufCodecs.STRING_UTF8, AlchemyComboRecipe::effectA,
			ByteBufCodecs.STRING_UTF8, AlchemyComboRecipe::effectB,
			Ingredient.CONTENTS_STREAM_CODEC, AlchemyComboRecipe::catalyst,
			ByteBufCodecs.VAR_INT, AlchemyComboRecipe::color,
			OutputEffect.STREAM_CODEC.apply(ByteBufCodecs.list()), AlchemyComboRecipe::outputs,
			AlchemyComboRecipe::new
	);

	public static final RecipeSerializer<AlchemyComboRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	public boolean matchesEffects(Set<String> presentEffects, ItemStack catalystStack) {
		return catalyst.test(catalystStack) && presentEffects.contains(effectA) && presentEffects.contains(effectB);
	}

	public ItemStack createOutput(Item form) {
		List<MobEffectInstance> instances = new ArrayList<>();
		for (OutputEffect out : outputs) {
			Optional<Holder<MobEffect>> holder = CuratedBrewCatalog.resolveEffect(out.effectId());
			if (holder.isEmpty()) {
				return ItemStack.EMPTY;
			}
			instances.add(new MobEffectInstance(holder.get(), out.duration(), out.amplifier()));
		}
		ItemStack stack = new ItemStack(form);
		stack.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.of(color), instances, Optional.empty()));
		stack.set(ModDataComponents.BREW_META, new BrewMetadata(1, 0, Optional.of(brewId), true));
		stack.set(DataComponents.ITEM_NAME, BrewingUpgradeEngine.formatBrewName(form, Component.translatable("brewbound.brew." + brewId)));
		return stack;
	}

	@Override
	public boolean matches(RecipeInput input, Level level) {
		return false;
	}

	@Override
	public ItemStack assemble(RecipeInput input) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean isSpecial() {
		return true;
	}

	@Override
	public boolean showNotification() {
		return false;
	}

	@Override
	public String group() {
		return "brewbound_alchemy";
	}

	@Override
	public RecipeSerializer<? extends Recipe<RecipeInput>> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public RecipeType<? extends Recipe<RecipeInput>> getType() {
		return ModRecipes.ALCHEMY_MIXING_TYPE;
	}

	@Override
	public PlacementInfo placementInfo() {
		return PlacementInfo.NOT_PLACEABLE;
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return ModRecipes.ALCHEMY_BOOK_CATEGORY;
	}
}
