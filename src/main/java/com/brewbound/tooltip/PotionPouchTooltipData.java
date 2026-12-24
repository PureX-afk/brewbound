package com.brewbound.tooltip;

import com.brewbound.component.PotionPouchContents;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public record PotionPouchTooltipData(PotionPouchContents contents, int capacity) implements TooltipComponent {
}
