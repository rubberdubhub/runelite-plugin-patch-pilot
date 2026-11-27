package com.patchpilot.ui;

import com.patchpilot.data.Compost;
import com.patchpilot.data.Crop;
import com.patchpilot.data.CropCatalog;
import com.patchpilot.data.Gear;
import com.patchpilot.data.PatchType;
import com.patchpilot.data.Tool;
import com.patchpilot.setup.CropChoice;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.setup.PlayerFacts;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import net.runelite.api.gameval.ItemID;

class CropsTab extends JPanel
{
	private final Supplier<CropSetup> load;
	private final Consumer<CropSetup> save;
	private final IconSource icons;
	private CropSetup setup;

	CropsTab(Supplier<CropSetup> load, Consumer<CropSetup> save, IconSource icons)
	{
		this.load = load;
		this.save = save;
		this.icons = icons;
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setOpaque(false);
		reload();
	}

	void reload()
	{
		setup = load.get();
		removeAll();
		for (PatchType type : PatchType.values())
		{
			add(card(type));
			add(Box.createVerticalStrut(Kit.GAP));
		}
		add(compostCard());
		add(Box.createVerticalStrut(Kit.GAP));
		add(gearCard());
		add(Box.createVerticalStrut(Kit.GAP));
		revalidate();
		repaint();
	}

	private JPanel card(PatchType type)
	{
		CropChoice choice = setup.choice(type);
		JPanel card = Kit.card(type.getDisplayName());

		List<Crop> crops = CropCatalog.crops(type);
		JComboBox<Crop> combo = Kit.dropdown(crops.toArray(new Crop[0]),
			new RowRenderer<>(icons, Crop::getProduceItemId, Crop::getName,
				crop -> "Level " + crop.getLevel(), "Choose a crop…"));
		Crop chosen = setup.crop(type);
		if (chosen != null)
		{
			combo.setSelectedItem(chosen);
		}
		else if (crops.size() == 1)
		{
			combo.setSelectedIndex(0);
			choice.setCrop(crops.get(0).getKey());
		}
		else
		{
			combo.setSelectedIndex(-1);
		}
		card.add(combo);

		boolean protectable = CropCatalog.protectable(type);
		boolean optionalHarvest = type.getHarvestRule() == PatchType.HarvestRule.OPTIONAL;
		if (protectable || optionalHarvest)
		{
			card.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		}

		JCheckBox protect = null;
		if (protectable)
		{
			protect = Kit.checkBox("Pay to protect", choice.isProtect());
			JCheckBox box = protect;
			protect.addActionListener(e ->
			{
				choice.setProtect(box.isSelected());
				save();
			});
			card.add(protect);
		}

		if (optionalHarvest)
		{
			JCheckBox harvest = Kit.checkBox(type.getHarvestLabel(), choice.isHarvest());
			JCheckBox compost = type == PatchType.CELASTRUS ? yieldCompost(choice) : null;
			harvest.addActionListener(e ->
			{
				choice.setHarvest(harvest.isSelected());
				if (compost != null)
				{
					compost.setEnabled(harvest.isSelected());
				}
				save();
			});
			card.add(harvest);
			if (compost != null)
			{
				card.add(compost);
			}
		}

		JCheckBox protectBox = protect;
		combo.addActionListener(e ->
		{
			Crop crop = (Crop) combo.getSelectedItem();
			choice.setCrop(crop != null ? crop.getKey() : null);
			if (protectBox != null)
			{
				protectBox.setEnabled(crop == null || crop.getPayment() != null);
			}
			save();
		});
		return card;
	}

	private JCheckBox yieldCompost(CropChoice choice)
	{
		JCheckBox box = Kit.checkBox("Use compost (improves yield)", choice.isCompost());
		box.setEnabled(choice.isHarvest());
		box.addActionListener(e ->
		{
			choice.setCompost(box.isSelected());
			save();
		});
		return box;
	}

	private JPanel compostCard()
	{
		JPanel card = Kit.card("Compost");
		JComboBox<Compost> combo = Kit.dropdown(Compost.values(),
			new RowRenderer<>(icons, Compost::getItemId, Compost::getDisplayName, compost -> "", "Choose compost…"));
		combo.setSelectedItem(setup.compost());
		combo.addActionListener(e ->
		{
			Compost compost = (Compost) combo.getSelectedItem();
			if (compost != null)
			{
				setup.setCompost(compost);
				save();
			}
		});
		card.add(combo);
		return card;
	}

	private JPanel gearCard()
	{
		PlayerFacts facts = setup.facts();
		JPanel card = Kit.card("Your gear");
		if (!facts.isBankSeen())
		{
			card.add(Kit.note("Open your bank so Patch Pilot can see what you have."));
			card.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		}
		boolean any = false;
		for (Gear gear : Gear.values())
		{
			int owned = 0;
			int picture = -1;
			for (Gear.Piece piece : gear.getPieces())
			{
				if (facts.owns(piece.getItemId()))
				{
					owned++;
					picture = picture < 0 ? piece.getItemId() : picture;
				}
			}
			if (owned == 0)
			{
				continue;
			}
			any = true;
			card.add(ownedRow(picture, gear.getDisplayName(), gearDetail(gear, owned, facts)));
		}
		if (facts.ownsRunePouch())
		{
			any = true;
			boolean divine = facts.owns(ItemID.DIVINE_RUNE_POUCH);
			card.add(ownedRow(divine ? ItemID.DIVINE_RUNE_POUCH : ItemID.BH_RUNE_POUCH,
				divine ? "Divine rune pouch" : "Rune pouch", ""));
		}
		if (!any && facts.isBankSeen())
		{
			card.add(Kit.note("You do not have any gear that helps with your farm runs."));
		}
		List<String> stored = new ArrayList<>();
		for (Tool tool : new Tool[]{Tool.SPADE, Tool.RAKE, Tool.SEED_DIBBER})
		{
			if (facts.getWithLeprechaun().contains(tool.getItemId()))
			{
				stored.add(tool.getDisplayName().toLowerCase(Locale.ROOT));
			}
		}
		if (!stored.isEmpty())
		{
			card.add(Box.createVerticalStrut(Kit.GAP_SMALL));
			card.add(Kit.note("With the tool leprechaun: " + String.join(", ", stored) + "."));
		}
		card.add(Box.createVerticalStrut(Kit.GAP_SMALL));
		JCheckBox cloak = Kit.checkBox(Kit.html("Pair fairy ring staves with Ardougne cloak"),
			setup.pairsCloakWithStaff());
		cloak.addActionListener(e ->
		{
			setup.setCloakWithStaff(cloak.isSelected());
			save();
		});
		card.add(cloak);
		return card;
	}

	private static String gearDetail(Gear gear, int owned, PlayerFacts facts)
	{
		int all = gear.getPieces().size();
		switch (gear)
		{
			case FARMERS_OUTFIT:
				return owned == all ? "All " + all + " pieces" : owned + " of " + all + " pieces";
			case GRACEFUL:
				return owned + (owned == 1 ? " piece" : " pieces");
			case MAGIC_SECATEURS:
				return facts.getWithLeprechaun().contains(ItemID.FAIRY_ENCHANTED_SECATEURS)
					? "With the tool leprechaun" : "";
			default:
				return "";
		}
	}

	private JComponent ownedRow(int itemId, String name, String detail)
	{
		ListRow row = Kit.row(icons.get(itemId, RowRenderer.ICON_WIDTH, RowRenderer.ICON_HEIGHT), name, detail);
		JPanel spaced = new JPanel(new BorderLayout());
		spaced.setOpaque(false);
		spaced.setAlignmentX(LEFT_ALIGNMENT);
		spaced.setBorder(new EmptyBorder(0, 0, Kit.GAP_SMALL, 0));
		spaced.add(row);
		spaced.setMaximumSize(new Dimension(Integer.MAX_VALUE, spaced.getPreferredSize().height));
		return spaced;
	}

	private void save()
	{
		save.accept(setup);
	}
}
