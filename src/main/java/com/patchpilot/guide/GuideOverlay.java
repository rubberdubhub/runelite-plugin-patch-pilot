package com.patchpilot.guide;

import com.patchpilot.PatchPilotConfig;
import com.patchpilot.plan.Task;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;

public class GuideOverlay extends Overlay
{
	private static final int OUTLINE_WIDTH = 2;
	private static final int OUTLINE_FEATHER = 4;

	private final Client client;
	private final Guidance guidance;
	private final ModelOutlineRenderer outlines;
	private final PatchPilotConfig config;

	@Inject
	GuideOverlay(Client client, Guidance guidance, ModelOutlineRenderer outlines, PatchPilotConfig config)
	{
		this.client = client;
		this.guidance = guidance;
		this.outlines = outlines;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		Target target = guidance.target();
		WorldView view = client.getTopLevelWorldView();
		if (target == null || view == null || target.getLocation().getPlane() != view.getPlane())
		{
			return null;
		}
		Color colour = config.guideColour();

		NPC gardener = guidance.gardener();
		if (gardener != null)
		{
			outlines.drawOutline(gardener, OUTLINE_WIDTH, colour, OUTLINE_FEATHER);
			String what = guidance.gardenerTask() == Task.REMOVE ? "Pay to remove the tree" : "Pay to protect";
			OverlayUtil.renderActorOverlay(graphics, gardener, what, colour);
			return null;
		}

		Collection<GameObject> pieces = guidance.targetPieces();
		if (pieces.size() > 1)
		{
			outlineTiles(graphics, view, pieces, colour);
			return null;
		}
		GameObject object = guidance.targetObject();
		if (object != null)
		{
			outlines.drawOutline(object, OUTLINE_WIDTH, colour, OUTLINE_FEATHER);
			return null;
		}
		LocalPoint spot = LocalPoint.fromWorld(view, target.getLocation());
		Polygon tile = spot == null ? null : Perspective.getCanvasTilePoly(client, spot);
		if (tile != null)
		{
			OverlayUtil.renderPolygon(graphics, tile, colour);
		}
		return null;
	}

	private void outlineTiles(Graphics2D graphics, WorldView view, Collection<GameObject> pieces, Color colour)
	{
		Set<WorldPoint> tiles = new HashSet<>();
		for (GameObject piece : pieces)
		{
			tiles.add(piece.getWorldLocation());
		}
		Graphics2D g = (Graphics2D) graphics.create();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setColor(colour);
		g.setStroke(new BasicStroke(OUTLINE_WIDTH));
		int half = Perspective.LOCAL_HALF_TILE_SIZE;
		for (WorldPoint tile : tiles)
		{
			LocalPoint centre = LocalPoint.fromWorld(view, tile);
			if (centre == null)
			{
				continue;
			}
			if (!tiles.contains(tile.dx(0).dy(1)))
			{
				edge(g, view, centre, -half, half, half, half);
			}
			if (!tiles.contains(tile.dy(-1)))
			{
				edge(g, view, centre, -half, -half, half, -half);
			}
			if (!tiles.contains(tile.dx(1)))
			{
				edge(g, view, centre, half, -half, half, half);
			}
			if (!tiles.contains(tile.dx(-1)))
			{
				edge(g, view, centre, -half, -half, -half, half);
			}
		}
		g.dispose();
	}

	private void edge(Graphics2D g, WorldView view, LocalPoint centre, int x1, int y1, int x2, int y2)
	{
		Point from = Perspective.localToCanvas(client,
			new LocalPoint(centre.getX() + x1, centre.getY() + y1, view.getId()), view.getPlane());
		Point to = Perspective.localToCanvas(client,
			new LocalPoint(centre.getX() + x2, centre.getY() + y2, view.getId()), view.getPlane());
		if (from != null && to != null)
		{
			g.drawLine(from.getX(), from.getY(), to.getX(), to.getY());
		}
	}
}
