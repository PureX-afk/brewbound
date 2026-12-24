package com.brewbound.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure immutable storage component for Brewbound Potion Pouches.
 * Holds only potion items (Drinkable, Splash, Lingering), split into stacks
 * bounded by each item's max stack size, with total count capped by pouch tier capacity.
 */
public record PotionPouchContents(List<ItemStackTemplate> items, int selectedIndex) {
	public static final PotionPouchContents EMPTY = new PotionPouchContents(List.of(), 0);

	public static final Codec<PotionPouchContents> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			ItemStackTemplate.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(PotionPouchContents::items),
			Codec.INT.optionalFieldOf("selected_index", 0).forGetter(PotionPouchContents::selectedIndex)
	).apply(instance, PotionPouchContents::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, PotionPouchContents> STREAM_CODEC = StreamCodec.composite(
			ItemStackTemplate.STREAM_CODEC.apply(ByteBufCodecs.list()), PotionPouchContents::items,
			ByteBufCodecs.VAR_INT, PotionPouchContents::selectedIndex,
			PotionPouchContents::new
	);

	public PotionPouchContents {
		items = List.copyOf(items);
		if (items.isEmpty()) {
			selectedIndex = 0;
		} else {
			selectedIndex = Math.floorMod(selectedIndex, items.size());
		}
	}

	public boolean isEmpty() {
		return items.isEmpty();
	}

	public int totalCount() {
		int sum = 0;
		for (ItemStackTemplate template : items) {
			sum += Math.max(0, template.count());
		}
		return sum;
	}

	public ItemStack selectedStack() {
		if (items.isEmpty()) {
			return ItemStack.EMPTY;
		}
		return items.get(selectedIndex).create();
	}

	public PotionPouchContents withSelectedIndex(int index) {
		if (items.isEmpty()) {
			return EMPTY;
		}
		return new PotionPouchContents(items, Math.floorMod(index, items.size()));
	}

	public PotionPouchContents cycleSelection(int delta) {
		if (items.isEmpty()) {
			return EMPTY;
		}
		int next = Math.floorMod(selectedIndex + delta, items.size());
		return new PotionPouchContents(items, next);
	}

	public static boolean isAllowedPotion(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION);
	}

	/**
	 * Attempts to insert as many potions from {@code incoming} as fit within {@code maxCapacity}.
	 * Returns the updated contents and the number of items actually inserted.
	 */
	public InsertResult insert(ItemStack incoming, int maxCapacity) {
		if (!isAllowedPotion(incoming)) {
			return new InsertResult(this, 0);
		}
		int available = Math.max(0, maxCapacity - totalCount());
		int toInsert = Math.min(incoming.getCount(), available);
		if (toInsert <= 0) {
			return new InsertResult(this, 0);
		}

		int maxStack = Math.max(1, incoming.getMaxStackSize());
		List<ItemStackTemplate> mutable = new ArrayList<>(items);
		int remaining = toInsert;
		int newSelected = selectedIndex;

		// Merge into existing matching partial stacks first.
		for (int i = 0; i < mutable.size() && remaining > 0; i++) {
			ItemStack existing = mutable.get(i).create();
			if (ItemStack.isSameItemSameComponents(existing, incoming) && existing.getCount() < maxStack) {
				int add = Math.min(remaining, maxStack - existing.getCount());
				mutable.set(i, ItemStackTemplate.fromNonEmptyStack(existing.copyWithCount(existing.getCount() + add)));
				remaining -= add;
			}
		}

		// Split any remainder into standard-sized stacks.
		while (remaining > 0) {
			int chunk = Math.min(remaining, maxStack);
			ItemStack copy = incoming.copyWithCount(chunk);
			mutable.add(ItemStackTemplate.fromNonEmptyStack(copy));
			if (items.isEmpty()) {
				newSelected = 0;
			}
			remaining -= chunk;
		}

		return new InsertResult(new PotionPouchContents(mutable, newSelected), toInsert);
	}

	/**
	 * Removes 1 potion from the currently selected entry.
	 */
	public ExtractResult extractSelectedOne() {
		if (items.isEmpty()) {
			return new ExtractResult(EMPTY, ItemStack.EMPTY);
		}
		List<ItemStackTemplate> mutable = new ArrayList<>(items);
		ItemStack selected = mutable.get(selectedIndex).create();
		ItemStack taken = selected.copyWithCount(1);
		if (selected.getCount() <= 1) {
			mutable.remove(selectedIndex);
		} else {
			mutable.set(selectedIndex, ItemStackTemplate.fromNonEmptyStack(selected.copyWithCount(selected.getCount() - 1)));
		}
		int nextIdx = mutable.isEmpty() ? 0 : Math.min(selectedIndex, mutable.size() - 1);
		return new ExtractResult(new PotionPouchContents(mutable, nextIdx), taken);
	}

	/**
	 * Removes the entire currently selected stack entry.
	 */
	public ExtractResult extractSelectedStack() {
		if (items.isEmpty()) {
			return new ExtractResult(EMPTY, ItemStack.EMPTY);
		}
		List<ItemStackTemplate> mutable = new ArrayList<>(items);
		ItemStack taken = mutable.remove(selectedIndex).create();
		int nextIdx = mutable.isEmpty() ? 0 : Math.min(selectedIndex, mutable.size() - 1);
		return new ExtractResult(new PotionPouchContents(mutable, nextIdx), taken);
	}

	public record InsertResult(PotionPouchContents contents, int insertedCount) {
	}

	public record ExtractResult(PotionPouchContents contents, ItemStack extracted) {
	}
}
