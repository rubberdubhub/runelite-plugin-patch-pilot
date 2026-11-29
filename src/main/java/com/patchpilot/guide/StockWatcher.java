package com.patchpilot.guide;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.events.WidgetClosed;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.RuneScapeProfileChanged;

@Singleton
public class StockWatcher
{
	private static final int[] COLLECTION_BOXES = {InventoryID.TRADINGPOST_SELL_0, InventoryID.TRADINGPOST_SELL_1,
		InventoryID.TRADINGPOST_SELL_2, InventoryID.TRADINGPOST_SELL_3, InventoryID.TRADINGPOST_SELL_4,
		InventoryID.TRADINGPOST_SELL_5, InventoryID.GE_COLLECT_6, InventoryID.GE_COLLECT_7};

	@Inject
	private Client client;
	@Inject
	private ClientThread clientThread;
	@Inject
	private RunePouch runePouch;

	@Nullable
	private volatile RunGuide guide;
	private boolean bankOpen;
	private boolean exchangeOpen;
	@Nullable
	private Map<Integer, Integer> bank;
	@Nullable
	private Map<Integer, Map<Integer, Integer>> seenBoxes;
	private Map<Integer, Integer> seenBag = new HashMap<>();

	public void start(RunGuide runGuide)
	{
		guide = runGuide;
	}

	public void stop()
	{
		guide = null;
		clientThread.invoke(this::forget);
	}

	@Subscribe
	public void onRuneScapeProfileChanged(RuneScapeProfileChanged event)
	{
		clientThread.invoke(this::forget);
	}

	@Subscribe
	public void onWidgetLoaded(WidgetLoaded event)
	{
		if (event.getGroupId() == InterfaceID.BANKMAIN)
		{
			bankOpen = true;
			readBank();
			read();
		}
		else if (event.getGroupId() == InterfaceID.GE_OFFERS)
		{
			exchangeOpen = true;
			seenBoxes = null;
			read();
		}
	}

	@Subscribe
	public void onWidgetClosed(WidgetClosed event)
	{
		if (event.getGroupId() == InterfaceID.BANKMAIN)
		{
			bankOpen = false;
			read();
		}
		else if (event.getGroupId() == InterfaceID.GE_OFFERS)
		{
			exchangeOpen = false;
			read();
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		int container = event.getContainerId();
		if (container == InventoryID.BANK)
		{
			readBank();
			read();
		}
		else if (container == InventoryID.INV || container == InventoryID.WORN)
		{
			read();
		}
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		if (RunePouch.isVarbit(event.getVarbitId()))
		{
			read();
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (exchangeOpen)
		{
			followCollecting();
			read();
		}
	}

	private void followCollecting()
	{
		Map<Integer, Map<Integer, Integer>> boxes = new HashMap<>();
		for (int box : COLLECTION_BOXES)
		{
			if (client.getItemContainer(box) != null)
			{
				Map<Integer, Integer> contents = new HashMap<>();
				add(box, contents);
				boxes.put(box, contents);
			}
		}
		Map<Integer, Integer> bag = new HashMap<>();
		add(InventoryID.INV, bag);
		if (bank != null && seenBoxes != null)
		{
			Map<Integer, Integer> before = total(seenBoxes, boxes.keySet());
			Map<Integer, Integer> after = total(boxes, seenBoxes.keySet());
			for (Map.Entry<Integer, Integer> banked : collectedToBank(before, after, seenBag, bag).entrySet())
			{
				bank.merge(banked.getKey(), banked.getValue(), Integer::sum);
			}
		}
		seenBoxes = boxes;
		seenBag = bag;
	}

	private static Map<Integer, Integer> total(Map<Integer, Map<Integer, Integer>> boxes, Set<Integer> counted)
	{
		Map<Integer, Integer> total = new HashMap<>();
		for (Map.Entry<Integer, Map<Integer, Integer>> box : boxes.entrySet())
		{
			if (counted.contains(box.getKey()))
			{
				box.getValue().forEach((itemId, quantity) -> total.merge(itemId, quantity, Integer::sum));
			}
		}
		return total;
	}

	static Map<Integer, Integer> collectedToBank(Map<Integer, Integer> boxesBefore, Map<Integer, Integer> boxesAfter,
		Map<Integer, Integer> bagBefore, Map<Integer, Integer> bagAfter)
	{
		Map<Integer, Integer> banked = new HashMap<>();
		for (Map.Entry<Integer, Integer> before : boxesBefore.entrySet())
		{
			int itemId = before.getKey();
			int taken = before.getValue() - boxesAfter.getOrDefault(itemId, 0);
			int toBag = bagAfter.getOrDefault(itemId, 0) - bagBefore.getOrDefault(itemId, 0);
			int toBank = taken - Math.max(0, toBag);
			if (toBank > 0)
			{
				banked.put(itemId, toBank);
			}
		}
		return banked;
	}

	private void forget()
	{
		bank = null;
		seenBoxes = null;
		read();
	}

	private void readBank()
	{
		if (client.getItemContainer(InventoryID.BANK) != null)
		{
			Map<Integer, Integer> items = new HashMap<>();
			add(InventoryID.BANK, items);
			bank = items;
		}
	}

	private void read()
	{
		RunGuide current = guide;
		if (current == null)
		{
			return;
		}
		if (bank == null || !bankOpen && !exchangeOpen)
		{
			current.setStock(null);
			return;
		}
		Map<Integer, Integer> owned = new HashMap<>(bank);
		add(InventoryID.INV, owned);
		add(InventoryID.WORN, owned);
		if (exchangeOpen)
		{
			addBoxes(owned);
		}
		runePouch.addRunes(owned);
		current.setStock(owned);
	}

	private void addBoxes(Map<Integer, Integer> items)
	{
		for (int box : COLLECTION_BOXES)
		{
			add(box, items);
		}
	}

	private void add(int containerId, Map<Integer, Integer> items)
	{
		ItemContainer container = client.getItemContainer(containerId);
		if (container == null)
		{
			return;
		}
		for (Item item : container.getItems())
		{
			if (item.getId() > 0 && item.getQuantity() > 0)
			{
				ItemComposition composition = client.getItemDefinition(item.getId());
				int itemId = composition.getNote() != -1 ? composition.getLinkedNoteId() : item.getId();
				items.merge(itemId, item.getQuantity(), Integer::sum);
			}
		}
	}
}
