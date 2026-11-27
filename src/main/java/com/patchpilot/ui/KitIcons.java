package com.patchpilot.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;

final class KitIcons
{
	static final int SIZE = 11;
	static final int MID = SIZE / 2;

	private KitIcons()
	{
	}

	static ImageIcon back(Color color)
	{
		return draw(color, g -> g.drawPolyline(new int[]{MID + 2, MID - 2, MID + 2}, new int[]{2, MID, SIZE - 3}, 3));
	}

	static ImageIcon forward(Color color)
	{
		return draw(color, g -> g.drawPolyline(new int[]{MID - 2, MID + 2, MID - 2}, new int[]{2, MID, SIZE - 3}, 3));
	}

	static ImageIcon down(Color color)
	{
		return draw(color, g -> g.drawPolyline(new int[]{2, MID, SIZE - 3}, new int[]{MID - 2, MID + 2, MID - 2}, 3));
	}

	static ImageIcon cross(Color color)
	{
		return draw(color, g ->
		{
			g.drawLine(2, 2, SIZE - 3, SIZE - 3);
			g.drawLine(SIZE - 3, 2, 2, SIZE - 3);
		});
	}

	static ImageIcon plus(Color color)
	{
		return draw(color, g ->
		{
			g.drawLine(MID, 1, MID, SIZE - 2);
			g.drawLine(1, MID, SIZE - 2, MID);
		});
	}

	static ImageIcon grip(Color color)
	{
		return draw(color, g ->
		{
			for (int row = -1; row <= 1; row++)
			{
				for (int col = -1; col <= 1; col += 2)
				{
					g.fill(new Ellipse2D.Float(MID + col * 2 - 1, MID + row * 4 - 1, 2, 2));
				}
			}
		});
	}

	static ImageIcon tick(Color color)
	{
		return draw(color, g -> g.drawPolyline(new int[]{1, 4, SIZE - 2}, new int[]{MID, SIZE - 3, 2}, 3));
	}

	static ImageIcon clock(Color color)
	{
		return draw(color, g ->
		{
			g.draw(new Ellipse2D.Float(0.5f, 0.5f, SIZE - 2, SIZE - 2));
			Path2D.Float hands = new Path2D.Float();
			hands.moveTo(MID, MID - 2.5f);
			hands.lineTo(MID, MID);
			hands.lineTo(MID + 2, MID);
			g.draw(hands);
		});
	}

	static ImageIcon box(Color color)
	{
		return draw(color, g -> g.drawRoundRect(1, 1, SIZE - 3, SIZE - 3, 3, 3));
	}

	static ImageIcon play(Color color)
	{
		return draw(color, g ->
		{
			Polygon triangle = new Polygon(new int[]{MID - 3, MID + 3, MID - 3}, new int[]{1, MID, SIZE - 2}, 3);
			g.fill(triangle);
			g.draw(triangle);
		});
	}

	static ImageIcon pencil(Color color)
	{
		return draw(color, g ->
		{
			g.drawLine(2, SIZE - 3, SIZE - 5, 4);
			g.drawLine(SIZE - 5, 4, SIZE - 3, 2);
			g.drawLine(SIZE - 3, 2, SIZE - 2, 3);
			g.drawLine(SIZE - 2, 3, SIZE - 4, 5);
			g.drawLine(1, SIZE - 2, 2, SIZE - 3);
		});
	}

	static ImageIcon copy(Color color)
	{
		return draw(color, g ->
		{
			int side = SIZE - 5;
			g.drawRoundRect(1, 3, side, side, 2, 2);
			g.drawPolyline(new int[]{3, 3, 3 + side, 3 + side, 2 + side}, new int[]{2, 1, 1, 1 + side, 1 + side}, 5);
		});
	}

	private interface Painter
	{
		void paint(Graphics2D g);
	}

	private static ImageIcon draw(Color color, Painter painter)
	{
		BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		g.translate(0.5, 0.5);
		g.setColor(color);
		g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		painter.paint(g);
		g.dispose();
		return new ImageIcon(image);
	}
}
