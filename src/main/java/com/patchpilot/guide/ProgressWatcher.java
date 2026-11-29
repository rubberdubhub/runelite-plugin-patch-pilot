package com.patchpilot.guide;

import com.patchpilot.data.PatchCatalog;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.plan.StopTasks;
import com.patchpilot.plan.Task;
import com.patchpilot.status.Growth;
import com.patchpilot.status.TimeTrackingStatus;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.events.WidgetClosed;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;

@Singleton
public class ProgressWatcher
{
	@Inject
	private Client client;
	@Inject
	private ConfigManager configManager;
	@Inject
	private ClientThread clientThread;
	@Inject
	private RunePouch runePouch;

	@Nullable
	private volatile RunGuide guide;
	private final Arrival arrival = new Arrival();

	public void start(RunGuide runGuide)
	{
		guide = runGuide;
	}

	public void stop()
	{
		guide = null;
		clientThread.invoke(arrival::clear);
	}

	public void readHeld()
	{
		RunGuide current = guide;
		if (current == null)
		{
			return;
		}
		Map<Integer, Integer> held = new HashMap<>();
		count(client.getItemContainer(InventoryID.INV), held);
		count(client.getItemContainer(InventoryID.WORN), held);
		runePouch.addRunes(held);
		current.setHeld(held);
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		if (RunePouch.isVarbit(event.getVarbitId()))
		{
			readHeld();
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() == InventoryID.INV || event.getContainerId() == InventoryID.WORN)
		{
			readHeld();
		}
	}

	@Subscribe
	public void onWidgetLoaded(WidgetLoaded event)
	{
		RunGuide current = guide;
		if (current != null && event.getGroupId() == InterfaceID.BANKMAIN)
		{
			current.setBankOpen(true);
		}
	}

	@Subscribe
	public void onWidgetClosed(WidgetClosed event)
	{
		RunGuide current = guide;
		if (current != null && event.getGroupId() == InterfaceID.BANKMAIN)
		{
			current.setBankOpen(false);
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (guide == null || !TimeTrackingStatus.GROUP.equals(event.getGroup()) || event.getProfile() == null
			|| !event.getProfile().equals(configManager.getRSProfileKey()))
		{
			return;
		}
		String key = event.getKey();
		if (key.endsWith(TimeTrackingStatus.COMPOST_SUFFIX))
		{
			tickOff(patchFor(key.substring(0, key.length() - TimeTrackingStatus.COMPOST_SUFFIX.length())),
				event.getNewValue() == null ? Collections.emptySet() : EnumSet.of(Task.COMPOST));
		}
		else if (key.endsWith(TimeTrackingStatus.PROTECTED_SUFFIX))
		{
			tickOff(patchFor(key.substring(0, key.length() - TimeTrackingStatus.PROTECTED_SUFFIX.length())),
				"true".equals(event.getNewValue()) ? EnumSet.of(Task.PROTECT) : Collections.emptySet());
		}
		else
		{
			PatchLocation patch = patchFor(key);
			if (patch != null)
			{
				clientThread.invoke(() -> patchChanged(patch, event.getOldValue(), event.getNewValue()));
			}
		}
	}

	private void patchChanged(PatchLocation patch, @Nullable String before, @Nullable String after)
	{
		if (arrival.holds(patch.getKey(), client.getTickCount()))
		{
			arrival.add(patch.getKey(), before, after);
			return;
		}
		tickOffBetween(patch, before, after);
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return;
		}
		int tick = client.getTickCount();
		arrival.at(player.getWorldLocation().getRegionID(), tick);
		for (Map.Entry<String, Arrival.Change> change : arrival.settled(tick).entrySet())
		{
			tickOffBetween(PatchCatalog.find(change.getKey()), change.getValue().getBefore(),
				change.getValue().getAfter());
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN || event.getGameState() == GameState.HOPPING)
		{
			arrival.clear();
		}
	}

	private void tickOffBetween(@Nullable PatchLocation patch, @Nullable String before, @Nullable String after)
	{
		RunGuide current = guide;
		if (current != null && patch != null)
		{
			tickOff(patch, StopTasks.doneBetween(patch.getType(), current.crops(),
				Growth.read(patch.getType(), before), Growth.read(patch.getType(), after)));
		}
	}

	private void tickOff(@Nullable PatchLocation patch, Set<Task> tasks)
	{
		if (patch == null)
		{
			return;
		}
		clientThread.invoke(() ->
		{
			RunGuide current = guide;
			if (current != null)
			{
				current.tasksDone(patch.getKey(), tasks);
				current.patchesChanged();
			}
		});
	}

	@Nullable
	private static PatchLocation patchFor(String key)
	{
		for (PatchLocation patch : PatchCatalog.all())
		{
			if (Growth.key(patch).equals(key))
			{
				return patch;
			}
		}
		return null;
	}

	private static void count(@Nullable ItemContainer container, Map<Integer, Integer> held)
	{
		if (container == null)
		{
			return;
		}
		for (Item item : container.getItems())
		{
			if (item.getId() > 0)
			{
				held.merge(item.getId(), item.getQuantity(), Integer::sum);
			}
		}
	}
}
