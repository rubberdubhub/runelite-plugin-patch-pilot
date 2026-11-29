package com.patchpilot.ui;

import com.patchpilot.data.Bank;
import com.patchpilot.data.Crop;
import com.patchpilot.data.CropCatalog;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.data.PatchType;
import com.patchpilot.data.SpellIcons;
import com.patchpilot.data.Teleport;
import com.patchpilot.guide.RunGuide;
import com.patchpilot.plan.LoadoutPlanner;
import com.patchpilot.plan.Leg;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.setup.RunProfile;
import com.patchpilot.setup.RunProgress;
import com.patchpilot.setup.RunStop;
import com.patchpilot.setup.SavedRuns;
import com.patchpilot.status.PatchStatus;
import com.patchpilot.status.StatusSource;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import net.runelite.api.gameval.ItemID;

class RunsTab extends JPanel
{
	private final Supplier<SavedRuns> loadRuns;
	private final Consumer<SavedRuns> saveRuns;
	private final Supplier<CropSetup> loadCrops;
	private final IconSource icons;
	private final RunGuide guide;
	private final StatusSource statuses;
	private final Supplier<Set<String>> loadFolded;
	private final Consumer<Set<String>> saveFolded;
	private SavedRuns runs;
	private Showing showing = Showing.OTHER;
	private int shownStep = Integer.MIN_VALUE;
	@Nullable
	private String shownRunId;
	private static final int PEEK_ABOVE = 30;
	private CropSetup crops;
	@Nullable
	private Supplier<JComponent> current;
	@Nullable
	private String renamingId;
	@Nullable
	private String expandedId;
	@Nullable
	private String listedWhileDoing;

	private enum Showing
	{
		LIST,
		RUN,
		OTHER
	}

	RunsTab(Supplier<SavedRuns> loadRuns, Consumer<SavedRuns> saveRuns, Supplier<CropSetup> loadCrops,
		IconSource icons, RunGuide guide, StatusSource statuses, Supplier<Set<String>> loadFolded,
		Consumer<Set<String>> saveFolded)
	{
		this.loadRuns = loadRuns;
		this.saveRuns = saveRuns;
		this.loadCrops = loadCrops;
		this.icons = icons;
		this.guide = guide;
		this.statuses = statuses;
		this.loadFolded = loadFolded;
		this.saveFolded = saveFolded;
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setOpaque(false);
		guide.onChange(() -> SwingUtilities.invokeLater(this::guideChanged));
		guide.onStockChange(() -> SwingUtilities.invokeLater(this::refreshOpenRun));
		reload();
	}

	void reload()
	{
		runs = loadRuns.get();
		if (guide.progress() != null)
		{
			showRun();
		}
		else
		{
			showList();
		}
	}

	private void guideChanged()
	{
		RunProgress progress = guide.progress();
		if (showing == Showing.RUN
			|| showing == Showing.LIST && progress != null && !progress.getRunId().equals(listedWhileDoing))
		{
			showRun();
		}
		else if (showing == Showing.LIST)
		{
			refreshList();
		}
	}

	private void refreshList()
	{
		if (renamingId == null)
		{
			show(Showing.LIST, this::listView, false);
		}
	}

	void toggle(String runId)
	{
		expandedId = runId.equals(expandedId) ? null : runId;
		renamingId = null;
		JComponent[] opened = new JComponent[1];
		show(Showing.LIST, () -> listView(opened), false);
		SwingUtilities.invokeLater(() -> scrollTo(opened[0]));
	}

	private void scrollTo(@Nullable JComponent card)
	{
		JViewport viewport = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, this);
		if (card == null || !card.isShowing() || viewport == null)
		{
			return;
		}
		Rectangle area = SwingUtilities.convertRectangle(card.getParent(), card.getBounds(), this);
		area.height = Math.min(area.height, viewport.getExtentSize().height);
		scrollRectToVisible(area);
	}

	Set<String> foldedGroups()
	{
		return loadFolded.get();
	}

	void saveFoldedGroups(Set<String> folded)
	{
		saveFolded.accept(folded);
		refreshList();
	}

	SavedRuns runs()
	{
		return runs;
	}

	void save()
	{
		saveRuns.accept(runs);
		guide.refresh();
	}

	RunGuide guide()
	{
		return guide;
	}

	void refreshView()
	{
		if (showing == Showing.RUN)
		{
			showRun();
		}
		else if (current != null)
		{
			show(showing, current, false);
		}
	}

	void refreshStatus()
	{
		if (showing == Showing.RUN)
		{
			showRun();
		}
		else
		{
			refreshOpenRun();
		}
	}

	void refreshOpenRun()
	{
		if (showing == Showing.LIST && expandedId != null)
		{
			refreshList();
		}
	}

	StatusSource statuses()
	{
		return statuses;
	}

	IconSource icons()
	{
		return icons;
	}

	CropSetup crops()
	{
		return crops;
	}

	Icon patchPicture(PatchType type)
	{
		Crop crop = crops.crop(type);
		if (crop == null)
		{
			crop = CropCatalog.crops(type).get(0);
		}
		return icons.get(crop.getProduceItemId(), RowRenderer.ICON_WIDTH, RowRenderer.ICON_HEIGHT);
	}

	Icon teleportPicture(Teleport teleport)
	{
		int spell = SpellIcons.of(teleport);
		if (spell >= 0)
		{
			return icons.sprite(spell, RowRenderer.ICON_WIDTH, RowRenderer.ICON_HEIGHT);
		}
		int itemId = teleport.isFairyRing() ? ItemID.LEAGUE_TRAILBLAZER_FAIRYS_FLIGHT_TELEPORT
			: teleport.getKind() == Teleport.Kind.NONE ? ItemID.SPIRIT_TREE_DUMMY
			: teleport.pictureItemId();
		return icons.get(itemId, RowRenderer.ICON_WIDTH, RowRenderer.ICON_HEIGHT);
	}

	Icon bankPicture()
	{
		return icons.get(ItemID.COINS_10000, RowRenderer.ICON_WIDTH, RowRenderer.ICON_HEIGHT);
	}

	void showList()
	{
		renamingId = null;
		RunProgress progress = guide.progress();
		listedWhileDoing = progress == null ? null : progress.getRunId();
		show(Showing.LIST, this::listView);
	}

	void showRun()
	{
		RunProgress progress = guide.progress();
		RunProfile run = progress == null ? null : runs.find(progress.getRunId());
		if (run == null || progress.getStop() >= run.getStops().size())
		{
			showList();
			return;
		}
		boolean scroll = showing != Showing.RUN || progress.getStop() != shownStep || !run.getId().equals(shownRunId);
		shownStep = progress.getStop();
		shownRunId = run.getId();
		RunView[] view = new RunView[1];
		show(Showing.RUN, () -> view[0] = new RunView(this, run, progress), false);
		if (scroll)
		{
			SwingUtilities.invokeLater(() -> scrollToCurrent(view[0]));
		}
	}

	private void scrollToCurrent(@Nullable RunView view)
	{
		JComponent card = view == null ? null : view.currentCard();
		JViewport viewport = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, this);
		if (card == null || !card.isShowing() || viewport == null)
		{
			return;
		}
		Rectangle area = SwingUtilities.convertRectangle(card.getParent(), card.getBounds(), this);
		area.y = Math.max(0, area.y - PEEK_ABOVE);
		area.height = viewport.getExtentSize().height;
		scrollRectToVisible(area);
	}

	void startRun(RunProfile run)
	{
		if (!guide.isDoing(run.getId()))
		{
			RunProfile other = guide.run();
			if (other != null)
			{
				int answer = JOptionPane.showConfirmDialog(this,
					"End \"" + other.getName() + "\" and start \"" + run.getName() + "\"?",
					"Start run", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
				if (answer != JOptionPane.OK_OPTION)
				{
					return;
				}
			}
			guide.start(run.getId());
			if (!guide.isDoing(run.getId()))
			{
				JOptionPane.showMessageDialog(this,
					"Every patch on this run is still growing, so there's nothing to do yet.",
					"Start run", JOptionPane.INFORMATION_MESSAGE);
				refreshView();
				return;
			}
		}
		showRun();
	}

	ListRow stopRow(RunStop stop, JComponent... buttons)
	{
		PatchLocation patch = stop.patch();
		Bank bank = stop.bank();
		if (patch != null)
		{
			return Kit.row(patchPicture(patch.getType()), patch.getName(), patch.getType().getDisplayName(), buttons);
		}
		return otherStopRow(stop, bank, buttons);
	}

	ListRow stopRowWithTeleport(RunStop stop, JComponent... buttons)
	{
		Teleport teleport = stop.teleport();
		PatchLocation patch = stop.patch();
		Bank bank = stop.bank();
		if (patch == null && bank == null)
		{
			return stopRow(stop, buttons);
		}
		String detail = teleport == null ? "Click to set teleport" : teleport.shortName();
		if (patch != null)
		{
			return Kit.row(patchPicture(patch.getType()), patch.getName(), detail, buttons);
		}
		return Kit.row(bankPicture(), bank.getName(), detail, buttons);
	}

	ListRow stopRowWithStatus(RunStop stop, JComponent... buttons)
	{
		PatchLocation patch = stop.patch();
		if (patch == null)
		{
			return stopRow(stop, buttons);
		}
		PatchStatus status = statuses.status(patch);
		String detail = StatusText.detail(patch.getType(), status, crops(), StatusText.now());
		if (detail == null)
		{
			return stopRow(stop, buttons);
		}
		ListRow row = Kit.row(patchPicture(patch.getType()), patch.getName(), detail, buttons);
		row.setDetailColor(StatusText.colour(status, Kit.TEXT_DIM));
		return row;
	}

	private ListRow otherStopRow(RunStop stop, Bank bank, JComponent... buttons)
	{
		if (bank != null)
		{
			return Kit.row(bankPicture(), bank.getName(), "Bank", buttons);
		}
		return Kit.row(null, "Unknown stop", stop.getKey(), buttons);
	}

	void showEditor(String runId)
	{
		showEditor(runId, false);
	}

	void showEditor(String runId, boolean renaming)
	{
		expandedId = runId;
		RunProfile run = runs.find(runId);
		if (run == null)
		{
			showList();
			return;
		}
		show(Showing.OTHER, () -> new RunEditor(this, run, renaming));
	}

	void showAddMenu(String runId)
	{
		RunProfile run = runs.find(runId);
		show(Showing.OTHER, () -> run == null ? listView() : new AddMenu(this, run));
	}

	void showAddPatches(String runId, PatchType type)
	{
		RunProfile run = runs.find(runId);
		show(Showing.OTHER, () -> run == null ? listView() : new AddPatches(this, run, type));
	}

	void showBankPicker(String runId)
	{
		RunProfile run = runs.find(runId);
		show(Showing.OTHER, () -> run == null ? listView() : new BankPicker(this, run));
	}

	void showTeleportPicker(String runId, int stopIndex)
	{
		RunProfile run = runs.find(runId);
		show(Showing.OTHER, () -> run == null ? listView()
			: stopIndex < run.getStops().size() ? new TeleportPicker(this, run, stopIndex)
			: new RunEditor(this, run, false));
	}

	void showLeg(String runId, int legIndex)
	{
		RunProfile run = runs.find(runId);
		show(Showing.OTHER, () ->
		{
			if (run == null)
			{
				return listView();
			}
			List<Leg> legs = LoadoutPlanner.plan(run, crops);
			return legIndex < legs.size() ? new LegLoadout(this, run, legs.get(legIndex)) : new RunEditor(this, run, false);
		});
	}

	void startRename(String runId)
	{
		renamingId = runId;
		expandedId = runId;
		show(Showing.LIST, this::listView, false);
	}

	private void show(Showing kind, Supplier<JComponent> makeView)
	{
		show(kind, makeView, true);
	}

	private void show(Showing kind, Supplier<JComponent> makeView, boolean toTop)
	{
		showing = kind;
		guide.setShoppingRun(kind == Showing.RUN ? null : expandedId);
		current = makeView;
		crops = loadCrops.get();
		JComponent view = makeView.get();
		removeAll();
		view.setAlignmentX(LEFT_ALIGNMENT);
		add(view);
		revalidate();
		repaint();
		if (toTop)
		{
			SwingUtilities.invokeLater(() -> scrollRectToVisible(new Rectangle(0, 0, 1, 1)));
		}
	}

	private JComponent listView()
	{
		return listView(new JComponent[1]);
	}

	private JComponent listView(JComponent[] opened)
	{
		JPanel list = new JPanel();
		list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
		list.setOpaque(false);

		JButton newRun = Kit.withIcon(Kit.secondaryButton("New run"), KitIcons.plus(Kit.TEXT));
		newRun.setMaximumSize(new Dimension(Integer.MAX_VALUE, Kit.CONTROL_HEIGHT));
		newRun.addActionListener(e ->
		{
			RunProfile run = runs.create("New run");
			save();
			showEditor(run.getId(), true);
		});
		list.add(newRun);
		list.add(Box.createVerticalStrut(Kit.GAP));

		List<RunProfile> all = runs.getRuns();
		if (all.isEmpty())
		{
			list.add(Kit.note("No runs yet."));
		}
		for (RunProfile run : all)
		{
			if (run.getId().equals(expandedId))
			{
				opened[0] = RunCard.open(this, run, run.getId().equals(renamingId));
				list.add(opened[0]);
			}
			else
			{
				list.add(RunCard.closed(this, run));
			}
			list.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		}
		return list;
	}

	void duplicate(RunProfile run)
	{
		runs.duplicate(run);
		save();
		refreshList();
	}

	JComponent renameField(RunProfile run)
	{
		JComponent field = Kit.renameField(run.getName(), "Run name", name ->
		{
			runs.rename(run, name);
			save();
			showList();
		}, this::showList);
		field.setFont(Kit.BODY);
		return field;
	}

	void confirmDelete(RunProfile run)
	{
		int answer = JOptionPane.showConfirmDialog(this,
			"Delete \"" + run.getName() + "\"? This can't be undone.",
			"Delete run", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
		if (answer == JOptionPane.OK_OPTION)
		{
			runs.delete(run.getId());
			save();
			showList();
		}
	}
}
