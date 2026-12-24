package com.brewbound.menu;

import com.brewbound.alchemy.AlchemyMixingEngine;
import com.brewbound.alchemy.AlchemyMixingMath;
import com.brewbound.alchemy.BrewingUpgradeEngine;
import com.brewbound.registry.ModBlocks;
import com.brewbound.registry.ModMenus;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class AlchemyTableMenu extends AbstractContainerMenu {
	public static final int POTION_SLOT_0 = 0;
	public static final int POTION_SLOT_1 = 1;
	public static final int POTION_SLOT_2 = 2;
	public static final int CATALYST_SLOT = 3;
	public static final int OUTPUT_SLOT = 4;
	private static final int PLAYER_INV_START = 5;
	private static final int PLAYER_INV_END = 41;

	private final Container inputSlots = new SimpleContainer(4) {
		@Override
		public void setChanged() {
			super.setChanged();
			AlchemyTableMenu.this.slotsChanged(this);
		}
	};
	private final ResultContainer resultSlot = new ResultContainer();
	private final ContainerLevelAccess access;
	private final Player player;
	private final DataSlot xpCost = DataSlot.standalone();
	private final DataSlot statusCode = DataSlot.standalone();

	public AlchemyTableMenu(int containerId, Inventory playerInv) {
		this(containerId, playerInv, ContainerLevelAccess.NULL);
	}

	public AlchemyTableMenu(int containerId, Inventory playerInv, ContainerLevelAccess access) {
		super(ModMenus.ALCHEMY_TABLE, containerId);
		this.access = access;
		this.player = playerInv.player;

		// 3 Potion input slots
		for (int i = 0; i < 3; i++) {
			addSlot(new Slot(inputSlots, i, 27 + i * 22, 23) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return BrewingUpgradeEngine.isPotionContainer(stack);
				}

				@Override
				public int getMaxStackSize() {
					return 16;
				}
			});
		}

		// Catalyst slot
		addSlot(new Slot(inputSlots, CATALYST_SLOT, 49, 53) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return !BrewingUpgradeEngine.isPotionContainer(stack);
			}
		});

		// Output slot
		addSlot(new Slot(resultSlot, 0, 129, 29) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}

			@Override
			public boolean mayPickup(Player picker) {
				if (!hasItem()) {
					return false;
				}
				return picker.hasInfiniteMaterials() || picker.experienceLevel >= xpCost.get();
			}

			@Override
			public void onTake(Player picker, ItemStack stack) {
				consumeInputs(picker);
				super.onTake(picker, stack);
			}
		});

		// Player inventory (3x9)
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
			}
		}
		// Hotbar (1x9)
		for (int col = 0; col < 9; col++) {
			addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
		}

		addDataSlot(xpCost);
		addDataSlot(statusCode);
		updateResult();
	}

	private void consumeInputs(Player picker) {
		int cost = xpCost.get();
		if (!picker.hasInfiniteMaterials() && cost > 0) {
			picker.giveExperienceLevels(-cost);
		}
		for (int i = 0; i < 4; i++) {
			ItemStack s = inputSlots.getItem(i);
			if (!s.isEmpty()) {
				s.shrink(1);
				inputSlots.setItem(i, s.isEmpty() ? ItemStack.EMPTY : s);
			}
		}
		access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.9f, 1.05f));
		updateResult();
	}

	@Override
	public void slotsChanged(Container container) {
		super.slotsChanged(container);
		if (container == inputSlots) {
			updateResult();
		}
	}

	private void updateResult() {
		List<ItemStack> potions = List.of(
				inputSlots.getItem(POTION_SLOT_0),
				inputSlots.getItem(POTION_SLOT_1),
				inputSlots.getItem(POTION_SLOT_2)
		);
		ItemStack catalyst = inputSlots.getItem(CATALYST_SLOT);
		AlchemyMixingEngine.MixResult res = AlchemyMixingEngine.evaluate(player.level(), potions, catalyst);
		xpCost.set(res.xpCost());
		if (res.isValid() && !player.hasInfiniteMaterials() && player.experienceLevel < res.xpCost()) {
			statusCode.set(AlchemyMixingMath.Status.NEED_XP.ordinal());
			resultSlot.setItem(0, res.output());
		} else {
			statusCode.set(res.status().ordinal());
			resultSlot.setItem(0, res.isValid() ? res.output() : ItemStack.EMPTY);
		}
		broadcastChanges();
	}

	public int getXpCost() {
		return xpCost.get();
	}

	public AlchemyMixingMath.Status getStatus() {
		int code = statusCode.get();
		AlchemyMixingMath.Status[] values = AlchemyMixingMath.Status.values();
		if (code < 0 || code >= values.length) {
			return AlchemyMixingMath.Status.EMPTY;
		}
		return values[code];
	}

	@Override
	public boolean stillValid(Player player) {
		return stillValid(access, player, ModBlocks.ALCHEMY_TABLE);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		access.execute((level, pos) -> clearContainer(player, inputSlots));
	}

	@Override
	public ItemStack quickMoveStack(Player picker, int index) {
		ItemStack empty = ItemStack.EMPTY;
		Slot slot = slots.get(index);
		if (!slot.hasItem()) {
			return empty;
		}
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();

		if (index == OUTPUT_SLOT) {
			if (!slots.get(OUTPUT_SLOT).mayPickup(picker)) {
				return ItemStack.EMPTY;
			}
			if (!moveItemStackTo(stack, PLAYER_INV_START, PLAYER_INV_END, true)) {
				return ItemStack.EMPTY;
			}
			slot.onQuickCraft(stack, copy);
			slot.onTake(picker, copy);
		} else if (index >= PLAYER_INV_START) {
			if (BrewingUpgradeEngine.isPotionContainer(stack)) {
				if (!moveItemStackTo(stack, POTION_SLOT_0, POTION_SLOT_2 + 1, false)) {
					return ItemStack.EMPTY;
				}
			} else if (AlchemyMixingEngine.isKnownAlchemyCatalyst(stack)) {
				if (!moveItemStackTo(stack, CATALYST_SLOT, CATALYST_SLOT + 1, false)) {
					return ItemStack.EMPTY;
				}
			} else if (!moveItemStackTo(stack, CATALYST_SLOT, CATALYST_SLOT + 1, false)) {
				return ItemStack.EMPTY;
			}
		} else {
			if (!moveItemStackTo(stack, PLAYER_INV_START, PLAYER_INV_END, false)) {
				return ItemStack.EMPTY;
			}
		}

		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		if (stack.getCount() == copy.getCount()) {
			return ItemStack.EMPTY;
		}
		if (index != OUTPUT_SLOT) {
			slot.onTake(picker, stack);
		}
		return copy;
	}
}
