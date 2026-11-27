package com.patchpilot.guide;

import com.patchpilot.PatchPilotConfig;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Perspective;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

public class MinimapArrowOverlay extends Overlay
{
	private static final float WIDTH = 3;
	private static final int NEAR_LENGTH = 12;
	private static final int NEAR_GAP = 2;
	private static final int EDGE_FROM = 50;
	private static final int EDGE_TO = 64;
	private static final int DIRECTION_TILES = 8;

	private final Client client;
	private final Guidance guidance;
	private final PatchPilotConfig config;

	@Inject
	MinimapArrowOverlay(Client client, Guidance guidance, PatchPilotConfig config)
	{
		this.client = client;
		this.guidance = guidance;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		Target target = guidance.target();
		Player player = client.getLocalPlayer();
		WorldView view = client.getTopLevelWorldView();
		if (target == null || player == null || view == null)
		{
			return null;
		}
		Color colour = config.guideColour();
		WorldPoint here = player.getWorldLocation();
		WorldPoint there = target.getLocation();

		double zoom = client.getMinimapZoom();
		double minimapTiles = zoom > 0 ? 64 / zoom : 16;
		LocalPoint local = LocalPoint.fromWorld(view, there);
		if (local != null && here.distanceTo2D(there) < minimapTiles)
		{
			Point spot = Perspective.localToMinimap(client, local);
			if (spot != null)
			{
				Arrows.draw(graphics, spot.getX(), spot.getY() - NEAR_GAP - NEAR_LENGTH,
					spot.getX(), spot.getY() - NEAR_GAP, colour, WIDTH);
				return null;
			}
		}

		Point centre = player.getMinimapLocation();
		LocalPoint from = player.getLocalLocation();
		double dx = there.getX() - here.getX();
		double dy = there.getY() - here.getY();
		double tiles = Math.hypot(dx, dy);
		if (centre == null || tiles == 0)
		{
			return null;
		}
		int step = DIRECTION_TILES * Perspective.LOCAL_TILE_SIZE;
		LocalPoint toward = new LocalPoint(from.getX() + (int) (dx / tiles * step), from.getY() + (int) (dy / tiles * step),
			from.getWorldView());
		Point way = Perspective.localToMinimap(client, toward);
		if (way == null)
		{
			return null;
		}
		double ux = way.getX() - centre.getX();
		double uy = way.getY() - centre.getY();
		double length = Math.hypot(ux, uy);
		if (length == 0)
		{
			return null;
		}
		ux /= length;
		uy /= length;
		Arrows.draw(graphics, centre.getX() + ux * EDGE_FROM, centre.getY() + uy * EDGE_FROM,
			centre.getX() + ux * EDGE_TO, centre.getY() + uy * EDGE_TO, colour, WIDTH);
		return null;
	}
}
