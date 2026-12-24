package com.brewbound.client.tooltip;

import com.brewbound.component.PotionPouchContents;
import com.brewbound.tooltip.PotionPouchTooltipData;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

import java.util.List;

public class PotionPouchTooltipComponent implements ClientTooltipComponent {
	private static final int COLS = 4;
	private static final int CELL_SIZE = 18;
	private static final int BAR_HEIGHT = 12;
	private static final int PADDING = 4;

	private final PotionPouchContents contents;
	private final int capacity;

	public PotionPouchTooltipComponent(PotionPouchTooltipData data) {
		this.contents = data.contents();
		this.capacity = Math.max(1, data.capacity());
	}

	private int rows() {
		int n = contents.items().size();
		if (n == 0) {
			return 0;
		}
		return (n + COLS - 1) / COLS;
	}

	@Override
	public int getHeight(Font font) {
		int base = BAR_HEIGHT + PADDING;
		if (contents.isEmpty()) {
			return base + 4;
		}
		return base + rows() * CELL_SIZE + 14;
	}

	@Override
	public int getWidth(Font font) {
		int gridWidth = COLS * CELL_SIZE + PADDING * 2;
		int labelWidth = font.width(Component.translatable("tooltip.brewbound.pouch.capacity", contents.totalCount(), capacity)) + 16;
		int hintWidth = contents.isEmpty() ? 0 : font.width(Component.translatable("tooltip.brewbound.pouch.inv_controls")) + 4;
		return Math.max(Math.max(gridWidth, labelWidth), Math.min(hintWidth, 170));
	}

	@Override
	public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
		int total = contents.totalCount();
		int barWidth = Math.max(60, width - 4);
		int filledWidth = Math.min(barWidth - 2, Math.round((barWidth - 2) * (total / (float) capacity)));

		// Capacity bar (ARGB!)
		graphics.fill(x, y, x + barWidth, y + 10, 0xFF2B252E);
		graphics.fill(x + 1, y + 1, x + barWidth - 1, y + 9, 0xFF1A161C);
		if (filledWidth > 0) {
			int fillColor = total >= capacity ? 0xFFC94747 : 0xFFD1A347;
			graphics.fill(x + 1, y + 1, x + 1 + filledWidth, y + 9, fillColor);
		}
		Component barText = Component.translatable("tooltip.brewbound.pouch.capacity", total, capacity);
		int textX = x + (barWidth - font.width(barText)) / 2;
		graphics.text(font, barText, textX, y + 1, 0xFFFFFFFF, true);

		if (contents.isEmpty()) {
			return;
		}

		List<ItemStackTemplate> items = contents.items();
		int gridY = y + BAR_HEIGHT + 2;
		for (int i = 0; i < items.size(); i++) {
			int col = i % COLS;
			int row = i / COLS;
			int cellX = x + col * CELL_SIZE;
			int cellY = gridY + row * CELL_SIZE;
			boolean selected = i == contents.selectedIndex();

			// Recessed slot background; golden outline for active potion
			graphics.fill(cellX, cellY, cellX + CELL_SIZE, cellY + CELL_SIZE, selected ? 0xFFD1A347 : 0xFF4A4A52);
			graphics.fill(cellX + 1, cellY + 1, cellX + CELL_SIZE - 1, cellY + CELL_SIZE - 1, selected ? 0xFF3E311D : 0xFF202026);

			ItemStack stack = items.get(i).create();
			graphics.item(stack, cellX + 1, cellY + 1);
			graphics.itemDecorations(font, stack, cellX + 1, cellY + 1);
		}

		int hintY = gridY + rows() * CELL_SIZE + 3;
		graphics.text(font, Component.translatable("tooltip.brewbound.pouch.inv_controls"), x, hintY, 0xFFA8A0B0, false);
	}
}
