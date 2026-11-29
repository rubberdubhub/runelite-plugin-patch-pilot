package com.patchpilot.guide;

import com.patchpilot.data.PatchCatalog;
import com.patchpilot.data.PatchLocation;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.WorldView;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.NpcChanged;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.gameval.NpcID;
import net.runelite.client.eventbus.Subscribe;

@Singleton
public class Gardeners
{
	private static final int REACH = 20;
	private static final Map<Integer, Integer> ALSO = Collections.singletonMap(
		NpcID.FROG_QUEST_MARCELLUS, NpcID.FROG_QUEST_MARCELLUS_FARMER);
	private static final Set<Integer> IDS = allIds();

	@Inject
	private Client client;

	private final Set<NPC> npcs = ConcurrentHashMap.newKeySet();

	@Nullable
	public NPC find(PatchLocation patch)
	{
		Set<Integer> ids = ids(patch);
		NPC best = null;
		int bestDistance = REACH + 1;
		for (NPC npc : npcs)
		{
			if (!matches(npc, ids))
			{
				continue;
			}
			int distance = npc.getWorldLocation().distanceTo2D(patch.getLocation());
			if (distance < bestDistance)
			{
				best = npc;
				bestDistance = distance;
			}
		}
		return best;
	}

	public void scan()
	{
		npcs.clear();
		WorldView view = client.getTopLevelWorldView();
		if (view == null)
		{
			return;
		}
		for (NPC npc : view.npcs())
		{
			remember(npc);
		}
	}

	public void clear()
	{
		npcs.clear();
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		remember(event.getNpc());
	}

	@Subscribe
	public void onNpcChanged(NpcChanged event)
	{
		npcs.remove(event.getNpc());
		remember(event.getNpc());
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		npcs.remove(event.getNpc());
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN || event.getGameState() == GameState.HOPPING)
		{
			npcs.clear();
		}
	}

	private void remember(@Nullable NPC npc)
	{
		if (npc != null && matches(npc, IDS))
		{
			npcs.add(npc);
		}
	}

	private static boolean matches(NPC npc, Set<Integer> ids)
	{
		if (ids.contains(npc.getId()))
		{
			return true;
		}
		NPCComposition shown = npc.getTransformedComposition();
		return shown != null && ids.contains(shown.getId());
	}

	private static Set<Integer> ids(PatchLocation patch)
	{
		Set<Integer> ids = new HashSet<>();
		if (patch.getGardenerNpcId() >= 0)
		{
			ids.add(patch.getGardenerNpcId());
			Integer also = ALSO.get(patch.getGardenerNpcId());
			if (also != null)
			{
				ids.add(also);
			}
		}
		return ids;
	}

	private static Set<Integer> allIds()
	{
		Set<Integer> ids = new HashSet<>();
		for (PatchLocation patch : PatchCatalog.all())
		{
			ids.addAll(ids(patch));
		}
		return Collections.unmodifiableSet(ids);
	}
}
