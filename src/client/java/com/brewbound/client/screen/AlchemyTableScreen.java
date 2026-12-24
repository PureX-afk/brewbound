package com.brewbound.client.screen;

import com.brewbound.BrewboundMod;
import com.brewbound.alchemy.AlchemyMixingMath;
import com.brewbound.alchemy.CuratedBrewCatalog;
import com.brewbound.config.BrewboundConfig;
import com.brewbound.menu.AlchemyTableMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public class AlchemyTableScreen extends AbstractContainerScreen<AlchemyTableMenu> {
	private static final Identifier TEXTURE = BrewboundMod.id("textures/gui/alchemy_table.png");
	private static final int DRAWER_WIDTH = 148;
	private static final int DRAWER_GAP = 4;
	private static final int VISIBLE_CARDS = 5;
	private static final int CARD_HEIGHT = 24;

	private boolean drawerOpen = false;
	private boolean guidesTab = false;
	private int scrollOffset = 0;

	private Button combosTabBtn;
	private Button guidesTabBtn;

	public AlchemyTableScreen(AlchemyTableMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 166);
	}

	@Override
	protected void init() {
		super.init();
		addRenderableWidget(Button.builder(
						Component.translatable("gui.brewbound.alchemy.drawer"),
						btn -> {
							drawerOpen = !drawerOpen;
							updateTabVisibility();
						})
				.bounds(leftPos + 122, topPos + 52, 46, 18)
				.build());

		int drawerX = leftPos + imageWidth + DRAWER_GAP;
		combosTabBtn = addRenderableWidget(Button.builder(
						Component.translatable("gui.brewbound.alchemy.tab.combos"),
						btn -> guidesTab = false)
				.bounds(drawerX + 6, topPos + 6, 66, 16)
				.build());

		guidesTabBtn = addRenderableWidget(Button.builder(
						Component.translatable("gui.brewbound.alchemy.tab.guides"),
						btn -> guidesTab = true)
				.bounds(drawerX + 76, topPos + 6, 66, 16)
				.build());

		updateTabVisibility();
	}

	private void updateTabVisibility() {
		if (combosTabBtn != null) {
			combosTabBtn.visible = drawerOpen;
		}
		if (guidesTabBtn != null) {
			guidesTabBtn.visible = drawerOpen;
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0.0f, 0.0f, imageWidth, imageHeight, 256, 256);

		if (drawerOpen) {
			extractDrawerBackground(graphics, mouseX, mouseY);
		}
	}

	private void extractDrawerBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int dx = leftPos + imageWidth + DRAWER_GAP;
		int dy = topPos;
		// Clean warm-parchment-meets-vanilla dark beveled drawer panel
		graphics.fill(dx, dy, dx + DRAWER_WIDTH, dy + imageHeight, 0xFF2B2420);
		graphics.fill(dx + 1, dy + 1, dx + DRAWER_WIDTH - 1, dy + imageHeight - 1, 0xFFD6CBB8);
		graphics.fill(dx + 2, dy + 2, dx + DRAWER_WIDTH - 2, dy + 26, 0xFFB8AA95);

		if (guidesTab) {
			renderGuides(graphics, dx + 7, dy + 32);
		} else {
			renderCuratedCards(graphics, dx + 6, dy + 30, mouseX, mouseY);
		}
	}

	private void renderCuratedCards(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY) {
		List<CuratedBrewCatalog.CuratedBrewDef> defs = CuratedBrewCatalog.all();
		int maxScroll = Math.max(0, defs.size() - VISIBLE_CARDS);
		scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));

		for (int i = 0; i < VISIBLE_CARDS && (i + scrollOffset) < defs.size(); i++) {
			CuratedBrewCatalog.CuratedBrewDef def = defs.get(i + scrollOffset);
			int cardY = y + i * (CARD_HEIGHT + 2);
			graphics.fill(x, cardY, x + DRAWER_WIDTH - 12, cardY + CARD_HEIGHT, 0xFF5A4E3E);
			graphics.fill(x + 1, cardY + 1, x + DRAWER_WIDTH - 13, cardY + CARD_HEIGHT - 1, 0xFFECE2D0);

			ItemStack iconA = CuratedBrewCatalog.effectPreviewPotion(def.effectAId());
			ItemStack iconB = CuratedBrewCatalog.effectPreviewPotion(def.effectBId());
			ItemStack cat = new ItemStack(def.catalyst());
			ItemStack out = def.createStack(Items.POTION);

			graphics.item(iconA, x + 4, cardY + 4);
			graphics.text(font, "+", x + 21, cardY + 8, 0xFF3A3028, false);
			graphics.item(iconB, x + 28, cardY + 4);
			graphics.text(font, "+", x + 45, cardY + 8, 0xFF3A3028, false);
			graphics.item(cat, x + 52, cardY + 4);
			graphics.text(font, "→", x + 70, cardY + 8, 0xFF8A6A24, false);
			graphics.item(out, x + 80, cardY + 4);

			String shortTitle = Component.translatable(def.translationKey()).getString();
			if (shortTitle.length() > 14) {
				shortTitle = shortTitle.substring(0, 13) + "…";
			}
			graphics.text(font, shortTitle, x + 98, cardY + 8, 0xFF2B2420, false);

			// Hover tooltip for previewed output or catalyst
			if (mouseX >= x + 78 && mouseX <= x + 98 && mouseY >= cardY + 2 && mouseY <= cardY + 22) {
				graphics.setTooltipForNextFrame(font, out, mouseX, mouseY);
			} else if (mouseX >= x + 50 && mouseX <= x + 70 && mouseY >= cardY + 2 && mouseY <= cardY + 22) {
				graphics.setTooltipForNextFrame(font, cat, mouseX, mouseY);
			}
		}

		// Simple scroll indicator bar
		if (maxScroll > 0) {
			String scrollLabel = (scrollOffset + 1) + "-" + Math.min(defs.size(), scrollOffset + VISIBLE_CARDS) + "/" + defs.size();
			graphics.text(font, scrollLabel, x + DRAWER_WIDTH - 46, y + VISIBLE_CARDS * (CARD_HEIGHT + 2), 0xFF5A4E3E, false);
		}
	}

	private void renderGuides(GuiGraphicsExtractor graphics, int x, int y) {
		BrewboundConfig cfg = BrewboundConfig.get();
		int maxW = DRAWER_WIDTH - 14;
		int cy = y;
		cy = drawWrapped(graphics, Component.translatable("gui.brewbound.alchemy.guide.potency"), x, cy, maxW, 0xFF3A2F22);
		cy = drawWrapped(graphics, Component.translatable("gui.brewbound.alchemy.guide.duration"), x, cy + 4, maxW, 0xFF1F4B66);
		cy = drawWrapped(graphics, Component.translatable("gui.brewbound.alchemy.guide.freeform2", cfg.freeformTwoEffectXpLevels), x, cy + 4, maxW, 0xFF4A3B28);
		cy = drawWrapped(graphics, Component.translatable("gui.brewbound.alchemy.guide.freeform3", cfg.freeformThreeEffectXpLevels), x, cy + 2, maxW, 0xFF4A3B28);
		cy = drawWrapped(graphics, Component.translatable("gui.brewbound.alchemy.guide.enchants"), x, cy + 4, maxW, 0xFF5C2F7A);
		drawWrapped(graphics, Component.translatable("gui.brewbound.alchemy.guide.cap"), x, cy + 4, maxW, 0xFF7A2828);
	}

	private int drawWrapped(GuiGraphicsExtractor graphics, Component text, int x, int y, int maxWidth, int argb) {
		var lines = font.split(text, maxWidth);
		for (var line : lines) {
			graphics.text(font, line, x, y, argb, false);
			y += 10;
		}
		return y;
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		graphics.text(font, this.title, 8, 6, 0xFF404040, false);
		graphics.text(font, this.playerInventoryTitle, 8, 72, 0xFF404040, false);

		int cost = menu.getXpCost();
		AlchemyMixingMath.Status status = menu.getStatus();
		if (cost > 0 && (status == AlchemyMixingMath.Status.OK || status == AlchemyMixingMath.Status.NEED_XP)) {
			int color = status == AlchemyMixingMath.Status.OK ? 0xFF3E8E24 : 0xFFAA2828;
			graphics.text(font, Component.translatable("gui.brewbound.alchemy.cost", cost), 84, 56, color, false);
		} else if (status != AlchemyMixingMath.Status.EMPTY && status != AlchemyMixingMath.Status.OK) {
			Component msg = switch (status) {
				case FORM_MISMATCH -> Component.translatable("gui.brewbound.alchemy.status.mismatch");
				case NEED_CATALYST -> Component.translatable("gui.brewbound.alchemy.status.need_catalyst");
				case TOO_MANY_EFFECTS -> Component.translatable("gui.brewbound.alchemy.status.too_many", BrewboundConfig.get().freeformMaxEffects);
				case NEED_XP -> Component.translatable("gui.brewbound.alchemy.status.need_xp", cost);
				case SAME_EFFECT -> Component.translatable("gui.brewbound.alchemy.status.same_effect");
				case NO_EFFECTS -> Component.translatable("gui.brewbound.alchemy.status.no_effects");
				default -> Component.empty();
			};
			if (!msg.getString().isEmpty()) {
				graphics.text(font, msg, 8, 43, 0xFF9C2B2B, false);
			}
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double xOffset, double yOffset) {
		if (drawerOpen && !guidesTab) {
			int dx = leftPos + imageWidth + DRAWER_GAP;
			if (mouseX >= dx && mouseX <= dx + DRAWER_WIDTH && mouseY >= topPos && mouseY <= topPos + imageHeight) {
				int maxScroll = Math.max(0, CuratedBrewCatalog.all().size() - VISIBLE_CARDS);
				scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset + (yOffset > 0 ? -1 : 1)));
				return true;
			}
		}
		return super.mouseScrolled(mouseX, mouseY, xOffset, yOffset);
	}
}
