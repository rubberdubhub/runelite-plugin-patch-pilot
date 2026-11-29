package com.patchpilot.guide;

import com.patchpilot.PatchPilotConfig;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.annotation.Nullable;
import javax.inject.Inject;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

public class BankItemsOverlay extends WidgetItemOverlay
{
	private final BankHelper bankHelper;
	private final ItemManager itemManager;
	private final PatchPilotConfig config;

	@Inject
	BankItemsOverlay(BankHelper bankHelper, ItemManager itemManager, PatchPilotConfig config)
	{
		this.bankHelper = bankHelper;
		this.itemManager = itemManager;
		this.config = config;
		showOnBank();
		showOnInventory();
	}

	@Override
	public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem item)
	{
		Color colour = colour(itemId, item.getWidget());
		if (colour != null)
		{
			Rectangle bounds = item.getCanvasBounds();
			graphics.drawImage(itemManager.getItemOutline(itemId, item.getQuantity(), colour), bounds.x, bounds.y, null);
		}
	}

	@Nullable
	private Color colour(int itemId, Widget widget)
	{
		if (widget.getId() == InterfaceID.Bankmain.ITEMS)
		{
			return bankHelper.shouldWithdraw(itemId) ? config.withdrawColour() : null;
		}
		if (widget.getId() == InterfaceID.Bankside.ITEMS)
		{
			return bankHelper.shouldDeposit(widget.getIndex()) ? config.depositColour() : null;
		}
		return null;
	}
}
