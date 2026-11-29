package com.patchpilot.ui;

import com.patchpilot.data.PatchType;
import com.patchpilot.plan.LoadoutItem;
import com.patchpilot.plan.ShoppingList;
import com.patchpilot.setup.RunProfile;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import javax.swing.Box;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

final class RunCard
{
	private static final int PICTURE_WIDTH = 20;
	private static final int PICTURE_HEIGHT = 18;
	private static final int ICON_GAP = 6;

	private RunCard()
	{
	}

	static JComponent closed(RunsTab tab, RunProfile run)
	{
		RoundedPanel card = (RoundedPanel) Kit.card();
		JPanel top = across(title(run, KitIcons.forward(Kit.TEXT_DIM)), tab.guide().isDoing(run.getId())
			? small("In progress", Kit.TEXT_DIM) : new JLabel());
		card.add(top);
		card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		card.addMouseListener(Kit.click(() -> tab.toggle(run.getId())));
		card.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseEntered(MouseEvent e)
			{
				card.setOutline(Kit.OUTLINE_HOVER);
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				card.setOutline(Kit.OUTLINE);
			}
		});
		return card;
	}

	static JComponent open(RunsTab tab, RunProfile run, boolean renaming)
	{
		JPanel card = Kit.card();
		card.add(renaming ? tab.renameField(run) : openTop(tab, run));
		card.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		card.add(buttons(tab, run));

		if (run.getStops().isEmpty())
		{
			return card;
		}
		card.add(Box.createVerticalStrut(Kit.GAP));
		card.add(Kit.heading("Shopping list"));
		ShoppingList list = tab.guide().shoppingList(run);
		if (list.isEmpty() && list.getMissingCrops().isEmpty())
		{
			JLabel nothing = small("Nothing to buy", Kit.TEXT_DIM);
			nothing.setIcon(KitIcons.tick(Kit.GOOD));
			nothing.setIconTextGap(ICON_GAP);
			nothing.setBorder(new EmptyBorder(Kit.GAP_SMALL, 0, 0, 0));
			card.add(nothing);
			return card;
		}
		card.add(Kit.note("Totals for the patches that are ready, empty or unknown."));
		for (PatchType type : list.getMissingCrops())
		{
			JLabel missing = Kit.note("Choose a " + type.getDisplayName().toLowerCase(Locale.ROOT) + " crop");
			missing.setForeground(Kit.WARN);
			card.add(missing);
		}
		Map<Integer, Integer> stock = tab.guide().stock();
		for (ShoppingList.Group group : ShoppingList.Group.values())
		{
			List<LoadoutItem> items = list.items(group);
			if (!items.isEmpty())
			{
				card.add(Box.createVerticalStrut(Kit.GAP_SMALL));
				addGroup(card, tab, group, items, stock);
			}
		}
		return card;
	}

	private static JComponent openTop(RunsTab tab, RunProfile run)
	{
		JButton rename = Kit.iconButton(KitIcons::pencil, "Rename");
		rename.addActionListener(e -> tab.startRename(run.getId()));
		JButton duplicate = Kit.iconButton(KitIcons::copy, "Duplicate");
		duplicate.addActionListener(e -> tab.duplicate(run));
		JButton delete = Kit.removeButton();
		delete.setToolTipText("Delete");
		delete.addActionListener(e -> tab.confirmDelete(run));

		JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		actions.setOpaque(false);
		actions.add(rename);
		actions.add(duplicate);
		actions.add(delete);

		JLabel title = title(run, KitIcons.down(Kit.TEXT_DIM));
		title.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		title.addMouseListener(Kit.click(() -> tab.toggle(run.getId())));
		return across(title, actions);
	}

	private static JComponent buttons(RunsTab tab, RunProfile run)
	{
		boolean doing = tab.guide().isDoing(run.getId());
		JButton start = Kit.withIcon(Kit.primaryButton(doing ? "Resume" : "Start"), KitIcons.play(Kit.TEXT_BRIGHT));
		start.setEnabled(!run.getStops().isEmpty());
		start.addActionListener(e -> tab.startRun(run));
		JButton edit = Kit.secondaryButton("Edit");
		edit.addActionListener(e -> tab.showEditor(run.getId()));

		JPanel row = new JPanel(new GridLayout(1, 2, Kit.GAP_SMALL, 0));
		row.setOpaque(false);
		row.setAlignmentX(Component.LEFT_ALIGNMENT);
		row.add(start);
		row.add(edit);
		row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Kit.CONTROL_HEIGHT));
		return row;
	}

	private static void addGroup(JPanel card, RunsTab tab, ShoppingList.Group group, List<LoadoutItem> items,
		@Nullable Map<Integer, Integer> stock)
	{
		Set<String> folded = tab.foldedGroups();
		boolean open = !folded.contains(group.name());
		JLabel heading = small(group.getDisplayName(), Kit.TEXT);
		heading.setIcon(open ? KitIcons.down(Kit.TEXT_DIM) : KitIcons.forward(Kit.TEXT_DIM));
		heading.setIconTextGap(ICON_GAP);
		JPanel top = across(heading, open ? new JLabel() : summary(tab, items, stock));
		top.setBorder(new EmptyBorder(2, 0, 2, 0));
		top.setMaximumSize(new Dimension(Integer.MAX_VALUE, top.getPreferredSize().height));
		top.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		top.addMouseListener(Kit.click(() ->
		{
			if (!folded.remove(group.name()))
			{
				folded.add(group.name());
			}
			tab.saveFoldedGroups(folded);
		}));
		card.add(top);
		if (open)
		{
			for (LoadoutItem item : items)
			{
				card.add(line(tab, item, stock));
			}
		}
	}

	private static JLabel summary(RunsTab tab, List<LoadoutItem> items, @Nullable Map<Integer, Integer> stock)
	{
		if (stock == null)
		{
			return small(String.valueOf(items.size()), Kit.TEXT_DIM);
		}
		int enough = 0;
		for (LoadoutItem item : items)
		{
			enough += have(tab, item, stock) >= item.getQuantity() ? 1 : 0;
		}
		return enough == items.size() ? new JLabel(KitIcons.tick(Kit.GOOD))
			: small(enough + " / " + items.size(), Kit.WARN);
	}

	private static JComponent line(RunsTab tab, LoadoutItem item, @Nullable Map<Integer, Integer> stock)
	{
		int have = stock == null ? 0 : have(tab, item, stock);
		boolean enough = stock != null && have >= item.getQuantity();
		JLabel name = small(item.getName(), enough ? Kit.TEXT_DIM : Kit.TEXT_BRIGHT);
		name.setIcon(tab.icons().get(item.getItemId(), PICTURE_WIDTH, PICTURE_HEIGHT));
		name.setIconTextGap(ICON_GAP);
		String wanted = String.format(Locale.ROOT, "%,d", item.getQuantity());
		JLabel count = enough ? new JLabel(KitIcons.tick(Kit.GOOD))
			: stock == null ? small(wanted, Kit.TEXT)
			: small(String.format(Locale.ROOT, "%,d", have) + " / " + wanted, Kit.WARN);
		return across(name, count);
	}

	private static int have(RunsTab tab, LoadoutItem item, Map<Integer, Integer> stock)
	{
		return ShoppingList.have(item, stock, tab.guide().held());
	}

	private static JLabel title(RunProfile run, Icon chevron)
	{
		JLabel title = new JLabel(run.getName(), chevron, JLabel.LEFT);
		title.setFont(Kit.BODY);
		title.setForeground(Kit.TEXT_BRIGHT);
		title.setIconTextGap(Kit.GAP);
		title.setPreferredSize(new Dimension(title.getPreferredSize().width, Kit.ICON_BUTTON_SIZE));
		return title;
	}

	private static JPanel across(JComponent left, JComponent right)
	{
		JPanel row = new JPanel(new BorderLayout(Kit.GAP_SMALL, 0));
		row.setOpaque(false);
		row.setAlignmentX(Component.LEFT_ALIGNMENT);
		row.add(left, BorderLayout.CENTER);
		row.add(right, BorderLayout.EAST);
		row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
		return row;
	}

	private static JLabel small(String text, Color colour)
	{
		JLabel label = new JLabel(text);
		label.setFont(Kit.SMALL);
		label.setForeground(colour);
		return label;
	}
}
