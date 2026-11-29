package com.patchpilot.ui;

import com.patchpilot.guide.RunGuide;
import com.patchpilot.setup.SetupStore;
import com.patchpilot.status.StatusSource;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.materialtabs.MaterialTab;
import net.runelite.client.ui.components.materialtabs.MaterialTabGroup;

public class PatchPilotPanel extends PluginPanel
{
	private static final int STATUS_REFRESH_MILLIS = 30_000;

	private final CropsTab cropsTab;
	private final RunsTab runsTab;
	private final StatusTab statusTab;
	private final Timer statusTimer;

	public PatchPilotPanel(SetupStore store, RunGuide guide, StatusSource statuses, ItemManager itemManager,
		SpriteManager spriteManager, ClientThread clientThread)
	{
		setLayout(new BorderLayout());
		setBackground(Kit.PAGE);

		JPanel display = new JPanel(new BorderLayout());
		display.setOpaque(false);

		MaterialTabGroup tabs = tabGroup(display);

		GameIcons icons = new GameIcons(itemManager, spriteManager, clientThread, this);
		cropsTab = new CropsTab(store::loadCropSetup, store::saveCropSetup, icons);
		MaterialTab crops = new MaterialTab("Crops", tabs, cropsTab);
		runsTab = new RunsTab(store::loadRuns, store::saveRuns, store::loadCropSetup, icons, guide, statuses,
			store::loadFoldedShopping, store::saveFoldedShopping);
		MaterialTab runs = new MaterialTab("Runs", tabs, runsTab);
		runs.setOnSelectEvent(() ->
		{
			runsTab.refreshView();
			return true;
		});
		statusTab = new StatusTab(statuses, store::loadCropSetup, icons, store::loadClosedStatus,
			store::saveClosedStatus);
		MaterialTab patches = new MaterialTab("Status", tabs, statusTab);
		patches.setOnSelectEvent(() ->
		{
			statusTab.refresh();
			return true;
		});
		tabs.addTab(crops);
		tabs.addTab(runs);
		tabs.addTab(patches);
		tabs.select(guide.progress() != null ? runs : crops);

		add(header(tabs), BorderLayout.NORTH);
		add(display, BorderLayout.CENTER);

		statusTimer = new Timer(STATUS_REFRESH_MILLIS, e -> refreshStatus());
		statusTimer.start();
	}

	static MaterialTabGroup tabGroup(JPanel display)
	{
		MaterialTabGroup tabs = new MaterialTabGroup(display);
		tabs.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
		tabs.setBorder(new EmptyBorder(0, 0, 8, 0));
		return tabs;
	}

	static JPanel header(MaterialTabGroup tabs)
	{
		JLabel title = Kit.heading("Patch Pilot");
		title.setForeground(Kit.TEXT_BRIGHT);
		title.setBorder(new EmptyBorder(0, 0, 8, 0));

		JPanel header = new JPanel(new BorderLayout());
		header.setOpaque(false);
		header.add(title, BorderLayout.NORTH);
		header.add(tabs, BorderLayout.SOUTH);
		return header;
	}

	public void refreshStatus()
	{
		if (!isShowing())
		{
			return;
		}
		if (statusTab.isShowing())
		{
			statusTab.refresh();
		}
		runsTab.refreshStatus();
	}

	public void patchesSeen()
	{
		if (isShowing() && statusTab.isShowing())
		{
			statusTab.refresh();
		}
		runsTab.refreshOpenRun();
	}

	public void stop()
	{
		statusTimer.stop();
	}

	public void characterChanged()
	{
		cropsTab.reload();
		runsTab.refreshView();
		statusTab.refresh();
	}

	public void reload()
	{
		cropsTab.reload();
		runsTab.reload();
	}
}
