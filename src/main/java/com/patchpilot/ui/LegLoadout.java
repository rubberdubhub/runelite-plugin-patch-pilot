package com.patchpilot.ui;

import com.patchpilot.data.PatchType;
import com.patchpilot.plan.LoadoutItem;
import com.patchpilot.plan.LoadoutPlanner;
import com.patchpilot.plan.Leg;
import com.patchpilot.setup.RunProfile;
import java.util.Locale;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

class LegLoadout extends JPanel
{
	LegLoadout(RunsTab tab, RunProfile run, Leg leg)
	{
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setOpaque(false);

		add(Kit.viewHeader(() -> tab.showEditor(run.getId()), name(leg)));
		add(Box.createVerticalStrut(Kit.GAP_SMALL));

		JPanel card = Kit.card("Inventory", slotCount(leg));
		card.add(new InventoryGrid(leg, tab.icons()));
		add(card);
		addOthers(tab, leg, LoadoutItem.Place.WORN, "Gear");
		addOthers(tab, leg, LoadoutItem.Place.RUNE_POUCH, "Rune pouch");

		if (!leg.fits())
		{
			add(Box.createVerticalStrut(Kit.GAP_SMALL));
			add(Kit.note(over(leg) + ". Add a bank stop to split this leg."));
		}
	}

	private void addOthers(RunsTab tab, Leg leg, LoadoutItem.Place place, String heading)
	{
		JPanel card = null;
		for (LoadoutItem item : leg.getLoadout())
		{
			if (item.getPlace() != place)
			{
				continue;
			}
			if (card == null)
			{
				add(Box.createVerticalStrut(Kit.GAP));
				card = Kit.card(heading);
				add(card);
			}
			else
			{
				card.add(Box.createVerticalStrut(Kit.GAP_SMALL));
			}
			card.add(Kit.row(tab.icons().get(item.getItemId(), RowRenderer.ICON_WIDTH, RowRenderer.ICON_HEIGHT),
				InventoryGrid.describe(item), ""));
		}
	}

	static String name(Leg leg)
	{
		if (leg.atStart())
		{
			return "Start";
		}
		return leg.getBank() != null ? leg.getBank().getName() : "Unknown bank";
	}

	static String summary(Leg leg)
	{
		if (!leg.getMissingCrops().isEmpty())
		{
			return "Choose a " + lower(leg.getMissingCrops().iterator().next()) + " crop";
		}
		if (!leg.fits())
		{
			return over(leg);
		}
		int patches = leg.getPatches().size();
		if (patches == 0)
		{
			return "Teleport to the bank";
		}
		return patches + (patches == 1 ? " patch" : " patches");
	}

	static JLabel slotCount(Leg leg)
	{
		JLabel count = new JLabel(leg.slots() + " / " + LoadoutPlanner.INVENTORY_SLOTS);
		count.setFont(Kit.SMALL);
		count.setForeground(leg.fits() ? Kit.TEXT_DIM : Kit.BAD);
		return count;
	}

	private static String over(Leg leg)
	{
		int over = leg.slots() - LoadoutPlanner.INVENTORY_SLOTS;
		return over + (over == 1 ? " slot over" : " slots over");
	}

	private static String lower(PatchType type)
	{
		return type.getDisplayName().toLowerCase(Locale.ROOT);
	}
}
