package com.patchpilot.guide;

import com.patchpilot.PatchPilotConfig;
import com.patchpilot.data.PatchCatalog;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.plan.StopTasks;
import com.patchpilot.plan.Task;
import com.patchpilot.status.PatchStatus;
import com.patchpilot.status.TimeTrackingStatus;
import java.awt.image.BufferedImage;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.NPC;
import net.runelite.api.GameState;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameStateChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.worldmap.WorldMapPoint;
import net.runelite.client.ui.overlay.worldmap.WorldMapPointManager;

@Singleton
public class Guidance
{
	@Inject
	private Client client;
	@Inject
	private ClientThread clientThread;
	@Inject
	private EventBus eventBus;
	@Inject
	private ItemManager itemManager;
	@Inject
	private WorldMapPointManager worldMapPointManager;
	@Inject
	private PatchObjects patchObjects;
	@Inject
	private PatchPilotConfig config;
	@Inject
	private Gardeners gardeners;
	@Inject
	private TimeTrackingStatus statuses;

	@Nullable
	private RunGuide guide;
	@Nullable
	private WorldMapPoint mapPoint;
	@Nullable
	private Target shownTarget;
	@Nullable
	private WorldPoint pathTarget;
	@Nullable
	private volatile Task gardenerTask;
	private volatile Set<Integer> neededItems = Collections.emptySet();

	private final Runnable onChange = () -> clientThread.invoke(this::update);

	public void start(RunGuide guide)
	{
		this.guide = guide;
		guide.onChange(onChange);
		clientThread.invoke(this::update);
	}

	public void stop()
	{
		RunGuide stopping = guide;
		if (stopping != null)
		{
			stopping.removeListener(onChange);
		}
		guide = null;
		clientThread.invoke(() ->
		{
			shownTarget = null;
			gardenerTask = null;
			neededItems = Collections.emptySet();
			showOnMap(null);
			askForPath(null);
		});
	}

	@Nullable
	public Target target()
	{
		RunGuide current = guide;
		return current == null ? null : current.target();
	}

	public Collection<GameObject> targetPieces()
	{
		Target target = target();
		return target == null || target.getPatchKey() == null ? Collections.emptySet()
			: patchObjects.pieces(target.getPatchKey());
	}

	@Nullable
	public NPC gardener()
	{
		Target target = target();
		PatchLocation patch = target == null ? null : PatchCatalog.find(target.getPatchKey());
		return gardenerTask == null || patch == null ? null : gardeners.find(patch);
	}

	@Nullable
	public Task gardenerTask()
	{
		return gardenerTask;
	}

	public Set<Integer> neededItems()
	{
		return neededItems;
	}

	@Nullable
	public GameObject targetObject()
	{
		Target target = target();
		return target == null || target.getPatchKey() == null ? null : patchObjects.find(target.getPatchKey());
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		askForPath(target());
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (PatchPilotConfig.GROUP.equals(event.getGroup()) && "useShortestPath".equals(event.getKey()))
		{
			clientThread.invoke(() -> askForPath(target()));
		}
	}

	private void update()
	{
		Target target = target();
		if (!Objects.equals(target, shownTarget))
		{
			shownTarget = target;
			showOnMap(target);
		}
		askForPath(target);
		checkPatch();
	}

	private void checkPatch()
	{
		RunGuide current = guide;
		Target target = target();
		PatchLocation patch = target == null ? null : PatchCatalog.find(target.getPatchKey());
		if (current == null || patch == null)
		{
			gardenerTask = null;
			neededItems = Collections.emptySet();
			return;
		}
		PatchStatus status = statuses.status(patch);
		Set<Task> done = current.done(patch.getKey());
		List<StopTasks.Line> lines = StopTasks.lines(patch, current.crops(), status.getReading(), done);
		boolean waiting = current.isWaiting(patch.getKey());
		gardenerTask = waiting ? null : StopTasks.gardenerNext(patch.getType(), lines);
		neededItems = waiting ? Collections.emptySet() : StopTasks.itemsNext(patch.getType(), current.crops(), lines);
	}

	private void showOnMap(@Nullable Target target)
	{
		if (mapPoint != null)
		{
			worldMapPointManager.remove(mapPoint);
			mapPoint = null;
		}
		if (target == null)
		{
			return;
		}
		BufferedImage picture = itemManager.getImage(target.getPictureItemId());
		mapPoint = WorldMapPoint.builder()
			.worldPoint(target.getLocation())
			.image(picture)
			.name(target.getLabel())
			.tooltip(target.getLabel())
			.snapToEdge(true)
			.jumpOnClick(true)
			.build();
		worldMapPointManager.add(mapPoint);
	}

	private void askForPath(@Nullable Target target)
	{
		boolean inGame = client.getGameState().getState() >= GameState.LOADING.getState();
		WorldPoint wanted = target != null && inGame && config.useShortestPath() ? target.getLocation() : null;
		if (Objects.equals(wanted, pathTarget))
		{
			return;
		}
		if (wanted == null)
		{
			eventBus.post(new PluginMessage("shortestpath", "clear"));
		}
		else
		{
			Map<String, Object> data = new HashMap<>();
			data.put("target", wanted);
			eventBus.post(new PluginMessage("shortestpath", "path", data));
		}
		pathTarget = wanted;
	}
}
