package com.patchpilot.ui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

final class ReorderList extends JPanel
{
	interface Mover
	{
		void move(int from, int to);
	}

	private static final int DRAG_THRESHOLD = 3;
	private static final float EASE = 0.35f;
	private static final int FRAME_MS = 16;

	private final Mover mover;
	private final List<ListRow> rows = new ArrayList<>();
	private float[] tops = new float[0];
	private final Timer animator = new Timer(FRAME_MS, e -> step());

	private int dragging = -1;
	private int dragTop;
	private int grabOffset;
	private int target;

	private int settlingIndex = -1;
	private float settlingTop;

	ReorderList(Mover mover)
	{
		this.mover = mover;
		setLayout(new RowLayout());
		setOpaque(false);
		setAlignmentX(LEFT_ALIGNMENT);
	}

	void setRows(List<ListRow> newRows)
	{
		removeAll();
		rows.clear();
		rows.addAll(newRows);
		for (ListRow row : rows)
		{
			JComponent grip = row.makeDraggable();
			row.blockHoverWhile(() -> dragging >= 0);
			DragHandler handler = new DragHandler(row);
			grip.addMouseListener(handler);
			grip.addMouseMotionListener(handler);
			grip.setAutoscrolls(true);
			add(row);
		}

		dragging = -1;
		int[] slots = slotTops(naturalOrder());
		tops = new float[rows.size()];
		for (int i = 0; i < rows.size(); i++)
		{
			tops[i] = slots[i];
		}
		if (settlingIndex >= 0 && settlingIndex < rows.size())
		{
			tops[settlingIndex] = settlingTop;
			animator.start();
		}
		settlingIndex = -1;
		revalidate();
		repaint();
	}

	static int nearestSlot(int[] otherHeights, int gap, int top)
	{
		int best = 0;
		int bestDistance = Math.abs(top);
		int slotTop = 0;
		for (int i = 0; i < otherHeights.length; i++)
		{
			slotTop += otherHeights[i] + gap;
			int distance = Math.abs(top - slotTop);
			if (distance < bestDistance)
			{
				best = i + 1;
				bestDistance = distance;
			}
		}
		return best;
	}

	void showDrag(int from, int top)
	{
		dragging = from;
		grabOffset = 0;
		dragTo(top);
		rows.get(from).setDragging(true);
		setComponentZOrder(rows.get(from), 0);
		int[] slots = targetTops();
		for (int i = 0; i < rows.size(); i++)
		{
			tops[i] = i == dragging ? dragTop : slots[i];
		}
		doLayout();
	}

	@Override
	public void removeNotify()
	{
		animator.stop();
		super.removeNotify();
	}

	@Override
	public Dimension getMaximumSize()
	{
		return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
	}

	private int gap()
	{
		return Kit.GAP_SMALL;
	}

	private int height(int row)
	{
		return rows.get(row).getPreferredSize().height;
	}

	private int totalHeight()
	{
		int total = 0;
		for (int i = 0; i < rows.size(); i++)
		{
			total += height(i) + (i > 0 ? gap() : 0);
		}
		return total;
	}

	private List<Integer> naturalOrder()
	{
		List<Integer> order = new ArrayList<>();
		for (int i = 0; i < rows.size(); i++)
		{
			order.add(i);
		}
		return order;
	}

	private int[] slotTops(List<Integer> order)
	{
		int[] slots = new int[rows.size()];
		int y = 0;
		for (int row : order)
		{
			slots[row] = y;
			y += height(row) + gap();
		}
		return slots;
	}

	private int[] targetTops()
	{
		List<Integer> order = naturalOrder();
		if (dragging >= 0)
		{
			order.remove(Integer.valueOf(dragging));
			order.add(target, dragging);
		}
		return slotTops(order);
	}

	private void dragTo(int top)
	{
		dragTop = Math.max(0, Math.min(top, totalHeight() - height(dragging)));
		int[] others = new int[rows.size() - 1];
		for (int i = 0, k = 0; i < rows.size(); i++)
		{
			if (i != dragging)
			{
				others[k++] = height(i);
			}
		}
		target = nearestSlot(others, gap(), dragTop);
	}

	private void step()
	{
		int[] targets = targetTops();
		boolean settled = true;
		for (int i = 0; i < rows.size(); i++)
		{
			if (i == dragging)
			{
				tops[i] = dragTop;
				continue;
			}
			float distance = targets[i] - tops[i];
			if (Math.abs(distance) < 0.5f)
			{
				tops[i] = targets[i];
			}
			else
			{
				tops[i] += distance * EASE;
				settled = false;
			}
		}
		doLayout();
		repaint();
		if (settled && dragging < 0)
		{
			animator.stop();
		}
	}

	private final class RowLayout implements LayoutManager
	{
		@Override
		public Dimension preferredLayoutSize(Container parent)
		{
			Insets insets = parent.getInsets();
			return new Dimension(0, insets.top + totalHeight() + insets.bottom);
		}

		@Override
		public Dimension minimumLayoutSize(Container parent)
		{
			return preferredLayoutSize(parent);
		}

		@Override
		public void layoutContainer(Container parent)
		{
			Insets insets = parent.getInsets();
			int width = parent.getWidth() - insets.left - insets.right;
			for (int i = 0; i < rows.size() && i < tops.length; i++)
			{
				rows.get(i).setBounds(insets.left, insets.top + Math.round(tops[i]), width, height(i));
			}
		}

		@Override
		public void addLayoutComponent(String name, Component comp)
		{
		}

		@Override
		public void removeLayoutComponent(Component comp)
		{
		}
	}

	private final class DragHandler extends MouseAdapter
	{
		private final ListRow row;
		private Point pressedOnScreen;

		DragHandler(ListRow row)
		{
			this.row = row;
		}

		@Override
		public void mousePressed(MouseEvent e)
		{
			pressedOnScreen = SwingUtilities.isLeftMouseButton(e) ? e.getLocationOnScreen() : null;
		}

		@Override
		public void mouseDragged(MouseEvent e)
		{
			if (pressedOnScreen == null)
			{
				return;
			}
			Point mouse = e.getLocationOnScreen();
			SwingUtilities.convertPointFromScreen(mouse, ReorderList.this);
			if (dragging < 0)
			{
				if (pressedOnScreen.distance(e.getLocationOnScreen()) < DRAG_THRESHOLD)
				{
					return;
				}
				dragging = rows.indexOf(row);
				grabOffset = mouse.y - Math.round(tops[dragging]);
				for (ListRow other : rows)
				{
					other.clearHover();
				}
				row.setDragging(true);
				setComponentZOrder(row, 0);
				animator.start();
			}
			dragTo(mouse.y - grabOffset);
			scrollRectToVisible(new Rectangle(0, dragTop - 8, 1, height(dragging) + 16));
		}

		@Override
		public void mouseReleased(MouseEvent e)
		{
			pressedOnScreen = null;
			if (dragging < 0)
			{
				return;
			}
			int from = dragging;
			int to = target;
			dragging = -1;
			row.setDragging(false);
			if (to == from)
			{
				ListRow.hoverUnderMouse(ReorderList.this);
				return;
			}
			settlingIndex = to;
			settlingTop = dragTop;
			mover.move(from, to);
		}
	}
}
