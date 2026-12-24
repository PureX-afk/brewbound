package com.brewbound;

import com.brewbound.component.PotionPouchMath;
import com.brewbound.component.PotionPouchMath.State;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PotionPouchMathTest {
	@Test
	void respectsCapacitiesAndSplitsStacksToMax16() {
		State empty = new State(List.of(), 0);
		// Insert 40 healing potions into leather pouch (cap 32) -> accepts 32 split as [16, 16]
		var res = PotionPouchMath.insert(empty, "heal", 40, 16, true, 32);
		assertEquals(32, res.inserted());
		assertEquals(32, res.state().totalCount());
		assertEquals(2, res.state().entries().size());
		assertEquals(16, res.state().entries().get(0).count());
		assertEquals(16, res.state().entries().get(1).count());

		// Full pouch rejects more
		var full = PotionPouchMath.insert(res.state(), "speed", 4, 16, true, 32);
		assertEquals(0, full.inserted());

		// Netherite cap 128 accepts remainder
		var netherite = PotionPouchMath.insert(res.state(), "speed", 50, 16, true, 128);
		assertEquals(50, netherite.inserted());
		assertEquals(82, netherite.state().totalCount());
	}

	@Test
	void rejectsNonPotionsAndCyclesWrapAround() {
		State empty = new State(List.of(), 0);
		assertEquals(0, PotionPouchMath.insert(empty, "diamond", 10, 64, false, 32).inserted());
		assertEquals(0, PotionPouchMath.insert(empty, "pouch", 1, 1, false, 32).inserted());

		State s = PotionPouchMath.insert(empty, "a", 1, 16, true, 32).state();
		s = PotionPouchMath.insert(s, "b", 1, 16, true, 32).state();
		s = PotionPouchMath.insert(s, "c", 1, 16, true, 32).state();
		assertEquals(0, s.selectedIndex());
		s = PotionPouchMath.cycle(s, -1);
		assertEquals(2, s.selectedIndex());
		s = PotionPouchMath.cycle(s, 1);
		assertEquals(0, s.selectedIndex());

		var out = PotionPouchMath.extractOne(s);
		assertEquals("a", out.key());
		assertEquals(1, out.count());
		assertEquals(2, out.state().totalCount());
		assertEquals("b", out.state().entries().get(out.state().selectedIndex()).key());
	}
}
