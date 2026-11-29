package com.patchpilot.ui;

import com.patchpilot.data.Crop;
import com.patchpilot.data.CropCatalog;
import com.patchpilot.data.Gear;
import com.patchpilot.data.PatchCatalog;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.data.PatchType;
import com.patchpilot.guide.RunGuide;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.setup.PlayerFacts;
import com.patchpilot.setup.RunProfile;
import com.patchpilot.setup.RunProgress;
import com.patchpilot.setup.RunStop;
import com.patchpilot.setup.SavedRuns;
import com.patchpilot.status.CropState;
import com.patchpilot.status.PatchReading;
import com.patchpilot.status.PatchStatus;
import com.patchpilot.status.Plant;
import com.patchpilot.status.StatusSource;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntToLongFunction;
import javax.imageio.ImageIO;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.materialtabs.MaterialTab;
import net.runelite.client.ui.components.materialtabs.MaterialTabGroup;
import net.runelite.client.ui.laf.RuneLiteLAF;

public class PanelPreview
{
	private static final int SCALE = 2;
	private static final IconSource PLACEHOLDERS = new IconSource()
	{
		@Override
		public ImageIcon get(int itemId, int width, int height)
		{
			return placeholder(width, height, width < 20 ? new Color(0xC8783C) : new Color(0x6E8F4E));
		}

		@Override
		public ImageIcon sprite(int spriteId, int width, int height)
		{
			BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
			Graphics2D g = image.createGraphics();
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.setColor(new Color(0x4A78C8));
			g.fillOval(0, 0, width, height);
			g.dispose();
			return new ImageIcon(image);
		}

		@Override
		public <T> void withPrices(Function<IntToLongFunction, T> work, Consumer<T> then)
		{
			Map<Integer, Long> prices = new HashMap<>();
			prices.put(ItemID.RANARR_SEED, 42_000L);
			prices.put(ItemID.UNIDENTIFIED_RANARR, 7_200L);
			prices.put(ItemID.BUCKET_ULTRACOMPOST, 1_400L);
			prices.put(ItemID.PLANTPOT_MAGIC_TREE_SAPLING, 95_000L);
			prices.put(ItemID.COCONUT, 900L);
			prices.put(ItemID.PLANTPOT_DRAGONFRUIT_SAPLING, 60_000L);
			prices.put(ItemID.DRAGONFRUIT, 3_000L);
			then.accept(work.apply(itemId -> prices.getOrDefault(itemId, 0L)));
		}
	};

	private static final StatusSource STATUSES = new StatusSource()
	{
		@Override
		public PatchStatus status(PatchLocation patch)
		{
			long now = Instant.now().getEpochSecond();
			switch (patch.getType())
			{
				case HERB:
					switch (patch.getName().length() % 5)
					{
						case 0:
							return PatchStatus.of(PatchStatus.Kind.READY, Plant.RANARR, 0);
						case 1:
							return PatchStatus.of(PatchStatus.Kind.GROWING, Plant.RANARR, now + 35 * 60);
						case 2:
							return PatchStatus.of(PatchStatus.Kind.DISEASED, Plant.SNAPDRAGON, 0);
						case 3:
							return PatchStatus.of(PatchStatus.Kind.EMPTY, null, 0);
						default:
							return PatchStatus.of(PatchStatus.Kind.GROWING, Plant.TORSTOL, now + 75 * 60 + 30);
					}
				case ALLOTMENT:
					return PatchStatus.of(PatchStatus.Kind.GROWING, Plant.SNAPE_GRASS, now + 50 * 60);
				case FLOWER:
					return PatchStatus.of(PatchStatus.Kind.READY, Plant.WHITE_LILY, 0);
				case TREE:
					return PatchStatus.of(PatchStatus.Kind.GROWING, Plant.MAGIC, now + 6 * 3600 + 20 * 60);
				case FRUIT_TREE:
					switch (patch.getKey())
					{
						case "fruit_tree_brimhaven":
							return new PatchStatus(PatchStatus.Kind.READY, Plant.DRAGONFRUIT, 0,
								new PatchReading(Plant.DRAGONFRUIT, CropState.HARVESTABLE, 6));
						case "fruit_tree_catherby":
							return new PatchStatus(PatchStatus.Kind.READY, Plant.DRAGONFRUIT, 0,
								new PatchReading(Plant.DRAGONFRUIT, CropState.HARVESTABLE, 0));
						default:
							return PatchStatus.of(PatchStatus.Kind.READY, Plant.DRAGONFRUIT, 0);
					}
				case HARDWOOD_TREE:
					return PatchStatus.of(PatchStatus.Kind.GROWING, Plant.MAHOGANY, now + 2 * 86400 + 5 * 3600);
				default:
					return PatchStatus.unknown();
			}
		}

		@Override
		public boolean isComposted(PatchLocation patch)
		{
			return false;
		}

		@Override
		public boolean isProtected(PatchLocation patch)
		{
			return false;
		}

		@Override
		public boolean hasCharacter()
		{
			return true;
		}

		@Override
		public String problem()
		{
			return null;
		}
	};

	private static final StatusSource RUN_STATUSES = new StatusSource()
	{
		@Override
		public PatchStatus status(PatchLocation patch)
		{
			if (patch.getKey().equals("herb_civitas_illa_fortis"))
			{
				return new PatchStatus(PatchStatus.Kind.EMPTY, null, 0,
					new PatchReading(Plant.WEEDS, CropState.GROWING, 0));
			}
			return STATUSES.status(patch);
		}

		@Override
		public boolean isComposted(PatchLocation patch)
		{
			return false;
		}

		@Override
		public boolean isProtected(PatchLocation patch)
		{
			return false;
		}

		@Override
		public boolean hasCharacter()
		{
			return true;
		}

		@Override
		public String problem()
		{
			return null;
		}
	};

	public static void main(String[] args) throws Exception
	{
		File out = new File(args.length > 0 ? args[0] : "build/preview");
		out.mkdirs();
		SwingUtilities.invokeAndWait(() ->
		{
			try
			{
				RuneLiteLAF.setup();
				drawAll(out);
			}
			catch (Exception e)
			{
				throw new IllegalStateException(e);
			}
		});
		System.out.println("Wrote previews to " + out.getAbsolutePath());
		System.exit(0);
	}

	private static void drawAll(File out) throws Exception
	{
		save(sidebar(kitGallery()), new File(out, "kit.png"));
		save(sidebar(header()), new File(out, "header.png"));
		save(sidebar(cropsTab()), new File(out, "crops.png"));
		save(sidebar(runsList()), new File(out, "runs.png"));
		save(sidebar(runsOpen(false, new HashSet<>())), new File(out, "runs-open.png"));
		save(sidebar(runsOpen(true, new HashSet<>())), new File(out, "runs-open-bank.png"));
		save(sidebar(runsNothingToBuy()), new File(out, "runs-open-nothing.png"));
		save(sidebar(runsOpen(true, new HashSet<>(Arrays.asList("PLANT", "PAYMENTS", "OTHER")))),
			new File(out, "runs-open-folded.png"));
		save(sidebar(new RunsTab(SavedRuns::new, r ->
		{
		}, CropSetup::new, PLACEHOLDERS, guide(SavedRuns::new), STATUSES, HashSet::new, folded ->
		{
		})), new File(out, "runs-empty.png"));
		save(sidebar(runEditor()), new File(out, "run-editor.png"));
		save(sidebar(runEditorDragging()), new File(out, "run-editor-drag.png"));
		save(sidebar(addMenu()), new File(out, "add-menu.png"));
		save(sidebar(addPatches()), new File(out, "add-patches.png"));
		save(sidebar(bankPicker()), new File(out, "bank-picker.png"));
		save(sidebar(teleportPicker()), new File(out, "teleport-picker.png"));
		save(sidebar(runEditor(1)), new File(out, "run-editor-trees.png"));
		save(sidebar(runViewStart()), new File(out, "run-view-start.png"));
		save(sidebar(runViewPatch()), new File(out, "run-view.png"));
		save(sidebar(runViewBank()), new File(out, "run-view-bank.png"));
		save(sidebar(new StatusTab(STATUSES, PanelPreview::sampleCrops, PLACEHOLDERS,
			() -> new HashSet<>(Arrays.asList("FLOWER", "HARDWOOD_TREE")), closed ->
		{
		})), new File(out, "status.png"));
		save(sidebar(legLoadout(0, 0)), new File(out, "leg-loadout-herbs.png"));
		save(sidebar(legLoadout(1, 1)), new File(out, "leg-loadout-fruit.png"));
		save(sidebar(overfullLeg()), new File(out, "leg-loadout-over.png"));
	}

	private static JComponent cropsTab()
	{
		CropSetup setup = new CropSetup();
		setup.choice(PatchType.HERB).setCrop("ranarr");
		setup.choice(PatchType.TREE).setCrop("magic");
		setup.choice(PatchType.FRUIT_TREE).setCrop("dragonfruit");
		setup.choice(PatchType.FRUIT_TREE).setHarvest(false);
		PlayerFacts facts = new PlayerFacts();
		facts.setBankSeen(true);
		facts.setOwned(new HashSet<>(Arrays.asList(ItemID.DIVINE_RUNE_POUCH, ItemID.FAIRY_ENCHANTED_SECATEURS,
			ItemID.TITHE_REWARD_HAT_MALE, ItemID.TITHE_REWARD_TORSO_MALE, ItemID.TITHE_REWARD_LEGS_MALE,
			ItemID.TITHE_REWARD_FEET_MALE, ItemID.GRACEFUL_CAPE, ItemID.GRACEFUL_GLOVES, ItemID.GRACEFUL_BOOTS)));
		facts.setWithLeprechaun(new HashSet<>(Arrays.asList(ItemID.SPADE, ItemID.RAKE)));
		setup.setFacts(facts);
		return new CropsTab(() -> setup, s ->
		{
		}, PLACEHOLDERS);
	}

	private static CropSetup sampleCrops()
	{
		CropSetup setup = new CropSetup();
		setup.choice(PatchType.HERB).setCrop("ranarr");
		setup.choice(PatchType.ALLOTMENT).setCrop("snape_grass");
		setup.choice(PatchType.FLOWER).setCrop("white_lily");
		setup.choice(PatchType.TREE).setCrop("magic");
		setup.choice(PatchType.FRUIT_TREE).setCrop("dragonfruit");
		PlayerFacts facts = new PlayerFacts();
		facts.setBankSeen(true);
		Set<Integer> owned = new HashSet<>(Arrays.asList(ItemID.BH_RUNE_POUCH, ItemID.FAIRY_ENCHANTED_SECATEURS));
		for (Gear.Piece piece : Gear.GRACEFUL.getPieces())
		{
			owned.add(piece.getItemId());
		}
		facts.setOwned(owned);
		setup.setFacts(facts);
		return setup;
	}

	private static SavedRuns sampleRuns()
	{
		SavedRuns runs = new SavedRuns();
		RunProfile herbs = runs.create("Herb run");
		for (PatchLocation patch : PatchCatalog.ofType(PatchType.HERB))
		{
			herbs.add(RunStop.patch(patch.getKey()));
		}
		herbs.add(RunStop.bank("seers_village"));
		herbs.move(herbs.getStops().size() - 1, 5);
		herbs.setTeleport(0, "ardougne_cloak_ardougne_farm");
		herbs.setTeleport(1, "camelot_teleport");
		herbs.setTeleport(2, "civitas_illa_fortis_tablet");
		herbs.setTeleport(4, "skills_necklace_farming_guild");
		herbs.setTeleport(8, "ectophial");
		RunProfile trees = runs.create("Trees and fruit trees");
		for (PatchLocation patch : PatchCatalog.ofType(PatchType.TREE))
		{
			trees.add(RunStop.patch(patch.getKey()));
		}
		trees.add(RunStop.bank("varrock_west"));
		for (PatchLocation patch : PatchCatalog.ofType(PatchType.FRUIT_TREE))
		{
			trees.add(RunStop.patch(patch.getKey()));
		}
		trees.add(RunStop.bank("catherby"));
		runs.create("New run");
		return runs;
	}

	private static RunsTab runsTab(SavedRuns runs)
	{
		return new RunsTab(() -> runs, r ->
		{
		}, PanelPreview::sampleCrops, PLACEHOLDERS, guide(() -> runs), STATUSES, HashSet::new, folded ->
		{
		});
	}

	private static RunGuide guide(java.util.function.Supplier<SavedRuns> runs)
	{
		return guide(runs, STATUSES);
	}

	private static RunGuide guide(java.util.function.Supplier<SavedRuns> runs, StatusSource statuses)
	{
		return new RunGuide(runs, PanelPreview::sampleCrops, statuses, progress ->
		{
		});
	}

	private static JComponent runView(int stop, Map<String, List<String>> done, Map<Integer, Integer> held,
		boolean bankOpen)
	{
		SavedRuns runs = sampleRuns();
		RunGuide guide = guide(() -> runs, RUN_STATUSES);
		RunProgress progress = new RunProgress(runs.getRuns().get(0).getId(), stop);
		progress.setStartedAt(Instant.now().getEpochSecond());
		progress.done().putAll(done);
		guide.restore(progress);
		guide.setBankOpen(bankOpen);
		guide.setHeld(held);
		return new RunsTab(() -> runs, r ->
		{
		}, PanelPreview::sampleCrops, PLACEHOLDERS, guide, RUN_STATUSES, HashSet::new, folded ->
		{
		});
	}

	private static JComponent runViewStart()
	{
		Map<Integer, Integer> held = new HashMap<>();
		held.put(ItemID.SPADE, 1);
		held.put(ItemID.RAKE, 1);
		held.put(ItemID.RANARR_SEED, 5);
		held.put(ItemID.BUCKET_ULTRACOMPOST, 2);
		return runView(RunProgress.START, new HashMap<>(), held, false);
	}

	private static JComponent runViewPatch()
	{
		Map<String, List<String>> done = new HashMap<>();
		done.put("herb_ardougne", Arrays.asList("HARVEST", "COMPOST", "PLANT"));
		done.put("herb_catherby", Arrays.asList("COMPOST", "PLANT"));
		done.put("herb_civitas_illa_fortis", Arrays.asList("HARVEST"));
		return runView(2, done, new HashMap<>(), false);
	}

	private static JComponent runViewBank()
	{
		Map<String, List<String>> done = new HashMap<>();
		for (String key : new String[]{"herb_ardougne", "herb_catherby", "herb_civitas_illa_fortis", "herb_falador",
			"herb_farming_guild"})
		{
			done.put(key, Arrays.asList("HARVEST", "COMPOST", "PLANT"));
		}
		Map<Integer, Integer> held = new HashMap<>();
		held.put(ItemID.SPADE, 1);
		held.put(ItemID.RAKE, 1);
		held.put(ItemID.DIBBER, 1);
		return runView(5, done, held, true);
	}

	private static JComponent runsList()
	{
		SavedRuns runs = sampleRuns();
		RunsTab tab = runsTab(runs);
		tab.startRename(runs.getRuns().get(2).getId());
		return tab;
	}

	private static JComponent runsOpen(boolean bankOpen, Set<String> folded)
	{
		SavedRuns runs = sampleRuns();
		RunProfile all = runs.create("Everything");
		for (PatchLocation patch : PatchCatalog.all())
		{
			all.add(RunStop.patch(patch.getKey()));
		}
		all.setTeleport(0, "ardougne_tablet");
		all.setTeleport(1, "camelot_teleport");
		all.setTeleport(2, "civitas_illa_fortis_tablet");
		RunGuide guide = guide(() -> runs);
		Map<Integer, Integer> stock = new HashMap<>();
		stock.put(ItemID.RANARR_SEED, 400);
		stock.put(ItemID.SNAPE_GRASS_SEED, 25);
		stock.put(ItemID.PLANTPOT_MAGIC_TREE_SAPLING, 3);
		stock.put(ItemID.COCONUT, 1_200);
		stock.put(ItemID.BUCKET_ULTRACOMPOST, 12);
		stock.put(ItemID.LAWRUNE, 90);
		guide.setStock(bankOpen ? stock : null);
		RunsTab tab = new RunsTab(() -> runs, r ->
		{
		}, PanelPreview::sampleCrops, PLACEHOLDERS, guide, STATUSES, () -> folded, f ->
		{
		});
		tab.toggle(all.getId());
		return tab;
	}

	private static JComponent runsNothingToBuy()
	{
		SavedRuns runs = sampleRuns();
		RunProfile growing = runs.create("All growing");
		for (PatchLocation patch : PatchCatalog.all())
		{
			if (STATUSES.status(patch).getKind() == PatchStatus.Kind.GROWING
				&& (patch.getType() == PatchType.HERB || STATUSES.isProtected(patch)))
			{
				growing.add(RunStop.patch(patch.getKey()));
			}
		}
		RunsTab tab = runsTab(runs);
		tab.toggle(growing.getId());
		return tab;
	}

	private static JComponent runEditor()
	{
		SavedRuns runs = sampleRuns();
		RunsTab tab = runsTab(runs);
		tab.showEditor(runs.getRuns().get(0).getId());
		hoverRow(tab, 2);
		return tab;
	}

	private static JComponent runEditor(int run)
	{
		SavedRuns runs = sampleRuns();
		RunsTab tab = runsTab(runs);
		tab.showEditor(runs.getRuns().get(run).getId());
		return tab;
	}

	private static JComponent legLoadout(int run, int leg)
	{
		SavedRuns runs = sampleRuns();
		RunsTab tab = runsTab(runs);
		tab.showLeg(runs.getRuns().get(run).getId(), leg);
		return tab;
	}

	private static JComponent overfullLeg()
	{
		SavedRuns runs = new SavedRuns();
		RunProfile run = runs.create("Every tree");
		for (PatchLocation patch : PatchCatalog.all())
		{
			if (patch.getType().isTree())
			{
				run.add(RunStop.patch(patch.getKey()));
			}
		}
		CropSetup setup = sampleCrops();
		setup.choice(PatchType.HARDWOOD_TREE).setCrop("mahogany");
		setup.choice(PatchType.CALQUAT).setCrop("calquat");
		setup.choice(PatchType.CELASTRUS).setCrop("celastrus");
		setup.choice(PatchType.REDWOOD).setCrop("redwood");
		for (PatchType type : PatchType.values())
		{
			setup.choice(type).setProtect(false);
		}
		RunsTab tab = new RunsTab(() -> runs, r ->
		{
		}, () -> setup, PLACEHOLDERS, guide(() -> runs), STATUSES, HashSet::new, folded ->
		{
		});
		tab.showLeg(run.getId(), 0);
		return tab;
	}

	private static JComponent runEditorDragging()
	{
		SavedRuns runs = sampleRuns();
		RunsTab tab = runsTab(runs);
		tab.showEditor(runs.getRuns().get(0).getId());
		int rowHeight = all(tab, ListRow.class).get(0).getPreferredSize().height;
		for (ReorderList list : all(tab, ReorderList.class))
		{
			list.showDrag(5, 2 * (rowHeight + Kit.GAP_SMALL) - rowHeight / 3);
		}
		return tab;
	}

	private static JComponent addMenu()
	{
		SavedRuns runs = sampleRuns();
		RunsTab tab = runsTab(runs);
		tab.showAddMenu(runs.getRuns().get(0).getId());
		hoverRow(tab, 1);
		return tab;
	}

	private static JComponent addPatches()
	{
		SavedRuns runs = sampleRuns();
		RunsTab tab = runsTab(runs);
		tab.showAddPatches(runs.getRuns().get(0).getId(), PatchType.TREE);
		hoverRow(tab, 1);
		return tab;
	}

	private static JComponent bankPicker()
	{
		SavedRuns runs = sampleRuns();
		RunsTab tab = runsTab(runs);
		tab.showBankPicker(runs.getRuns().get(0).getId());
		for (JTextField field : all(tab, JTextField.class))
		{
			field.setText("po");
		}
		hoverRow(tab, 0);
		return tab;
	}

	private static JComponent teleportPicker()
	{
		SavedRuns runs = sampleRuns();
		RunsTab tab = runsTab(runs);
		tab.showTeleportPicker(runs.getRuns().get(0).getId(), 1);
		hoverRow(tab, 1);
		return tab;
	}

	private static void hoverRow(Container view, int n)
	{
		List<ListRow> rows = all(view, ListRow.class);
		if (n < rows.size())
		{
			rows.get(n).setHovered(true);
		}
	}

	private static <T> List<T> all(Container view, Class<T> type)
	{
		List<T> found = new java.util.ArrayList<>();
		for (Component child : view.getComponents())
		{
			if (type.isInstance(child))
			{
				found.add(type.cast(child));
			}
			if (child instanceof Container)
			{
				found.addAll(all((Container) child, type));
			}
		}
		return found;
	}

	private static JComponent header()
	{
		MaterialTabGroup tabs = PatchPilotPanel.tabGroup(new JPanel(new BorderLayout()));
		MaterialTab runs = new MaterialTab("Runs", tabs, new JPanel());
		tabs.addTab(new MaterialTab("Crops", tabs, new JPanel()));
		tabs.addTab(runs);
		tabs.addTab(new MaterialTab("Status", tabs, new JPanel()));
		tabs.select(runs);
		return PatchPilotPanel.header(tabs);
	}

	private static JComponent kitGallery()
	{
		JPanel page = column();

		JPanel colours = Kit.card("Colours");
		swatch(colours, "Page", Kit.PAGE);
		swatch(colours, "Card", Kit.CARD);
		swatch(colours, "Outline", Kit.OUTLINE);
		swatch(colours, "Outline hover", Kit.OUTLINE_HOVER);
		swatch(colours, "Field", Kit.FIELD);
		swatch(colours, "List", Kit.LIST);
		swatch(colours, "List hover", Kit.LIST_HOVER);
		swatch(colours, "Text", Kit.TEXT);
		swatch(colours, "Text dim", Kit.TEXT_DIM);
		swatch(colours, "Accent", Kit.ACCENT);
		swatch(colours, "Good", Kit.GOOD);
		swatch(colours, "Warn", Kit.WARN);
		swatch(colours, "Bad", Kit.BAD);
		add(page, colours);

		JPanel text = Kit.card("Heading");
		text.add(Kit.text("Body text"));
		JLabel small = Kit.text("Small text");
		small.setFont(Kit.SMALL);
		text.add(small);
		text.add(Kit.note("A dim note, which wraps onto more lines when it runs long."));
		add(page, text);

		List<Crop> herbs = CropCatalog.crops(PatchType.HERB);
		JPanel dropdowns = Kit.card("Dropdown");
		JComboBox<Crop> chosen = herbDropdown();
		chosen.setSelectedIndex(4);
		dropdowns.add(chosen);
		dropdowns.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		JComboBox<Crop> empty = herbDropdown();
		empty.setSelectedIndex(-1);
		dropdowns.add(empty);
		dropdowns.add(Box.createVerticalStrut(Kit.GAP));
		dropdowns.add(Kit.note("Open list, second row under the mouse:"));
		RowRenderer<Crop> renderer = renderer();
		JList<Crop> list = new JList<>();
		for (int i = 0; i < 3; i++)
		{
			dropdowns.add(snapshot(renderer.getListCellRendererComponent(list, herbs.get(i), i, i == 1, false)));
		}
		add(page, dropdowns);

		JPanel boxes = Kit.card("Tickboxes");
		boxes.add(Kit.checkBox("Ticked", true));
		boxes.add(Kit.checkBox("Not ticked", false));
		JCheckBox off = Kit.checkBox("Disabled", true);
		off.setEnabled(false);
		boxes.add(off);
		add(page, boxes);

		JPanel buttons = Kit.card("Buttons");
		buttons.add(fullWidth(Kit.primaryButton("Start run")));
		buttons.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		buttons.add(fullWidth(Kit.secondaryButton("Add patches")));
		buttons.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		JButton hovered = Kit.secondaryButton("Under the mouse");
		hovered.getModel().setRollover(true);
		buttons.add(fullWidth(hovered));
		buttons.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		JButton disabled = Kit.secondaryButton("Disabled");
		disabled.setEnabled(false);
		buttons.add(fullWidth(disabled));
		buttons.add(Box.createVerticalStrut(Kit.GAP));
		JPanel icons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
		icons.setOpaque(false);
		icons.setAlignmentX(Component.LEFT_ALIGNMENT);
		icons.add(Kit.removeButton());
		JButton hoveredRemoveIcon = Kit.removeButton();
		hoveredRemoveIcon.getModel().setRollover(true);
		icons.add(hoveredRemoveIcon);
		icons.add(Kit.iconButton(KitIcons::plus, "Add"));
		icons.add(Kit.iconButton(KitIcons::pencil, "Rename"));
		icons.add(Kit.iconButton(KitIcons::copy, "Duplicate"));
		JButton hoveredIcon = Kit.iconButton(KitIcons::grip, "Drag");
		hoveredIcon.getModel().setRollover(true);
		icons.add(hoveredIcon);
		buttons.add(icons);
		add(page, buttons);

		JPanel fields = Kit.card("Text box");
		fields.add(Kit.textField("Run name"));
		fields.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		JTextField filled = Kit.textField("Run name");
		filled.setText("Herb run");
		fields.add(filled);
		add(page, fields);

		JPanel rows = Kit.card("List rows");
		rows.add(Kit.row(PLACEHOLDERS.get(0, RowRenderer.ICON_WIDTH, RowRenderer.ICON_HEIGHT),
			"Catherby", "Fruit tree",
			Kit.iconButton(KitIcons::pencil, "Rename"),
			Kit.removeButton()));
		rows.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		JButton hoveredRemove = Kit.removeButton();
		hoveredRemove.getModel().setRollover(true);
		ListRow hoveredRow = Kit.row(PLACEHOLDERS.get(0, RowRenderer.ICON_WIDTH, RowRenderer.ICON_HEIGHT),
			"Seers' Village", "Bank stop",
			Kit.iconButton(KitIcons::pencil, "Rename"),
			hoveredRemove);
		hoveredRow.setHovered(true);
		rows.add(hoveredRow);
		rows.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		ListRow doneRow = Kit.row(PLACEHOLDERS.get(0, RowRenderer.ICON_WIDTH, RowRenderer.ICON_HEIGHT),
			"Catherby", "Herb", new JLabel(KitIcons.tick(Kit.GOOD)));
		doneRow.pinActions();
		doneRow.setEnabled(false);
		rows.add(doneRow);
		rows.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		ListRow waitingRow = Kit.row(PLACEHOLDERS.get(0, RowRenderer.ICON_WIDTH, RowRenderer.ICON_HEIGHT),
			"Troll Stronghold", "Ranarr, ready in 35m", new JLabel(KitIcons.clock(Kit.OUTLINE_HOVER)));
		waitingRow.pinActions();
		waitingRow.setEnabled(false);
		rows.add(waitingRow);
		rows.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		rows.add(Kit.note("The second row is under the mouse, so its buttons show; the mouse is on its cross."
			+ " The last two are a run's stops: done, and still growing so the run passes it by."));
		add(page, rows);

		return page;
	}

	private static JComboBox<Crop> herbDropdown()
	{
		return Kit.dropdown(CropCatalog.crops(PatchType.HERB).toArray(new Crop[0]), renderer());
	}

	private static RowRenderer<Crop> renderer()
	{
		return new RowRenderer<>(PLACEHOLDERS, Crop::getProduceItemId, Crop::getName,
			crop -> "Level " + crop.getLevel(), "Choose a crop…");
	}

	private static void swatch(JPanel card, String name, Color color)
	{
		BufferedImage chip = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = chip.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setColor(color);
		g.fillRoundRect(0, 0, 15, 15, 4, 4);
		g.setColor(Kit.OUTLINE_HOVER);
		g.drawRoundRect(0, 0, 15, 15, 4, 4);
		g.dispose();

		JPanel line = new JPanel(new BorderLayout(8, 0));
		line.setOpaque(false);
		line.setAlignmentX(Component.LEFT_ALIGNMENT);
		line.setBorder(new EmptyBorder(1, 0, 1, 0));
		JLabel label = new JLabel(name, new ImageIcon(chip), JLabel.LEFT);
		label.setIconTextGap(8);
		label.setFont(Kit.SMALL);
		label.setForeground(Kit.TEXT);
		JLabel hex = new JLabel(String.format("#%06X", color.getRGB() & 0xFFFFFF));
		hex.setFont(Kit.SMALL);
		hex.setForeground(Kit.TEXT_DIM);
		line.add(label, BorderLayout.CENTER);
		line.add(hex, BorderLayout.EAST);
		card.add(line);
	}

	private static JPanel column()
	{
		JPanel column = new JPanel();
		column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
		column.setOpaque(false);
		return column;
	}

	private static void add(JPanel page, JComponent card)
	{
		page.add(card);
		page.add(Box.createVerticalStrut(Kit.GAP));
	}

	private static JComponent fullWidth(JComponent component)
	{
		component.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, component.getPreferredSize().height));
		return component;
	}

	private static JPanel sidebar(JComponent content)
	{
		JPanel column = new JPanel(new BorderLayout());
		column.setBackground(Kit.PAGE);
		column.setBorder(new EmptyBorder(PluginPanel.BORDER_OFFSET, PluginPanel.BORDER_OFFSET,
			PluginPanel.BORDER_OFFSET, PluginPanel.BORDER_OFFSET));
		column.add(content, BorderLayout.NORTH);
		return column;
	}

	private static JLabel snapshot(Component component)
	{
		int width = PluginPanel.PANEL_WIDTH - 2 * PluginPanel.BORDER_OFFSET - 22;
		component.setSize(width, component.getPreferredSize().height);
		layout(component);
		BufferedImage image = new BufferedImage(width, component.getHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		((JComponent) component).printAll(g);
		g.dispose();
		JLabel label = new JLabel(new ImageIcon(image));
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		return label;
	}

	private static void save(JComponent view, File file) throws Exception
	{
		JFrame frame = new JFrame();
		frame.setUndecorated(true);
		frame.getContentPane().add(view);
		frame.pack();
		frame.setSize(PluginPanel.PANEL_WIDTH, view.getPreferredSize().height);
		frame.validate();
		layout(view);

		BufferedImage image = new BufferedImage(view.getWidth(), view.getHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		view.printAll(g);
		g.dispose();

		BufferedImage big = new BufferedImage(image.getWidth() * SCALE, image.getHeight() * SCALE, BufferedImage.TYPE_INT_ARGB);
		Graphics2D bg = big.createGraphics();
		bg.drawImage(image, 0, 0, big.getWidth(), big.getHeight(), null);
		bg.dispose();
		ImageIO.write(big, "png", file);
		frame.dispose();
	}

	private static void layout(Component component)
	{
		if (component instanceof Container)
		{
			Container container = (Container) component;
			container.doLayout();
			for (Component child : container.getComponents())
			{
				layout(child);
			}
		}
	}

	private static ImageIcon placeholder(int width, int height, Color color)
	{
		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setColor(color);
		g.fillOval(width / 8, height / 12, width - width / 4, height - height / 6);
		g.dispose();
		return new ImageIcon(image);
	}
}
