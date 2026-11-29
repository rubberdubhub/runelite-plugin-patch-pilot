package com.patchpilot.ui;

import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;

final class Kit
{
	static final Color PAGE = ColorScheme.DARK_GRAY_COLOR;
	static final Color CARD = ColorScheme.DARKER_GRAY_COLOR;
	static final Color OUTLINE = new Color(0x3A3A3A);
	static final Color OUTLINE_HOVER = new Color(0x5A5A5A);
	static final Color FIELD = ColorScheme.DARK_GRAY_HOVER_COLOR;
	static final Color LIST = ColorScheme.DARKER_GRAY_HOVER_COLOR;
	static final Color LIST_HOVER = ColorScheme.MEDIUM_GRAY_COLOR;

	static final Color TEXT = ColorScheme.TEXT_COLOR;
	static final Color TEXT_BRIGHT = Color.WHITE;
	static final Color TEXT_DIM = ColorScheme.LIGHT_GRAY_COLOR;

	static final Color ACCENT = new Color(0x3E7B3A);
	static final Color ACCENT_HOVER = new Color(0x488C43);
	static final Color ACCENT_PRESSED = new Color(0x336631);
	static final Color GOOD = ColorScheme.GRAND_EXCHANGE_PRICE;
	static final Color WARN = ColorScheme.PROGRESS_INPROGRESS_COLOR;
	static final Color BAD = ColorScheme.PROGRESS_ERROR_COLOR;

	static final Font HEADING = own(FontManager.getRunescapeBoldFont());
	static final Font BODY = own(FontManager.getRunescapeFont());
	static final Font SMALL = own(FontManager.getRunescapeSmallFont());

	static final int GAP = 8;
	static final int GAP_SMALL = 4;
	static final int CARD_ARC = 10;
	static final int CONTROL_ARC = 8;
	static final int CHECK_ARC = 4;
	static final int ROW_PADDING_Y = 8;
	static final int ROW_PADDING_X = 10;
	static final int TEXT_ICON_RAISE = 1;
	static final int CONTROL_HEIGHT = 28;
	static final int ICON_BUTTON_SIZE = 22;
	static final int TEXT_WIDTH = 140;
	static final int NOTE_WIDTH = 144;

	private Kit()
	{
	}

	static JLabel heading(String text)
	{
		return label(text, HEADING, TEXT);
	}

	static JLabel text(String text)
	{
		return label(text, BODY, TEXT);
	}

	static JLabel note(String text)
	{
		JLabel label = label(html(text, NOTE_WIDTH), SMALL, TEXT_DIM);
		label.setBorder(new EmptyBorder(2, 0, 2, 0));
		return label;
	}

	static JPanel card()
	{
		JPanel card = new RoundedPanel(null, CARD, OUTLINE, CARD_ARC);
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBorder(new EmptyBorder(8, 10, 10, 10));
		card.setAlignmentX(Component.LEFT_ALIGNMENT);
		return card;
	}

	static JPanel card(String heading)
	{
		JPanel card = card();
		card.add(heading(heading));
		card.add(Box.createVerticalStrut(6));
		return card;
	}

	static JPanel card(String heading, JComponent aside)
	{
		JPanel card = card();
		JPanel top = new JPanel(new BorderLayout(4, 0));
		top.setOpaque(false);
		top.setAlignmentX(Component.LEFT_ALIGNMENT);
		top.add(heading(heading), BorderLayout.WEST);
		top.add(aside, BorderLayout.EAST);
		top.setMaximumSize(new Dimension(Integer.MAX_VALUE, top.getPreferredSize().height));
		card.add(top);
		card.add(Box.createVerticalStrut(6));
		return card;
	}

	static JLabel chevron()
	{
		JLabel label = new JLabel(KitIcons.forward(TEXT_DIM));
		label.setBorder(new EmptyBorder(0, 4, 0, 4));
		return label;
	}

	static ListRow row(@Nullable Icon picture, String name, String detail, JComponent... buttons)
	{
		return new ListRow(picture, name, detail, buttons);
	}

	static MouseAdapter click(Runnable action)
	{
		return new MouseAdapter()
		{
			private boolean pressed;

			@Override
			public void mousePressed(MouseEvent e)
			{
				pressed = SwingUtilities.isLeftMouseButton(e);
			}

			@Override
			public void mouseReleased(MouseEvent e)
			{
				boolean clicked = pressed && SwingUtilities.isLeftMouseButton(e)
					&& e.getComponent().contains(e.getPoint());
				pressed = false;
				if (clicked)
				{
					action.run();
				}
			}
		};
	}

	static JPanel viewHeader(Runnable back, String title, JComponent... buttons)
	{
		Icon arrow = raised(KitIcons.back(TEXT), TEXT_ICON_RAISE);
		Icon arrowHover = raised(KitIcons.back(TEXT_BRIGHT), TEXT_ICON_RAISE);
		JLabel link = new JLabel(title, arrow, JLabel.LEFT);
		link.setFont(HEADING);
		link.setForeground(TEXT);
		link.setIconTextGap(6);
		link.setBorder(new EmptyBorder(0, 5, 0, 0));
		link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		link.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseEntered(MouseEvent e)
			{
				link.setForeground(TEXT_BRIGHT);
				link.setIcon(arrowHover);
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				link.setForeground(TEXT);
				link.setIcon(arrow);
			}
		});
		link.addMouseListener(click(back));
		Dimension size = link.getPreferredSize();
		link.setMinimumSize(new Dimension(0, size.height));
		link.setMaximumSize(size);

		JPanel left = new JPanel();
		left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
		left.setOpaque(false);
		left.add(link);
		left.add(Box.createHorizontalGlue());
		return header(left, buttons);
	}

	static JPanel viewHeader(Runnable back, JComponent title, JComponent... buttons)
	{
		JPanel row = new JPanel(new BorderLayout(4, 0));
		row.setOpaque(false);
		JButton backButton = iconButton(KitIcons::back, "Back");
		backButton.addActionListener(e -> back.run());
		row.add(backButton, BorderLayout.WEST);
		row.add(title, BorderLayout.CENTER);
		return header(row, buttons);
	}

	private static JPanel header(JComponent main, JComponent... buttons)
	{
		JPanel header = new JPanel(new BorderLayout(4, 0));
		header.setOpaque(false);
		header.setAlignmentX(Component.LEFT_ALIGNMENT);
		header.add(main, BorderLayout.CENTER);

		JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		right.setOpaque(false);
		for (JComponent button : buttons)
		{
			right.add(button);
		}
		header.add(right, BorderLayout.EAST);
		header.setPreferredSize(new Dimension(header.getPreferredSize().width, CONTROL_HEIGHT));
		header.setMaximumSize(new Dimension(Integer.MAX_VALUE, CONTROL_HEIGHT));
		return header;
	}

	static JTextField renameField(String current, String placeholder, Consumer<String> keep, Runnable cancel)
	{
		JTextField field = textField(placeholder);
		field.setText(current);

		boolean[] finished = {false};
		Runnable onKeep = () ->
		{
			if (!finished[0])
			{
				finished[0] = true;
				keep.accept(field.getText());
			}
		};
		Runnable onCancel = () ->
		{
			if (!finished[0])
			{
				finished[0] = true;
				cancel.run();
			}
		};

		field.addActionListener(e -> onKeep.run());
		field.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel");
		field.getActionMap().put("cancel", new AbstractAction()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				onCancel.run();
			}
		});
		field.addFocusListener(new FocusAdapter()
		{
			@Override
			public void focusLost(FocusEvent e)
			{
				SwingUtilities.invokeLater(onKeep);
			}
		});
		SwingUtilities.invokeLater(() ->
		{
			field.requestFocusInWindow();
			field.selectAll();
		});
		return field;
	}

	static <T> JComboBox<T> dropdown(T[] items, RowRenderer<T> renderer)
	{
		JComboBox<T> combo = new JComboBox<>(items);
		combo.setRenderer(renderer);
		combo.setBackground(FIELD);
		style(combo, "arc: " + CONTROL_ARC
			+ "; borderColor: " + hex(OUTLINE)
			+ "; buttonBackground: " + hex(FIELD)
			+ "; buttonSeparatorWidth: 0"
			+ "; buttonArrowColor: " + hex(TEXT_DIM)
			+ "; buttonHoverArrowColor: " + hex(TEXT_BRIGHT)
			+ "; buttonPressedArrowColor: " + hex(TEXT_BRIGHT)
			+ "; popupBackground: " + hex(LIST));
		combo.setFocusable(false);
		combo.setAlignmentX(Component.LEFT_ALIGNMENT);
		combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, combo.getPreferredSize().height));
		return combo;
	}

	static JCheckBox checkBox(String text, boolean selected)
	{
		JCheckBox box = new JCheckBox(text, selected);
		box.setFont(SMALL);
		box.setForeground(TEXT_DIM);
		box.setOpaque(false);
		box.setFocusable(false);
		box.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
		box.setAlignmentX(Component.LEFT_ALIGNMENT);
		style(box, "icon.arc: " + CHECK_ARC
			+ "; icon.background: " + hex(FIELD)
			+ "; icon.selectedBackground: " + hex(FIELD)
			+ "; icon.borderColor: " + hex(OUTLINE)
			+ "; icon.selectedBorderColor: " + hex(OUTLINE)
			+ "; icon.hoverBorderColor: " + hex(OUTLINE_HOVER)
			+ "; icon.hoverSelectedBorderColor: " + hex(OUTLINE_HOVER)
			+ "; icon.checkmarkColor: " + hex(TEXT_BRIGHT));
		return box;
	}

	static JButton primaryButton(String text)
	{
		JButton button = button(text);
		style(button, "arc: " + CONTROL_ARC
			+ "; background: " + hex(ACCENT)
			+ "; hoverBackground: " + hex(ACCENT_HOVER)
			+ "; pressedBackground: " + hex(ACCENT_PRESSED)
			+ "; foreground: " + hex(TEXT_BRIGHT)
			+ "; borderColor: " + hex(ACCENT)
			+ "; hoverBorderColor: " + hex(ACCENT_HOVER)
			+ "; focusWidth: 0");
		return button;
	}

	static JButton secondaryButton(String text)
	{
		JButton button = button(text);
		style(button, "arc: " + CONTROL_ARC
			+ "; background: " + hex(FIELD)
			+ "; hoverBackground: " + hex(LIST)
			+ "; pressedBackground: " + hex(CARD)
			+ "; foreground: " + hex(TEXT)
			+ "; borderColor: " + hex(OUTLINE)
			+ "; hoverBorderColor: " + hex(OUTLINE_HOVER)
			+ "; focusWidth: 0");
		return button;
	}

	static JButton iconButton(Function<Color, ? extends Icon> icon, @Nullable String tooltip)
	{
		JButton button = new JButton(icon.apply(TEXT_DIM));
		button.setRolloverEnabled(true);
		button.setRolloverIcon(icon.apply(TEXT_BRIGHT));
		button.setToolTipText(tooltip);
		button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		button.setFocusable(false);
		button.setPreferredSize(new Dimension(ICON_BUTTON_SIZE, ICON_BUTTON_SIZE));
		style(button, "arc: " + CONTROL_ARC
			+ "; buttonType: borderless"
			+ "; hoverBackground: " + hex(LIST)
			+ "; pressedBackground: " + hex(LIST_HOVER)
			+ "; margin: 0,0,0,0");
		return button;
	}

	static <B extends AbstractButton> B withIcon(B button, Icon icon)
	{
		button.setIcon(raised(icon, TEXT_ICON_RAISE));
		return button;
	}

	static Icon faded(Icon icon, float opacity)
	{
		return new Icon()
		{
			@Override
			public void paintIcon(Component c, Graphics g, int x, int y)
			{
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
				icon.paintIcon(c, g2, x, y);
				g2.dispose();
			}

			@Override
			public int getIconWidth()
			{
				return icon.getIconWidth();
			}

			@Override
			public int getIconHeight()
			{
				return icon.getIconHeight();
			}
		};
	}

	static Icon raised(Icon icon, int pixels)
	{
		return new Icon()
		{
			@Override
			public void paintIcon(Component c, Graphics g, int x, int y)
			{
				icon.paintIcon(c, g, x, y);
			}

			@Override
			public int getIconWidth()
			{
				return icon.getIconWidth();
			}

			@Override
			public int getIconHeight()
			{
				return icon.getIconHeight() + 2 * pixels;
			}
		};
	}

	static JButton addButton()
	{
		JButton button = iconButton(KitIcons::plus, null);
		button.setRolloverIcon(KitIcons.plus(ACCENT_HOVER));
		return button;
	}

	static JButton removeButton()
	{
		JButton button = iconButton(KitIcons::cross, null);
		button.setRolloverIcon(KitIcons.cross(BAD));
		return button;
	}

	static JTextField textField(String placeholder)
	{
		JTextField field = new JTextField();
		field.setFont(SMALL);
		field.setForeground(TEXT_BRIGHT);
		field.putClientProperty("JTextField.placeholderText", placeholder);
		style(field, "arc: " + CONTROL_ARC
			+ "; background: " + hex(FIELD)
			+ "; borderColor: " + hex(OUTLINE)
			+ "; focusedBorderColor: " + hex(ACCENT)
			+ "; placeholderForeground: " + hex(TEXT_DIM)
			+ "; focusWidth: 0"
			+ "; margin: 2,6,2,6");
		field.setAlignmentX(Component.LEFT_ALIGNMENT);
		field.setMaximumSize(new Dimension(Integer.MAX_VALUE, CONTROL_HEIGHT));
		field.setPreferredSize(new Dimension(0, CONTROL_HEIGHT));
		return field;
	}

	static String html(String text)
	{
		return html(text, TEXT_WIDTH);
	}

	private static String html(String text, int width)
	{
		return "<html><body style='width:" + width + "px'>" + escape(text) + "</body></html>";
	}

	private static JButton button(String text)
	{
		JButton button = new JButton(text);
		button.setFont(BODY);
		button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		button.setFocusable(false);
		button.setAlignmentX(Component.LEFT_ALIGNMENT);
		button.setPreferredSize(new Dimension(button.getPreferredSize().width, CONTROL_HEIGHT));
		return button;
	}

	private static JLabel label(String text, Font font, Color color)
	{
		JLabel label = new JLabel(text);
		label.setFont(font);
		label.setForeground(color);
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		return label;
	}

	private static Font own(Font font)
	{
		return font.deriveFont(font.getStyle(), font.getSize2D());
	}

	private static void style(JComponent component, String style)
	{
		component.putClientProperty("FlatLaf.style", style);
	}

	private static String hex(Color color)
	{
		return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
	}

	private static String escape(String text)
	{
		return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}
}
