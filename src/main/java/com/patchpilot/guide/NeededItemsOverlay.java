package com.patchpilot.guide;

import com.patchpilot.PatchPilotConfig;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

public class NeededItemsOverlay extends WidgetItemOverlay
{
	private final Guidance guidance;
	private final ItemManager itemManager;
	private final PatchPilotConfig config;

	@Inject
	NeededItemsOverlay(Guidance guidance, ItemManager itemManager, PatchPilotConfig config)
	{
		this.guidance = guidance;
		this.itemManager = itemManager;
		this.config = config;
		showOnInventory();
	}

	@Override
	public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem item)
	{
		if (!guidance.neededItems().contains(itemId))
		{
			return;
		}
		BufferedImage outline = itemManager.getItemOutline(itemId, item.getQuantity(), config.guideColour());
		Rectangle bounds = item.getCanvasBounds();
		graphics.drawImage(outline, bounds.x, bounds.y, null);
	}
}
