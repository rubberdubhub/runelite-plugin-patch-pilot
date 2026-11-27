package com.patchpilot.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.image.BufferedImage;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.border.EmptyBorder;

final class RowRenderer<T> extends JPanel implements ListCellRenderer<T>
{
	static final int ICON_WIDTH = 27;
	static final int ICON_HEIGHT = 24;
	private static final ImageIcon BLANK =
		new ImageIcon(new BufferedImage(ICON_WIDTH, ICON_HEIGHT, BufferedImage.TYPE_INT_ARGB));

	private final IconSource icons;
	private final ToIntFunction<T> iconItemId;
	private final Function<T, String> name;
	private final Function<T, String> detail;
	private final String prompt;

	private final JLabel pictureLabel = new JLabel();
	private final JLabel nameLabel = new JLabel();
	private final JLabel detailLabel = new JLabel();

	RowRenderer(IconSource icons, ToIntFunction<T> iconItemId, Function<T, String> name,
		Function<T, String> detail, String prompt)
	{
		this.icons = icons;
		this.iconItemId = iconItemId;
		this.name = name;
		this.detail = detail;
		this.prompt = prompt;

		setLayout(new BorderLayout(8, 0));
		setBorder(new EmptyBorder(5, 6, 5, 8));
		nameLabel.setFont(Kit.SMALL);
		detailLabel.setFont(Kit.SMALL);
		detailLabel.setForeground(Kit.TEXT_DIM);
		add(pictureLabel, BorderLayout.WEST);
		add(nameLabel, BorderLayout.CENTER);
		add(detailLabel, BorderLayout.EAST);
	}

	@Override
	public Component getListCellRendererComponent(JList<? extends T> list, T value, int index,
		boolean isSelected, boolean cellHasFocus)
	{
		boolean inList = index >= 0;
		setOpaque(inList);
		setBackground(inList && isSelected ? Kit.LIST_HOVER : Kit.LIST);

		if (value != null)
		{
			int itemId = iconItemId.applyAsInt(value);
			pictureLabel.setIcon(itemId > 0 ? icons.get(itemId, ICON_WIDTH, ICON_HEIGHT) : BLANK);
			nameLabel.setText(name.apply(value));
			nameLabel.setForeground(Kit.TEXT_BRIGHT);
			detailLabel.setText(detail.apply(value));
		}
		else
		{
			pictureLabel.setIcon(BLANK);
			nameLabel.setText(prompt);
			nameLabel.setForeground(Kit.TEXT_DIM);
			detailLabel.setText("");
		}
		return this;
	}
}
