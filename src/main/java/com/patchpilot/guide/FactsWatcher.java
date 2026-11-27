package com.patchpilot.guide;

import com.patchpilot.data.Gear;
import com.patchpilot.setup.PlayerFacts;
import com.patchpilot.setup.SetupStore;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.game.ItemVariationMapping;
import net.runelite.client.eventbus.Subscribe;

@Singleton
public class FactsWatcher
{
	private static final int PLANTING_LEARNT = 3;
	private static final Map<Integer, Integer> WATCHED = watched();
	private static final Map<Integer, Integer> LEPRECHAUN = leprechaun();
	private static final Set<Integer> TOOL_VARBITS = new HashSet<>(LEPRECHAUN.keySet());

	static
	{
		TOOL_VARBITS.add(VarbitID.FARMING_TOOLS_FAIRYSECATEURS);
	}

	@Inject
	private Client client;
	@Inject
	private SetupStore setupStore;

	private boolean loggedIn;

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGGED_IN)
		{
			loggedIn = true;
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (loggedIn)
		{
			loggedIn = false;
			readVarbits();
		}
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		int varbit = event.getVarbitId();
		if (varbit == VarbitID.BRUT_FARMING_PLANTING || TOOL_VARBITS.contains(varbit))
		{
			readVarbits();
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		int id = event.getContainerId();
		if (id == InventoryID.BANK)
		{
			Set<Integer> owned = new HashSet<>();
			find(event.getItemContainer(), owned);
			find(client.getItemContainer(InventoryID.INV), owned);
			find(client.getItemContainer(InventoryID.WORN), owned);
			learn(facts ->
			{
				if (facts.getWithLeprechaun().contains(ItemID.FAIRY_ENCHANTED_SECATEURS))
				{
					owned.add(ItemID.FAIRY_ENCHANTED_SECATEURS);
				}
				facts.setOwned(owned);
				facts.setBankSeen(true);
			});
		}
		else if (id == InventoryID.INV || id == InventoryID.WORN)
		{
			Set<Integer> seen = new HashSet<>();
			find(event.getItemContainer(), seen);
			learn(facts ->
			{
				Set<Integer> owned = new HashSet<>(facts.getOwned());
				owned.addAll(seen);
				facts.setOwned(owned);
			});
		}
	}

	public void readVarbits()
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		Set<Integer> tools = new HashSet<>();
		for (Map.Entry<Integer, Integer> tool : LEPRECHAUN.entrySet())
		{
			if (client.getVarbitValue(tool.getKey()) > 0)
			{
				tools.add(tool.getValue());
			}
		}
		boolean magic = tools.remove(ItemID.SECATEURS) && client.getVarbitValue(VarbitID.FARMING_TOOLS_FAIRYSECATEURS) == 1;
		if (magic)
		{
			tools.add(ItemID.FAIRY_ENCHANTED_SECATEURS);
		}
		boolean barehanded = client.getVarbitValue(VarbitID.BRUT_FARMING_PLANTING) >= PLANTING_LEARNT;
		learn(facts ->
		{
			facts.setWithLeprechaun(tools);
			facts.setPlantsBarehanded(barehanded);
			if (magic)
			{
				Set<Integer> owned = new HashSet<>(facts.getOwned());
				owned.add(ItemID.FAIRY_ENCHANTED_SECATEURS);
				facts.setOwned(owned);
			}
		});
	}

	private void learn(Consumer<PlayerFacts> change)
	{
		PlayerFacts facts = setupStore.loadFacts();
		PlayerFacts changed = setupStore.loadFacts();
		change.accept(changed);
		if (!changed.equals(facts))
		{
			setupStore.saveFacts(changed);
		}
	}

	private static void find(@Nullable ItemContainer container, Set<Integer> found)
	{
		if (container == null)
		{
			return;
		}
		for (Item item : container.getItems())
		{
			Integer counts = WATCHED.get(item.getId());
			if (counts != null)
			{
				found.add(counts);
			}
		}
	}

	private static Map<Integer, Integer> watched()
	{
		Map<Integer, Integer> map = new HashMap<>();
		for (Gear gear : Gear.values())
		{
			for (Gear.Piece piece : gear.getPieces())
			{
				map.put(piece.getItemId(), piece.getItemId());
				for (int other : piece.getAlsoCounts())
				{
					map.put(other, piece.getItemId());
				}
			}
		}
		for (int pouch : ItemVariationMapping.getVariations(ItemID.BH_RUNE_POUCH))
		{
			map.put(pouch, ItemID.BH_RUNE_POUCH);
		}
		map.put(ItemID.BH_RUNE_POUCH_TROUVER, ItemID.BH_RUNE_POUCH);
		map.put(ItemID.DIVINE_RUNE_POUCH, ItemID.DIVINE_RUNE_POUCH);
		map.put(ItemID.DIVINE_RUNE_POUCH_TROUVER, ItemID.DIVINE_RUNE_POUCH);
		return Collections.unmodifiableMap(map);
	}

	private static Map<Integer, Integer> leprechaun()
	{
		Map<Integer, Integer> map = new HashMap<>();
		map.put(VarbitID.FARMING_TOOLS_SPADE, ItemID.SPADE);
		map.put(VarbitID.FARMING_TOOLS_RAKE, ItemID.RAKE);
		map.put(VarbitID.FARMING_TOOLS_DIBBER, ItemID.DIBBER);
		map.put(VarbitID.FARMING_TOOLS_SECATEURS, ItemID.SECATEURS);
		return Collections.unmodifiableMap(map);
	}
}
