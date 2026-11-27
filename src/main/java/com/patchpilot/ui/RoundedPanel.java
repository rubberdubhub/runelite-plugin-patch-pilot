package com.patchpilot.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.annotation.Nullable;
import javax.swing.JPanel;

class RoundedPanel extends JPanel
{
	private final int arc;
	@Nullable
	private Color outline;

	RoundedPanel(LayoutManager layout, Color background, @Nullable Color outline, int arc)
	{
		super(layout);
		this.arc = arc;
		this.outline = outline;
		setBackground(background);
		setOpaque(false);
	}

	void setOutline(@Nullable Color outline)
	{
		this.outline = outline;
		repaint();
	}

	@Override
	protected void paintComponent(Graphics graphics)
	{
		Graphics2D g = (Graphics2D) graphics.create();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setColor(getBackground());
		g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
		if (outline != null)
		{
			g.setColor(outline);
			g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
		}
		g.dispose();
	}
}
