package com.patchpilot.ui;

import com.patchpilot.data.Teleport;
import com.patchpilot.data.TeleportCatalog;
import com.patchpilot.setup.RunProfile;
import com.patchpilot.setup.RunStop;
import java.awt.Component;
import java.awt.Graphics;
import javax.annotation.Nullable;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import net.runelite.api.coords.WorldPoint;

class TeleportPicker extends JPanel
{
	private static final Icon NO_PICTURE = new Icon()
	{
		@Override
		public void paintIcon(Component c, Graphics g, int x, int y)
		{
		}

		@Override
		public int getIconWidth()
		{
			return RowRenderer.ICON_WIDTH;
		}

		@Override
		public int getIconHeight()
		{
			return RowRenderer.ICON_HEIGHT;
		}
	};

	private final RunsTab tab;
	private final RunProfile run;
	private final int index;

	TeleportPicker(RunsTab tab, RunProfile run, int index)
	{
		this.tab = tab;
		this.run = run;
		this.index = index;
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setOpaque(false);

		RunStop stop = run.getStops().get(index);
		String place = stop.patch() != null ? stop.patch().getName()
			: stop.bank() != null ? stop.bank().getName() : "Unknown stop";
		add(Kit.viewHeader(() -> tab.showEditor(run.getId()), place));
		add(Box.createVerticalStrut(Kit.GAP_SMALL));

		WorldPoint location = stop.location();
		if (location == null)
		{
			add(Kit.note("This stop is from a newer version of Patch Pilot."));
			return;
		}
		Teleport current = stop.teleport();
		add(choice(NO_PICTURE, "No teleport", "Walk there", current == null, null));
		for (Teleport teleport : TeleportCatalog.near(location))
		{
			add(Box.createVerticalStrut(Kit.GAP_SMALL));
			add(choice(tab.teleportPicture(teleport), teleport.getName(), detail(teleport, location),
				teleport.equals(current), teleport.getKey()));
		}
	}

	private ListRow choice(Icon picture, String name, String detail, boolean chosen, @Nullable String choice)
	{
		JLabel tick = new JLabel(chosen ? KitIcons.tick(Kit.GOOD) : null);
		tick.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
		ListRow row = Kit.row(picture, name, detail, tick);
		row.pinActions();
		row.onClick(() -> pick(choice));
		return row;
	}

	private void pick(@Nullable String choice)
	{
		run.setTeleport(index, choice);
		tab.save();
		tab.showEditor(run.getId());
	}

	static String detail(Teleport teleport, WorldPoint place)
	{
		int tiles = TeleportCatalog.distance(teleport, place);
		return (tiles == 1 ? "1 tile" : tiles + " tiles") + " away";
	}
}
