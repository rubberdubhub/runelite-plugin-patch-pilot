package com.patchpilot.guide;

import com.patchpilot.PatchPilotConfig;
import com.patchpilot.data.PatchCatalog;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.data.PatchType;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.setup.SetupStore;
import com.patchpilot.status.PatchStatus;
import com.patchpilot.status.TimeTrackingStatus;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.WorldView;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

public class StatusOverlay extends Overlay
{
	private static final long REFRESH_MILLIS = 2000;
	private static final int LABEL_HEIGHT = 40;

	private static final Color GROWING = Color.WHITE;
	private static final Color READY = new Color(0x6EE16E);
	private static final Color DISEASED = new Color(0xE6961E);
	private static final Color DEAD = new Color(0xE61E1E);
	private static final Color EMPTY = new Color(0xA5A5A5);

	private final Client client;
	private final PatchObjects patchObjects;
	private final TimeTrackingStatus statuses;
	private final PatchPilotConfig config;
	private final SetupStore setupStore;
	private final Map<String, PatchStatus> cache = new HashMap<>();
	private CropSetup crops = new CropSetup();
	private long cachedAt;

	@Inject
	StatusOverlay(Client client, PatchObjects patchObjects, TimeTrackingStatus statuses, PatchPilotConfig config,
		SetupStore setupStore)
	{
		this.client = client;
		this.patchObjects = patchObjects;
		this.statuses = statuses;
		this.config = config;
		this.setupStore = setupStore;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		Map<String, GameObject> objects = patchObjects.all();
		WorldView view = client.getTopLevelWorldView();
		if (!config.showPatchStatus() || objects.isEmpty() || view == null)
		{
			return null;
		}
		long millis = System.currentTimeMillis();
		if (millis - cachedAt > REFRESH_MILLIS)
		{
			cache.clear();
			crops = setupStore.loadCropSetup();
			cachedAt = millis;
		}
		long now = millis / 1000;
		for (Map.Entry<String, GameObject> entry : objects.entrySet())
		{
			GameObject object = entry.getValue();
			PatchLocation patch = PatchCatalog.find(entry.getKey());
			if (patch == null || object.getPlane() != view.getPlane())
			{
				continue;
			}
			PatchStatus status = cache.computeIfAbsent(entry.getKey(), key -> statuses.status(patch));
			if (status.getKind() == PatchStatus.Kind.UNKNOWN)
			{
				continue;
			}
			String text = label(patch.getType(), status, now);
			Point at = Perspective.getCanvasTextLocation(client, graphics, object.getLocalLocation(), text, LABEL_HEIGHT);
			if (at != null)
			{
				OverlayUtil.renderTextLocation(graphics, at, text, colour(status));
			}
		}
		return null;
	}

	private String label(PatchType type, PatchStatus status, long now)
	{
		String state = status.describe(type, crops, now);
		if (status.getPlant() == null)
		{
			return state;
		}
		String name = status.getPlant().getDisplayName();
		return name + " " + (status.getKind() == PatchStatus.Kind.GROWING ? state
			: "(" + state.toLowerCase(Locale.ROOT) + ")");
	}

	private static Color colour(PatchStatus status)
	{
		switch (status.getKind())
		{
			case READY:
				return READY;
			case DISEASED:
				return DISEASED;
			case DEAD:
				return DEAD;
			case EMPTY:
				return EMPTY;
			default:
				return GROWING;
		}
	}
}
