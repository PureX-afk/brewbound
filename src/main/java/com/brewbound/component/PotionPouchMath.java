package com.brewbound.component;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure JVM storage logic mirroring {@link PotionPouchContents} without touching Minecraft ItemStack,
 * so pouch math (capacity caps, 16-stack splitting, selection wrap-around) can be unit-tested cleanly.
 */
public final class PotionPouchMath {
	public record Entry(String key, int count, int maxStack) {
	}

	public record State(List<Entry> entries, int selectedIndex) {
		public State {
			entries = List.copyOf(entries);
			selectedIndex = entries.isEmpty() ? 0 : Math.floorMod(selectedIndex, entries.size());
		}

		public int totalCount() {
			int sum = 0;
			for (Entry e : entries) {
				sum += e.count();
			}
			return sum;
		}
	}

	public record InsertOutcome(State state, int inserted) {
	}

	public record ExtractOutcome(State state, String key, int count) {
	}

	private PotionPouchMath() {
	}

	public static State cycle(State state, int delta) {
		if (state.entries().isEmpty()) {
			return state;
		}
		return new State(state.entries(), Math.floorMod(state.selectedIndex() + delta, state.entries().size()));
	}

	public static InsertOutcome insert(State state, String key, int count, int itemMaxStack, boolean allowed, int capacity) {
		if (!allowed || count <= 0) {
			return new InsertOutcome(state, 0);
		}
		int available = Math.max(0, capacity - state.totalCount());
		int toInsert = Math.min(count, available);
		if (toInsert <= 0) {
			return new InsertOutcome(state, 0);
		}
		int maxStack = Math.max(1, itemMaxStack);
		List<Entry> list = new ArrayList<>(state.entries());
		int remaining = toInsert;
		for (int i = 0; i < list.size() && remaining > 0; i++) {
			Entry existing = list.get(i);
			if (existing.key().equals(key) && existing.count() < maxStack) {
				int add = Math.min(remaining, maxStack - existing.count());
				list.set(i, new Entry(existing.key(), existing.count() + add, maxStack));
				remaining -= add;
			}
		}
		while (remaining > 0) {
			int chunk = Math.min(remaining, maxStack);
			list.add(new Entry(key, chunk, maxStack));
			remaining -= chunk;
		}
		return new InsertOutcome(new State(list, state.selectedIndex()), toInsert);
	}

	public static ExtractOutcome extractOne(State state) {
		if (state.entries().isEmpty()) {
			return new ExtractOutcome(state, null, 0);
		}
		List<Entry> list = new ArrayList<>(state.entries());
		Entry selected = list.get(state.selectedIndex());
		if (selected.count() <= 1) {
			list.remove(state.selectedIndex());
		} else {
			list.set(state.selectedIndex(), new Entry(selected.key(), selected.count() - 1, selected.maxStack()));
		}
		int nextIdx = list.isEmpty() ? 0 : Math.min(state.selectedIndex(), list.size() - 1);
		return new ExtractOutcome(new State(list, nextIdx), selected.key(), 1);
	}
}
