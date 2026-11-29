package com.patchpilot.ui;

import com.patchpilot.data.PatchLocation;
import com.patchpilot.data.Teleport;
import com.patchpilot.guide.RunGuide;
import com.patchpilot.plan.LoadoutCheck;
import com.patchpilot.plan.LoadoutItem;
import com.patchpilot.plan.Leg;
import com.patchpilot.plan.StopTasks;
import com.patchpilot.plan.Task;
import com.patchpilot.setup.RunProfile;
import com.patchpilot.setup.RunProgress;
import com.patchpilot.setup.RunStop;
import com.patchpilot.status.PatchStatus;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import net.runelite.api.gameval.ItemID;

class RunView extends JPanel
{
	private static final Icon TICK = Kit.raised(KitIcons.tick(Kit.GOOD), 1);
	private static final Icon BOX = Kit.raised(KitIcons.box(Kit.TEXT_DIM), 1);

	private final RunsTab tab;
	private final RunGuide guide;
	private final RunProfile run;
	@Nullable
	private JComponent currentCard;

	RunView(RunsTab tab, RunProfile run, RunProgress progress)
	{
		this.tab = tab;
		this.guide = tab.guide();
		this.run = run;
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setOpaque(false);

		JButton edit = Kit.iconButton(KitIcons::pencil, "Edit run");
		edit.addActionListener(e -> tab.showEditor(run.getId()));
		add(Kit.viewHeader(tab::showList, run.getName(), edit));
		add(Box.createVerticalStrut(Kit.GAP_SMALL));

		List<RunStop> stops = run.getStops();
		int first = guide.firstStep(run);
		for (int step = first; step < stops.size(); step++)
		{
			if (step == progress.getStop())
			{
				currentCard = currentCard(step, first, stops.size());
				add(currentCard);
			}
			else
			{
				add(stepRow(step));
			}
			add(Box.createVerticalStrut(Kit.GAP_SMALL));
		}

		add(Box.createVerticalStrut(Kit.GAP_SMALL));
		JButton end = Kit.secondaryButton("End run");
		end.setMaximumSize(new Dimension(Integer.MAX_VALUE, Kit.CONTROL_HEIGHT));
		end.addActionListener(e -> guide.end());
		add(end);
	}

	@Nullable
	JComponent currentCard()
	{
		return currentCard;
	}

	private ListRow stepRow(int step)
	{
		boolean done = guide.isStepDone(step);
		ListRow row;
		if (step == RunProgress.START)
		{
			row = Kit.row(startPicture(), "Start", done ? "Done" : "Get your loadout", tickIfDone(done));
		}
		else
		{
			RunStop stop = run.getStops().get(step);
			PatchLocation patch = stop.patch();
			boolean waiting = patch != null && guide.isWaiting(patch.getKey());
			if (waiting)
			{
				row = tab.stopRowWithStatus(stop, mark(KitIcons.clock(Kit.OUTLINE_HOVER)));
			}
			else
			{
				row = done ? tab.stopRow(stop, tickIfDone(true)) : tab.stopRowWithStatus(stop);
			}
		}
		row.pinActions();
		row.onClick(() -> guide.goTo(step));
		if (done)
		{
			row.setEnabled(false);
		}
		return row;
	}

	private static JComponent tickIfDone(boolean done)
	{
		return mark(done ? KitIcons.tick(Kit.GOOD) : null);
	}

	private static JComponent mark(@Nullable Icon icon)
	{
		JLabel mark = new JLabel(icon);
		mark.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 4, 0, 4));
		return mark;
	}

	private JComponent currentCard(int step, int first, int stopCount)
	{
		RoundedPanel card = (RoundedPanel) Kit.card();
		card.setOutline(Kit.ACCENT);

		PatchLocation patch = step >= 0 ? run.getStops().get(step).patch() : null;
		Leg loadout = patch == null ? guide.loadoutFor(step) : null;
		PatchStatus status = patch == null ? null : tab.statuses().status(patch);

		String name;
		String detail;
		Color detailColour = Kit.TEXT_DIM;
		Icon picture;
		if (step == RunProgress.START)
		{
			name = "Start";
			detail = "Get your loadout";
			picture = startPicture();
		}
		else if (patch != null)
		{
			name = patch.getName();
			String statusText = StatusText.detail(patch.getType(), status, tab.crops(), StatusText.now());
			detail = statusText != null ? statusText : patch.getType().getDisplayName();
			detailColour = StatusText.colour(status, Kit.TEXT_DIM);
			picture = tab.patchPicture(patch.getType());
		}
		else
		{
			RunStop stop = run.getStops().get(step);
			name = stop.bank() != null ? stop.bank().getName() : "Unknown stop";
			detail = "Bank";
			picture = tab.bankPicture();
		}
		String count = (step + 1) + " of " + stopCount;
		card.add(heading(picture, name, detail, detailColour, step == RunProgress.START ? "" : count));
		card.add(Box.createVerticalStrut(Kit.GAP));

		Teleport teleport = step >= 0 ? run.getStops().get(step).teleport() : null;
		if (teleport != null)
		{
			card.add(Kit.note("Teleport: " + teleport.spokenName()));
			card.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		}

		if (patch != null)
		{
			addPatchChecklist(card, patch, status);
		}
		else if (loadout != null)
		{
			addLoadoutChecklist(card, step, loadout);
		}

		card.add(Box.createVerticalStrut(Kit.GAP));
		card.add(moveButtons(step, first, stopCount));
		return card;
	}

	private void addPatchChecklist(JPanel card, PatchLocation patch, @Nullable PatchStatus status)
	{
		Set<Task> done = guide.done(patch.getKey());
		if (guide.isWaiting(patch.getKey()))
		{
			JLabel note = Kit.note("Not ready yet");
			note.setForeground(Kit.WARN);
			card.add(note);
			card.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		}
		for (StopTasks.Line task : StopTasks.lines(patch, tab.crops(), status == null ? null : status.getReading(), done))
		{
			card.add(line(task.isDone() ? TICK : BOX, task.getLabel(), null, task.isDone()));
		}
	}

	private void addLoadoutChecklist(JPanel card, int step, Leg loadout)
	{
		Map<Integer, Integer> held = guide.heldForLoadout();
		card.add(new InventoryGrid(loadout, tab.icons(), held));
		card.add(Box.createVerticalStrut(Kit.GAP));
		List<LoadoutItem> missing = LoadoutCheck.missing(loadout.getLoadout(), held);

		boolean gearHeading = false;
		for (LoadoutItem item : loadout.getLoadout())
		{
			if (item.getPlace() != LoadoutItem.Place.WORN)
			{
				continue;
			}
			if (!gearHeading)
			{
				card.add(small("Wear", Kit.TEXT_DIM));
				gearHeading = true;
			}
			boolean on = LoadoutCheck.held(item, held) >= item.getQuantity();
			card.add(line(on ? TICK : BOX, item.getName(), null, on));
		}

		if (missing.isEmpty())
		{
			if (step >= 0 && guide.isBankOpen())
			{
				if (gearHeading)
				{
					card.add(Box.createVerticalStrut(Kit.GAP_SMALL));
				}
				JLabel note = Kit.note("Close the bank to set off.");
				note.setForeground(Kit.GOOD);
				card.add(note);
			}
			return;
		}
		boolean takeHeading = false;
		for (LoadoutItem item : missing)
		{
			if (item.getPlace() == LoadoutItem.Place.WORN)
			{
				continue;
			}
			if (!takeHeading && gearHeading)
			{
				card.add(Box.createVerticalStrut(Kit.GAP_SMALL));
				card.add(small("Take out", Kit.TEXT_DIM));
			}
			takeHeading = true;
			card.add(line(BOX, InventoryGrid.describe(item), null, false));
		}
	}

	private static JComponent heading(Icon picture, String name, String detail, Color detailColour, String count)
	{
		JPanel top = new JPanel(new BorderLayout(8, 0));
		top.setOpaque(false);
		top.setAlignmentX(LEFT_ALIGNMENT);
		top.add(new JLabel(picture), BorderLayout.WEST);

		JPanel words = new JPanel();
		words.setLayout(new BoxLayout(words, BoxLayout.Y_AXIS));
		words.setOpaque(false);
		JLabel nameLabel = new JLabel(name);
		nameLabel.setFont(Kit.BODY);
		nameLabel.setForeground(Kit.TEXT_BRIGHT);
		words.add(nameLabel);
		words.add(small(detail, detailColour));
		words.setMinimumSize(new Dimension(0, words.getPreferredSize().height));
		JPanel middle = new JPanel(new GridBagLayout());
		middle.setOpaque(false);
		GridBagConstraints fill = new GridBagConstraints();
		fill.weightx = 1;
		fill.fill = GridBagConstraints.HORIZONTAL;
		middle.add(words, fill);
		top.add(middle, BorderLayout.CENTER);

		JLabel countLabel = small(count, Kit.TEXT_DIM);
		countLabel.setVerticalAlignment(SwingConstants.TOP);
		top.add(countLabel, BorderLayout.EAST);
		top.setMaximumSize(new Dimension(Integer.MAX_VALUE, top.getPreferredSize().height));
		return top;
	}

	private static JComponent line(Icon icon, String text, @Nullable String count, boolean done)
	{
		JPanel line = new JPanel(new BorderLayout(4, 0));
		line.setOpaque(false);
		line.setAlignmentX(LEFT_ALIGNMENT);
		line.setBorder(javax.swing.BorderFactory.createEmptyBorder(2, 0, 2, 0));
		JLabel words = small(text, done ? Kit.TEXT_DIM : Kit.TEXT_BRIGHT);
		words.setIcon(icon);
		words.setIconTextGap(6);
		line.add(words, BorderLayout.CENTER);
		if (count != null)
		{
			line.add(small(count, Kit.TEXT_DIM), BorderLayout.EAST);
		}
		line.setMaximumSize(new Dimension(Integer.MAX_VALUE, line.getPreferredSize().height));
		return line;
	}

	private JComponent moveButtons(int step, int first, int stopCount)
	{
		JButton back = Kit.withIcon(Kit.secondaryButton("Back"), KitIcons.back(Kit.TEXT));
		back.setEnabled(step > first);
		back.addActionListener(e -> guide.back());

		boolean last = step + 1 >= stopCount;
		JButton next = Kit.primaryButton(last ? "Finish" : "Next");
		if (!last)
		{
			Kit.withIcon(next, KitIcons.forward(Kit.TEXT_BRIGHT));
			next.setHorizontalTextPosition(SwingConstants.LEADING);
		}
		next.addActionListener(e -> guide.next());

		JPanel row = new JPanel(new GridLayout(1, 2, Kit.GAP_SMALL, 0));
		row.setOpaque(false);
		row.setAlignmentX(LEFT_ALIGNMENT);
		row.add(back);
		row.add(next);
		row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Kit.CONTROL_HEIGHT));
		return row;
	}

	private Icon startPicture()
	{
		return tab.icons().get(ItemID.SPADE, RowRenderer.ICON_WIDTH, RowRenderer.ICON_HEIGHT);
	}

	private static JLabel small(String text, Color colour)
	{
		JLabel label = new JLabel(text);
		label.setFont(Kit.SMALL);
		label.setForeground(colour);
		return label;
	}
}
