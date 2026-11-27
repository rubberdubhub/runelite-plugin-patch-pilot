package com.patchpilot.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.PointerInfo;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import javax.swing.AbstractButton;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

final class ListRow extends RoundedPanel
{
	private static final Icon GRIP = KitIcons.grip(Kit.TEXT_DIM);
	private static final Icon GRIP_ACTIVE = KitIcons.grip(Kit.TEXT_BRIGHT);
	private static final Icon NO_GRIP =
		new ImageIcon(new BufferedImage(KitIcons.SIZE, KitIcons.SIZE, BufferedImage.TYPE_INT_ARGB));

	private final JPanel actions;
	private final JPanel lead = new JPanel();
	private final MouseAdapter hover;
	@Nullable
	private JLabel grip;
	private boolean hovered;
	private boolean gripHovered;
	private boolean dragging;
	private boolean pinned;
	private BooleanSupplier hoverBlocked = () -> false;
	private final JLabel nameLabel;
	private final JPanel words;
	@Nullable
	private final JLabel detailLabel;
	private Color detailColor = Kit.TEXT_DIM;
	@Nullable
	private final JLabel pictureLabel;
	@Nullable
	private final Icon picture;
	private Consumer<Boolean> hoverListener = hovered -> { };
	private Cursor enabledCursor = Cursor.getDefaultCursor();

	ListRow(@Nullable Icon picture, String name, String detail, JComponent... buttons)
	{
		super(new BorderLayout(8, 0), Kit.FIELD, Kit.OUTLINE, Kit.CONTROL_ARC);
		setBorder(new EmptyBorder(Kit.ROW_PADDING_Y, Kit.ROW_PADDING_X, Kit.ROW_PADDING_Y, Kit.ROW_PADDING_X - 2));
		setAlignmentX(Component.LEFT_ALIGNMENT);

		words = new JPanel();
		words.setLayout(new BoxLayout(words, BoxLayout.Y_AXIS));
		words.setOpaque(false);
		nameLabel = label(name, Kit.TEXT_BRIGHT);
		words.add(nameLabel);
		detailLabel = detail.isEmpty() ? null : label(detail, Kit.TEXT_DIM);
		if (detailLabel != null)
		{
			words.add(detailLabel);
		}

		actions = new JPanel(new GridBagLayout());
		actions.setOpaque(false);
		for (JComponent button : buttons)
		{
			actions.add(button);
		}

		lead.setLayout(new BoxLayout(lead, BoxLayout.X_AXIS));
		lead.setOpaque(false);
		this.picture = picture;
		pictureLabel = picture == null ? null : new JLabel(picture);
		if (pictureLabel != null)
		{
			lead.add(pictureLabel);
			add(lead, BorderLayout.WEST);
		}
		words.setMinimumSize(new Dimension(0, words.getPreferredSize().height));
		JPanel middle = new JPanel(new GridBagLayout());
		middle.setOpaque(false);
		GridBagConstraints fill = new GridBagConstraints();
		fill.weightx = 1;
		fill.fill = GridBagConstraints.HORIZONTAL;
		fill.anchor = GridBagConstraints.WEST;
		middle.add(words, fill);
		add(middle, BorderLayout.CENTER);
		add(actions, BorderLayout.EAST);

		int height = Math.max(getPreferredSize().height,
			actions.getPreferredSize().height + 2 * Kit.ROW_PADDING_Y);
		setPreferredSize(new Dimension(0, height));
		setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
		setHovered(false);

		hover = new MouseAdapter()
		{
			@Override
			public void mouseEntered(MouseEvent e)
			{
				if (isEnabled() && !hoverBlocked.getAsBoolean())
				{
					setHovered(true);
				}
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				if (!contains(SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), ListRow.this)))
				{
					setHovered(false);
				}
			}
		};
		addMouseListener(hover);
		for (JComponent button : buttons)
		{
			button.addMouseListener(hover);
		}
	}

	void setHovered(boolean hovered)
	{
		this.hovered = hovered;
		refresh();
	}

	JComponent makeDraggable()
	{
		if (grip != null)
		{
			return grip;
		}
		grip = new JLabel(NO_GRIP);
		grip.setBorder(new EmptyBorder(8, 2, 8, 2));
		grip.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
		grip.addMouseListener(hover);
		grip.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseEntered(MouseEvent e)
			{
				gripHovered = !hoverBlocked.getAsBoolean();
				refresh();
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				gripHovered = false;
				refresh();
			}
		});
		lead.add(grip, 0);
		lead.add(Box.createHorizontalStrut(2), 1);
		if (lead.getParent() == null)
		{
			add(lead, BorderLayout.WEST);
		}
		refresh();
		return grip;
	}

	void pinActions()
	{
		pinned = true;
		refresh();
	}

	void blockHoverWhile(BooleanSupplier blocked)
	{
		hoverBlocked = blocked;
	}

	void setNameFont(Font font)
	{
		nameLabel.setFont(font);
		words.invalidate();
		words.setMinimumSize(new Dimension(0, words.getPreferredSize().height));
		Dimension size = getPreferredSize();
		setPreferredSize(null);
		invalidate();
		int height = Math.max(getPreferredSize().height, size.height);
		setPreferredSize(new Dimension(0, height));
		setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
		revalidate();
	}

	void setDetailColor(Color color)
	{
		detailColor = color;
		if (detailLabel != null && isEnabled())
		{
			detailLabel.setForeground(color);
		}
	}

	void setDetailIcon(Icon icon)
	{
		if (detailLabel != null)
		{
			detailLabel.setIcon(icon);
			detailLabel.setIconTextGap(4);
		}
	}

	void onHoverChange(Consumer<Boolean> listener)
	{
		hoverListener = listener;
		listener.accept(hovered);
	}

	void clearHover()
	{
		hovered = false;
		gripHovered = false;
		refresh();
	}

	void setDragging(boolean dragging)
	{
		this.dragging = dragging;
		refresh();
	}

	private void refresh()
	{
		actions.setVisible(pinned || hovered && !dragging);
		if (grip != null)
		{
			grip.setIcon(gripHovered || dragging ? GRIP_ACTIVE : hovered || pinned ? GRIP : NO_GRIP);
		}
		setBackground(dragging ? Kit.LIST : Kit.FIELD);
		setOutline(dragging ? Kit.ACCENT : hovered ? Kit.OUTLINE_HOVER : Kit.OUTLINE);
		hoverListener.accept(hovered);
		revalidate();
		repaint();
	}

	@Override
	public void setEnabled(boolean enabled)
	{
		super.setEnabled(enabled);
		nameLabel.setForeground(enabled ? Kit.TEXT_BRIGHT : Kit.TEXT_DIM);
		if (detailLabel != null)
		{
			detailLabel.setForeground(enabled ? detailColor : Kit.OUTLINE_HOVER);
		}
		if (pictureLabel != null && picture != null)
		{
			pictureLabel.setIcon(enabled ? picture : Kit.faded(picture, 0.35f));
		}
		setCursor(enabled ? enabledCursor : Cursor.getDefaultCursor());
		if (!enabled)
		{
			hovered = false;
		}
		refresh();
	}

	void onClick(Runnable action)
	{
		enabledCursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
		setCursor(isEnabled() ? enabledCursor : Cursor.getDefaultCursor());
		MouseAdapter click = Kit.click(() ->
		{
			if (isEnabled())
			{
				action.run();
			}
		});
		addMouseListener(click);
		for (Component part : actions.getComponents())
		{
			if (!(part instanceof AbstractButton))
			{
				part.addMouseListener(click);
			}
		}
	}

	static void hoverUnderMouse(Container list)
	{
		SwingUtilities.invokeLater(() ->
		{
			PointerInfo pointer = MouseInfo.getPointerInfo();
			if (pointer == null || !list.isShowing())
			{
				return;
			}
			for (Component child : list.getComponents())
			{
				if (child instanceof ListRow && child.isShowing())
				{
					Point mouse = new Point(pointer.getLocation());
					SwingUtilities.convertPointFromScreen(mouse, child);
					((ListRow) child).setHovered(child.contains(mouse));
				}
			}
		});
	}

	private static JLabel label(String text, Color color)
	{
		JLabel label = new JLabel(text);
		label.setFont(Kit.SMALL);
		label.setForeground(color);
		return label;
	}
}
