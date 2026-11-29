package com.patchpilot.guide;

import com.google.common.primitives.Shorts;
import com.patchpilot.plan.LoadoutItem;
import com.patchpilot.plan.ShoppingList;
import com.patchpilot.setup.RunProfile;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.ScriptID;
import net.runelite.api.events.GrandExchangeSearched;
import net.runelite.api.events.ScriptPostFired;
import net.runelite.api.events.ScriptPreFired;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.SoundEffectID;
import net.runelite.api.gameval.SpriteID;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.widgets.JavaScriptCallback;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.eventbus.Subscribe;

@Singleton
public class ExchangeHelper
{
	private static final int BUTTON_X = 452;
	private static final int BUTTON_Y = 0;
	private static final int BUTTON_SIZE = 20;
	private static final int ICON_INSET = 3;

	@Inject
	private Client client;
	@Inject
	private ClientThread clientThread;

	@Nullable
	private volatile RunGuide guide;
	private boolean showing;
	@Nullable
	private Widget button;
	@Nullable
	private Widget icon;
	@Nullable
	private String usualTitle;

	public void start(RunGuide runGuide)
	{
		guide = runGuide;
	}

	public void stop()
	{
		guide = null;
		clientThread.invoke(this::hide);
	}

	@Subscribe
	public void onScriptPreFired(ScriptPreFired event)
	{
		if (event.getScriptId() == ScriptID.MESSAGE_LAYER_OPEN || event.getScriptId() == ScriptID.MESSAGE_LAYER_CLOSE)
		{
			hide();
		}
	}

	@Subscribe
	public void onScriptPostFired(ScriptPostFired event)
	{
		if (event.getScriptId() != ScriptID.GE_ITEM_SEARCH)
		{
			return;
		}
		RunGuide current = guide;
		RunProfile run = current == null ? null : current.shoppingRun();
		if (run == null)
		{
			hide();
			return;
		}
		addButton();
		if (button == null || icon == null)
		{
			return;
		}
		button.setHidden(false);
		icon.setHidden(false);
		button.setName("<col=ff9040>" + run.getName() + "</col>");
		style();
		if (showing)
		{
			title();
			showAmounts(toBuy());
		}
	}

	@Subscribe
	public void onGrandExchangeSearched(GrandExchangeSearched event)
	{
		if (!showing || event.isConsumed())
		{
			return;
		}
		List<Short> ids = new ArrayList<>();
		for (int itemId : toBuy().keySet())
		{
			if (client.getItemDefinition(itemId).isTradeable())
			{
				ids.add((short) itemId);
			}
		}
		event.consume();
		client.setGeSearchResultIndex(0);
		client.setGeSearchResultCount(ids.size());
		client.setGeSearchResultIds(Shorts.toArray(ids));
	}

	private Map<Integer, Integer> toBuy()
	{
		RunGuide current = guide;
		RunProfile run = current == null ? null : current.shoppingRun();
		return run == null ? Collections.emptyMap()
			: toBuy(current.shoppingList(run), current.stock(), current.held());
	}

	static Map<Integer, Integer> toBuy(ShoppingList list, @Nullable Map<Integer, Integer> stock,
		Map<Integer, Integer> held)
	{
		Map<Integer, Integer> toBuy = new LinkedHashMap<>();
		for (ShoppingList.Group group : ShoppingList.Group.values())
		{
			for (LoadoutItem item : list.items(group))
			{
				int have = stock == null ? 0 : ShoppingList.have(item, stock, held);
				if (have < item.getQuantity())
				{
					toBuy.merge(item.getItemId(), item.getQuantity() - have, Integer::sum);
				}
			}
		}
		return toBuy;
	}

	private void toggle()
	{
		showing = !showing;
		client.playSoundEffect(SoundEffectID.INTERFACE_SELECT1);
		style();
		title();
		Widget input = client.getWidget(InterfaceID.Chatbox.MES_TEXT2);
		if (input != null && input.getOnKeyListener() != null
			&& !client.getVarcStrValue(VarClientID.MESLAYERINPUT).isEmpty())
		{
			client.runScript(input.getOnKeyListener());
		}
	}

	private void title()
	{
		Widget heading = client.getWidget(InterfaceID.Chatbox.MES_TEXT);
		RunGuide current = guide;
		RunProfile run = current == null ? null : current.shoppingRun();
		if (heading == null)
		{
			return;
		}
		if (showing && run != null)
		{
			if (usualTitle == null)
			{
				usualTitle = heading.getText();
			}
			boolean waiting = client.getVarcStrValue(VarClientID.MESLAYERINPUT).isEmpty();
			heading.setText("Still to buy for " + run.getName() + (waiting ? ": press any letter key" : ""));
		}
		else if (usualTitle != null)
		{
			heading.setText(usualTitle);
			usualTitle = null;
		}
	}

	private void showAmounts(Map<Integer, Integer> toBuy)
	{
		Widget results = client.getWidget(InterfaceID.Chatbox.MES_LAYER_SCROLLCONTENTS);
		Widget[] children = results == null ? null : results.getDynamicChildren();
		if (children == null)
		{
			return;
		}
		for (int i = 1; i < children.length; i++)
		{
			Widget picture = children[i];
			Widget name = children[i - 1];
			Integer amount = picture == null ? null : toBuy.get(picture.getItemId());
			if (amount != null && name != null && name.getType() == WidgetType.TEXT)
			{
				name.setText(name.getText() + " x" + amount);
			}
		}
	}

	private void addButton()
	{
		Widget layer = client.getWidget(InterfaceID.Chatbox.MES_LAYER);
		Widget[] children = layer == null ? null : layer.getDynamicChildren();
		if (layer == null || button != null && children != null && Arrays.asList(children).contains(button))
		{
			return;
		}
		button = layer.createChild(-1, WidgetType.GRAPHIC);
		icon = layer.createChild(-1, WidgetType.GRAPHIC);
		place(button, 0);
		place(icon, ICON_INSET);
		icon.setSpriteId(SpriteID.Staticons2.FARMING);
		button.setHasListener(true);
		button.setNoClickThrough(true);
		button.setOnMouseOverListener((JavaScriptCallback) ev ->
			button.setSpriteId(SpriteID.Miscgraphics3.UNKNOWN_BUTTON_SQUARE_SMALL_SELECTED));
		button.setOnMouseLeaveListener((JavaScriptCallback) ev -> style());
		button.setOnOpListener((JavaScriptCallback) ev -> toggle());
		button.revalidate();
		icon.revalidate();
	}

	private static void place(Widget widget, int inset)
	{
		widget.setOriginalX(BUTTON_X + inset);
		widget.setOriginalY(BUTTON_Y + inset);
		widget.setOriginalWidth(BUTTON_SIZE - 2 * inset);
		widget.setOriginalHeight(BUTTON_SIZE - 2 * inset);
	}

	private void style()
	{
		if (button == null)
		{
			return;
		}
		button.setSpriteId(showing ? SpriteID.Miscgraphics3.UNKNOWN_BUTTON_SQUARE_SMALL_SELECTED
			: SpriteID.Miscgraphics3.UNKNOWN_BUTTON_SQUARE_SMALL);
		button.setAction(0, showing ? "Search normally" : "Show shopping list");
	}

	private void hide()
	{
		showing = false;
		title();
		if (button != null)
		{
			button.setHidden(true);
		}
		if (icon != null)
		{
			icon.setHidden(true);
		}
	}
}
