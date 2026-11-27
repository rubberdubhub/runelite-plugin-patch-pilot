package com.patchpilot.ui;

import com.patchpilot.plan.LoadoutPlanner;
import com.patchpilot.plan.Leg;
import com.patchpilot.plan.RunEstimate;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.setup.RunProfile;
import com.patchpilot.setup.RunStop;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

class RunEditor extends JPanel
{
	private final RunsTab tab;
	private final RunProfile run;
	private boolean renaming;
	private final JPanel stopArea = new JPanel();
	private final JPanel loadoutArea = new JPanel();
	private final ReorderList stopList;
	private JButton startButton;
	private int estimates;

	RunEditor(RunsTab tab, RunProfile run, boolean renaming)
	{
		this.tab = tab;
		this.run = run;
		this.renaming = renaming;
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setOpaque(false);
		stopArea.setLayout(new BoxLayout(stopArea, BoxLayout.Y_AXIS));
		stopArea.setOpaque(false);
		stopArea.setAlignmentX(LEFT_ALIGNMENT);
		loadoutArea.setLayout(new BoxLayout(loadoutArea, BoxLayout.Y_AXIS));
		loadoutArea.setOpaque(false);
		loadoutArea.setAlignmentX(LEFT_ALIGNMENT);
		stopList = new ReorderList((from, to) ->
		{
			run.move(from, to);
			changed(true);
		});
		rebuild();
	}

	private void rebuild()
	{
		removeAll();
		add(header());
		add(Box.createVerticalStrut(Kit.GAP_SMALL));
		add(buttons());
		add(Box.createVerticalStrut(Kit.GAP_SMALL));
		rebuildStops();
		add(stopArea);
		add(loadoutArea);
		revalidate();
		repaint();
	}

	private JComponent header()
	{
		if (renaming)
		{
			JComponent field = Kit.renameField(run.getName(), "Run name", name ->
			{
				tab.runs().rename(run, name);
				tab.save();
				renaming = false;
				rebuild();
			}, () ->
			{
				renaming = false;
				rebuild();
			});
			return Kit.viewHeader(tab::showList, field);
		}
		JButton rename = Kit.iconButton(KitIcons::pencil, "Rename");
		rename.addActionListener(e ->
		{
			renaming = true;
			rebuild();
		});
		return Kit.viewHeader(tab::showList, run.getName(), rename);
	}

	private JComponent buttons()
	{
		boolean doing = tab.guide().isDoing(run.getId());
		startButton = Kit.withIcon(Kit.primaryButton(doing ? "Resume" : "Start"), KitIcons.play(Kit.TEXT_BRIGHT));
		startButton.addActionListener(e -> tab.startRun(run));
		JButton add = Kit.withIcon(Kit.secondaryButton("Add"), KitIcons.plus(Kit.TEXT));
		add.addActionListener(e -> tab.showAddMenu(run.getId()));

		JPanel row = new JPanel(new GridLayout(1, 2, Kit.GAP_SMALL, 0));
		row.setOpaque(false);
		row.setAlignmentX(LEFT_ALIGNMENT);
		row.add(startButton);
		row.add(add);
		row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Kit.CONTROL_HEIGHT));
		return row;
	}

	private void rebuildStops()
	{
		stopArea.removeAll();
		List<RunStop> stops = run.getStops();
		startButton.setEnabled(!stops.isEmpty());
		if (!stops.isEmpty())
		{
			List<ListRow> rows = new ArrayList<>();
			for (int i = 0; i < stops.size(); i++)
			{
				ListRow row = stopRow(stops.get(i), i);
				row.pinActions();
				rows.add(row);
			}
			stopList.setRows(rows);
			stopArea.add(stopList);
		}
		stopArea.revalidate();
		stopArea.repaint();
		rebuildLoadout();
	}

	private void rebuildLoadout()
	{
		loadoutArea.removeAll();
		List<Leg> legs = LoadoutPlanner.plan(run, tab.crops());
		boolean first = true;
		for (int i = 0; i < legs.size(); i++)
		{
			Leg leg = legs.get(i);
			if (leg.getPatches().isEmpty() && leg.getLoadout().isEmpty())
			{
				continue;
			}
			if (first)
			{
				loadoutArea.add(Box.createVerticalStrut(Kit.GAP));
				loadoutArea.add(Kit.heading("Loadout"));
				loadoutArea.add(Box.createVerticalStrut(Kit.GAP_SMALL));
				first = false;
			}
			int index = i;
			ListRow row = Kit.row(null, LegLoadout.name(leg), LegLoadout.summary(leg), LegLoadout.slotCount(leg), Kit.chevron());
			row.pinActions();
			row.onClick(() -> tab.showLeg(run.getId(), index));
			loadoutArea.add(row);
			loadoutArea.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		}
		loadoutArea.revalidate();
		loadoutArea.repaint();

		int asked = ++estimates;
		CropSetup crops = tab.crops();
		tab.icons().withPrices(price -> RunEstimate.of(run, crops, price), estimate ->
		{
			if (asked != estimates || estimate.getPatches() == 0)
			{
				return;
			}
			loadoutArea.add(Box.createVerticalStrut(Kit.GAP_SMALL));
			loadoutArea.add(estimateCard(estimate));
			loadoutArea.revalidate();
			loadoutArea.repaint();
		});
	}

	private static JPanel estimateCard(RunEstimate estimate)
	{
		JPanel card = Kit.card();
		card.add(figure("Farming XP", String.format(Locale.ROOT, "%,d", Math.round(estimate.getXp())), Kit.TEXT));
		card.add(figure("Costs", coins(estimate.getCost()), Kit.TEXT));
		card.add(figure("Harvest sells for", coins(estimate.getHarvestValue()), Kit.TEXT));
		long profit = estimate.profit();
		card.add(figure("Profit", (profit < 0 ? "-" : "") + coins(Math.abs(profit)), profit < 0 ? Kit.BAD : Kit.GOOD));
		card.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		card.add(Kit.note("Assumes average harvest yield at 99 Farming."));
		if (estimate.isPricesMissing())
		{
			card.add(Kit.note("Some prices aren't known yet."));
		}
		return card;
	}

	private static JPanel figure(String name, String value, Color colour)
	{
		JPanel row = new JPanel(new BorderLayout(Kit.GAP_SMALL, 0));
		row.setOpaque(false);
		row.setAlignmentX(LEFT_ALIGNMENT);
		row.add(Kit.text(name), BorderLayout.WEST);
		JLabel amount = Kit.text(value);
		amount.setForeground(colour);
		row.add(amount, BorderLayout.EAST);
		row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
		return row;
	}

	static String coins(long amount)
	{
		if (amount < 1_000)
		{
			return String.valueOf(amount);
		}
		if (amount < 100_000)
		{
			return String.format(Locale.ROOT, "%.1fk", amount / 1_000.0);
		}
		if (amount < 1_000_000)
		{
			return Math.round(amount / 1_000.0) + "k";
		}
		return String.format(Locale.ROOT, "%.2fM", amount / 1_000_000.0);
	}

	private ListRow stopRow(RunStop stop, int index)
	{
		JButton remove = Kit.removeButton();
		remove.addActionListener(e ->
		{
			run.remove(index);
			changed(true);
		});

		ListRow row = tab.stopRowWithTeleport(stop, remove);
		if (stop.isKnown())
		{
			row.onClick(() -> tab.showTeleportPicker(run.getId(), index));
		}
		return row;
	}

	private void changed(boolean really)
	{
		if (really)
		{
			tab.save();
			rebuildStops();
			ListRow.hoverUnderMouse(stopList);
		}
	}
}
