package com.patchpilot.guide;

import com.patchpilot.data.PatchCatalog;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.plan.StopTasks;
import com.patchpilot.plan.Task;
import com.patchpilot.status.Growth;
import com.patchpilot.status.TimeTrackingStatus;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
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
	private static final int IDLE_ANIMATION = -1;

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
	private final PendingTasks pending = new PendingTasks();

	public void start(RunGuide runGuide)
	{
		guide = runGuide;
	}

	public void stop()
	{
		guide = null;
		clientThread.invoke(pending::clear);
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
		RunGuide current = guide;
		if (current == null || !TimeTrackingStatus.GROUP.equals(event.getGroup()) || event.getProfile() == null
			|| !event.getProfile().equals(configManager.getRSProfileKey()))
		{
			return;
		}
		String key = event.getKey();
		Set<Task> tasks = EnumSet.noneOf(Task.class);
		PatchLocation patch;
		if (key.endsWith(TimeTrackingStatus.COMPOST_SUFFIX))
		{
			patch = patchFor(key.substring(0, key.length() - TimeTrackingStatus.COMPOST_SUFFIX.length()));
			if (event.getNewValue() != null)
			{
				tasks.add(Task.COMPOST);
			}
		}
		else if (key.endsWith(TimeTrackingStatus.PROTECTED_SUFFIX))
		{
			patch = patchFor(key.substring(0, key.length() - TimeTrackingStatus.PROTECTED_SUFFIX.length()));
			if ("true".equals(event.getNewValue()))
			{
				tasks.add(Task.PROTECT);
			}
		}
		else
		{
			patch = patchFor(key);
			if (patch != null)
			{
				tasks.addAll(StopTasks.doneBetween(patch.getType(), current.crops(),
					Growth.read(patch.getType(), event.getOldValue()),
					Growth.read(patch.getType(), event.getNewValue())));
			}
		}
		if (patch != null)
		{
			String patchKey = patch.getKey();
			clientThread.invoke(() ->
			{
				pending.add(patchKey, tasks, client.getTickCount());
			});
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		tickOff(pending.release(client.getTickCount(), animating()));
	}

	private boolean animating()
	{
		Player player = client.getLocalPlayer();
		return player != null && player.getAnimation() != IDLE_ANIMATION;
	}

	private void tickOff(Map<String, Set<Task>> released)
	{
		RunGuide current = guide;
		if (current == null || released.isEmpty())
		{
			return;
		}
		for (Map.Entry<String, Set<Task>> patch : released.entrySet())
		{
			current.tasksDone(patch.getKey(), patch.getValue());
		}
		current.patchesChanged();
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
