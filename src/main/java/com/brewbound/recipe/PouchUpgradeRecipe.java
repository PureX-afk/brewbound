package com.brewbound.recipe;

import com.brewbound.component.PotionPouchContents;
import com.brewbound.item.PotionPouchItem;
import com.brewbound.registry.ModDataComponents;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

/**
 * Shaped crafting recipe subclass that preserves stored potions (and custom name/color)
 * when upgrading a Leather Potion Pouch into a Reinforced Potion Pouch.
 */
public class PouchUpgradeRecipe extends ShapedRecipe {
	private final Recipe.CommonInfo commonInfoRef;
	private final CraftingRecipe.CraftingBookInfo bookInfoRef;
	private final ShapedRecipePattern patternRef;
	private final ItemStackTemplate resultRef;

	public static final MapCodec<PouchUpgradeRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Recipe.CommonInfo.MAP_CODEC.forGetter(r -> r.commonInfoRef),
			CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(r -> r.bookInfoRef),
			ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.patternRef),
			ItemStackTemplate.CODEC.fieldOf("result").forGetter(r -> r.resultRef)
	).apply(instance, PouchUpgradeRecipe::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, PouchUpgradeRecipe> STREAM_CODEC = StreamCodec.composite(
			Recipe.CommonInfo.STREAM_CODEC, r -> r.commonInfoRef,
			CraftingRecipe.CraftingBookInfo.STREAM_CODEC, r -> r.bookInfoRef,
			ShapedRecipePattern.STREAM_CODEC, r -> r.patternRef,
			ItemStackTemplate.STREAM_CODEC, r -> r.resultRef,
			PouchUpgradeRecipe::new
	);

	public static final RecipeSerializer<PouchUpgradeRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	public PouchUpgradeRecipe(
			Recipe.CommonInfo commonInfo,
			CraftingRecipe.CraftingBookInfo bookInfo,
			ShapedRecipePattern pattern,
			ItemStackTemplate result
	) {
		super(commonInfo, bookInfo, pattern, result);
		this.commonInfoRef = commonInfo;
		this.bookInfoRef = bookInfo;
		this.patternRef = pattern;
		this.resultRef = result;
	}

	@Override
	public ItemStack assemble(CraftingInput input) {
		ItemStack output = super.assemble(input);
		for (int i = 0; i < input.size(); i++) {
			ItemStack candidate = input.getItem(i);
			if (candidate.getItem() instanceof PotionPouchItem) {
				PotionPouchContents contents = candidate.get(ModDataComponents.POTION_POUCH_CONTENTS);
				if (contents != null && !contents.isEmpty()) {
					output.set(ModDataComponents.POTION_POUCH_CONTENTS, contents);
				}
				if (candidate.has(DataComponents.CUSTOM_NAME)) {
					output.set(DataComponents.CUSTOM_NAME, candidate.get(DataComponents.CUSTOM_NAME).copy());
				}
				DyedItemColor dyed = candidate.get(DataComponents.DYED_COLOR);
				if (dyed != null && output.has(DataComponents.DYED_COLOR)) {
					output.set(DataComponents.DYED_COLOR, dyed);
				}
				break;
			}
		}
		return output;
	}

	@Override
	@SuppressWarnings("unchecked")
	public RecipeSerializer<ShapedRecipe> getSerializer() {
		return (RecipeSerializer<ShapedRecipe>) (RecipeSerializer<?>) SERIALIZER;
	}
}
