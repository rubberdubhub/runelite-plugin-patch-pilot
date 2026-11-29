package com.patchpilot.plan;

import com.patchpilot.data.Bank;
import com.patchpilot.data.Compost;
import com.patchpilot.data.Crop;
import com.patchpilot.data.Gear;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.data.PatchType;
import com.patchpilot.data.Payment;
import com.patchpilot.data.Teleport;
import com.patchpilot.data.TeleportCatalog;
import com.patchpilot.data.Tool;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.setup.RunProfile;
import com.patchpilot.setup.RunStop;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.runelite.api.gameval.ItemID;

public final class LoadoutPlanner
{
	public static final int INVENTORY_SLOTS = 28;
	private static final Set<Integer> NONE = Collections.emptySet();
	static final int FRUIT_PER_TREE = 6;
	private static final int BASE_LIVES = 3;
	private static final int SAVE_CHANCE_AT_99 = 80;
	private static final int ALLOTMENT_SAVE_CHANCE_AT_99 = 180;
	private static final double SECATEURS_BOOST = 0.10;
	private static final double FARMING_CAPE_BOOST = 0.05;
	private static final int WOAD_LEAVES = 3;
	private static final double LIMPWURT_ROOTS_AVERAGE = 7.45;
	private static final Teleport CLOAK_TO_FAIRY_RING = TeleportCatalog.find("ardougne_cloak_kandarin_monastery");
	private static final Set<Integer> ARDOUGNE_CLOAKS = ardougneCloaks();

	public enum Visit
	{
		FULL,
		PROTECT_ONLY,
		SKIP
	}

	private LoadoutPlanner()
	{
	}

	public static List<Leg> plan(RunProfile run, CropSetup setup)
	{
		return plan(run, setup, patch -> Visit.FULL);
	}

	public static List<Leg> plan(RunProfile run, CropSetup setup, Function<PatchLocation, Visit> visits)
	{
		List<Section> sections = new ArrayList<>();
		Section section = new Section(-1, null, null);
		sections.add(section);
		List<RunStop> stops = run.getStops();
		for (int i = 0; i < stops.size(); i++)
		{
			RunStop stop = stops.get(i);
			if (stop.isBank())
			{
				section = new Section(i, stop.bank(), stop.teleport());
				sections.add(section);
			}
			else if (stop.patch() != null)
			{
				Visit visit = visits.apply(stop.patch());
				if (visit == Visit.SKIP)
				{
					section.skips = true;
					continue;
				}
				section.patches.add(stop.patch());
				section.teleports.add(stop.teleport());
				if (visit == Visit.PROTECT_ONLY)
				{
					section.protectOnly.add(stop.patch());
				}
			}
		}

		LinkedList<Leg> legs = new LinkedList<>();
		Section next = null;
		Leg nextLeg = null;
		for (int i = sections.size() - 1; i >= 0; i--)
		{
			section = sections.get(i);
			Leg leg = leg(section, next == null ? null : next.teleport, setup);
			if (!section.isSkipped())
			{
				leg = nextLeg == null ? leg : leg.withLoadout(carryingStacks(leg, nextLeg));
				next = section;
				nextLeg = leg;
			}
			legs.addFirst(leg);
		}
		return legs;
	}

	private static List<LoadoutItem> carryingStacks(Leg leg, Leg next)
	{
		List<LoadoutItem> loadout = new ArrayList<>();
		for (LoadoutItem item : leg.getLoadout())
		{
			int later = 0;
			for (LoadoutItem other : next.getLoadout())
			{
				if (item.isStacks() && other.isStacks() && other.getItemId() == item.getItemId())
				{
					later = other.getQuantity();
				}
			}
			loadout.add(item.withQuantity(item.getQuantity() + later));
		}
		return Collections.unmodifiableList(loadout);
	}

	private static final class Section
	{
		private final int stopIndex;
		@Nullable
		private final Bank bank;
		@Nullable
		private final Teleport teleport;
		private final List<PatchLocation> patches = new ArrayList<>();
		private final Set<PatchLocation> protectOnly = new HashSet<>();
		private final List<Teleport> teleports = new ArrayList<>();
		private boolean skips;

		private Section(int stopIndex, @Nullable Bank bank, @Nullable Teleport teleport)
		{
			this.stopIndex = stopIndex;
			this.bank = bank;
			this.teleport = teleport;
		}

		private boolean isSkipped()
		{
			return skips && patches.isEmpty();
		}
	}

	private static Leg leg(Section section, @Nullable Teleport toBank, CropSetup setup)
	{
		List<PatchLocation> patches = section.patches;
		Map<Integer, LoadoutItem> loadout = new LinkedHashMap<>();
		Set<PatchType> missing = EnumSet.noneOf(PatchType.class);
		List<PatchLocation> worked = new ArrayList<>();
		List<PatchLocation> planted = new ArrayList<>();
		for (PatchLocation patch : patches)
		{
			if (section.protectOnly.contains(patch))
			{
				continue;
			}
			worked.add(patch);
			if (setup.crop(patch.getType()) == null)
			{
				missing.add(patch.getType());
			}
			else
			{
				planted.add(patch);
			}
		}

		if (!worked.isEmpty())
		{
			tool(loadout, setup, Tool.SPADE);
			tool(loadout, setup, Tool.RAKE);
		}
		if (sows(worked))
		{
			tool(loadout, setup, Tool.SEED_DIBBER);
		}
		if (visits(worked, PatchType.CELASTRUS))
		{
			tool(loadout, setup, Tool.AXE);
		}

		int composted = 0;
		int fees = 0;
		for (PatchLocation patch : planted)
		{
			PatchType type = patch.getType();
			Crop crop = setup.crop(type);
			add(loadout, crop.getItemId(), crop.getItemName(), planted(type), !type.isTree(), false, NONE);
			if (setup.composts(type))
			{
				composted++;
			}
			fees += type.getRemovalFee();
		}
		if (composted > 0)
		{
			Compost compost = setup.compost();
			add(loadout, compost.getItemId(), compost.getDisplayName(), compost.isReusable() ? 1 : composted,
				false, false, NONE);
		}
		for (PatchLocation patch : patches)
		{
			PatchType type = patch.getType();
			if (setup.protects(type))
			{
				Payment payment = setup.crop(type).getPayment();
				add(loadout, payment.getNotedItemId(), payment.getItemName(), payment.getQuantity(), true, true,
					Collections.singleton(payment.getItemId()));
			}
		}
		if (fees > 0)
		{
			add(loadout, ItemID.COINS, "Coins", fees, true, false, NONE);
		}
		Set<String> worn = new HashSet<>();
		Set<Integer> pouched = new HashSet<>();
		Set<Integer> carried = setup.uses(Gear.FARMING_CAPE) && helps(Gear.FARMING_CAPE, worked, setup)
			? ARDOUGNE_CLOAKS : NONE;
		boolean staff = takesStaff(toBank);
		for (Teleport teleport : section.teleports)
		{
			teleport(loadout, setup, teleport, worn, pouched, carried);
			staff |= takesStaff(teleport);
		}
		teleport(loadout, setup, toBank, worn, pouched, carried);
		if (staff && setup.pairsCloakWithStaff())
		{
			cloak(loadout, worn, carried);
		}

		double xpBonus = 0;
		boolean capeWorn = false;
		for (Gear gear : Gear.values())
		{
			if (!setup.uses(gear) || !helps(gear, worked, setup))
			{
				continue;
			}
			int wornPieces = 0;
			for (Gear.Piece piece : gear.getPieces())
			{
				if (!setup.facts().owns(piece.getItemId()))
				{
					continue;
				}
				LoadoutItem had = already(loadout, piece);
				boolean wears;
				if (had != null)
				{
					wears = had.getPlace() == LoadoutItem.Place.WORN;
				}
				else
				{
					wears = piece.getSlot() != null && worn.add(piece.getSlot());
					if (!wears && gear.isWornOnly())
					{
						continue;
					}
					add(loadout, piece.getItemId(), piece.getName(), 1, false, false, piece.getAlsoCounts(), NONE,
						wears ? LoadoutItem.Place.WORN : LoadoutItem.Place.INVENTORY);
				}
				if (wears)
				{
					wornPieces++;
					xpBonus += piece.getXpBonus();
					capeWorn |= gear == Gear.FARMING_CAPE;
				}
			}
			if (gear == Gear.FARMERS_OUTFIT && wornPieces == gear.getPieces().size())
			{
				xpBonus += Gear.FARMERS_SET_BONUS;
			}
		}

		return new Leg(section.stopIndex, section.bank, Collections.unmodifiableList(new ArrayList<>(patches)),
			Collections.unmodifiableList(new ArrayList<>(loadout.values())), Collections.unmodifiableSet(missing),
			xpBonus, capeWorn);
	}

	public static double expectedHarvest(PatchType type, CropSetup setup, boolean capeWorn)
	{
		boolean secateurs = setup.uses(Gear.MAGIC_SECATEURS);
		switch (type)
		{
			case HERB:
			case ALLOTMENT:
			case CELASTRUS:
				int lives = BASE_LIVES + (setup.composts(type) ? setup.compost().getExtraLives() : 0);
				double boost = (secateurs ? SECATEURS_BOOST : 0)
					+ (type == PatchType.HERB && capeWorn ? FARMING_CAPE_BOOST : 0);
				int base = type == PatchType.ALLOTMENT ? ALLOTMENT_SAVE_CHANCE_AT_99 : SAVE_CHANCE_AT_99;
				double save = ((int) Math.floor(base * (1 + boost)) + 1) / 256.0;
				return lives / (1 - save);
			case FLOWER:
				return isCrop(setup, type, "limpwurt") ? LIMPWURT_ROOTS_AVERAGE
					: isCrop(setup, type, "woad") ? WOAD_LEAVES : 1;
			case FRUIT_TREE:
			case CALQUAT:
				return FRUIT_PER_TREE;
			default:
				return 0;
		}
	}

	private static boolean isCrop(CropSetup setup, PatchType type, String key)
	{
		Crop crop = setup.crop(type);
		return crop != null && crop.getKey().equals(key);
	}

	private static boolean helps(Gear gear, List<PatchLocation> patches, CropSetup setup)
	{
		if (patches.isEmpty())
		{
			return false;
		}
		switch (gear)
		{
			case FARMING_CAPE:
			case HERB_SACK:
				return visits(patches, PatchType.HERB);
			case MAGIC_SECATEURS:
				return visits(patches, PatchType.HERB) || visits(patches, PatchType.ALLOTMENT)
					|| visits(patches, PatchType.CELASTRUS) && setup.harvests(PatchType.CELASTRUS)
					|| visits(patches, PatchType.FLOWER) && isCrop(setup, PatchType.FLOWER, "limpwurt");
			default:
				return true;
		}
	}

	@Nullable
	private static LoadoutItem already(Map<Integer, LoadoutItem> loadout, Gear.Piece piece)
	{
		LoadoutItem item = loadout.get(piece.getItemId());
		for (int other : piece.getAlsoCounts())
		{
			if (item == null)
			{
				item = loadout.get(other);
			}
		}
		return item;
	}

	private static boolean visits(List<PatchLocation> patches, PatchType type)
	{
		for (PatchLocation patch : patches)
		{
			if (patch.getType() == type)
			{
				return true;
			}
		}
		return false;
	}

	private static boolean sows(List<PatchLocation> patches)
	{
		for (PatchLocation patch : patches)
		{
			if (!patch.getType().isTree())
			{
				return true;
			}
		}
		return false;
	}

	static int planted(PatchType type)
	{
		return type.isTree() ? 1 : type.getSeeds();
	}

	private static void tool(Map<Integer, LoadoutItem> loadout, CropSetup setup, Tool tool)
	{
		if (!setup.brings(tool))
		{
			return;
		}
		if (tool == Tool.RUNE_POUCH && setup.facts().owns(ItemID.DIVINE_RUNE_POUCH))
		{
			Set<Integer> others = new HashSet<>(tool.getAlternatives());
			others.remove(ItemID.DIVINE_RUNE_POUCH);
			others.add(tool.getItemId());
			add(loadout, ItemID.DIVINE_RUNE_POUCH, "Divine rune pouch", 1, false, false, others);
			return;
		}
		add(loadout, tool.getItemId(), tool.getDisplayName(), 1, false, false, tool.getAlternatives());
	}

	private static void teleport(Map<Integer, LoadoutItem> loadout, CropSetup setup, @Nullable Teleport teleport,
		Set<String> worn, Set<Integer> pouched, Set<Integer> carried)
	{
		if (teleport == null)
		{
			return;
		}
		boolean pouch = teleport.getKind() == Teleport.Kind.SPELL && setup.brings(Tool.RUNE_POUCH);
		if (pouch && !loadout.containsKey(Tool.RUNE_POUCH.getItemId()) && !loadout.containsKey(ItemID.DIVINE_RUNE_POUCH))
		{
			tool(loadout, setup, Tool.RUNE_POUCH);
		}
		for (Teleport.Need need : teleport.getNeeds())
		{
			switch (teleport.getKind())
			{
				case TABLET:
					add(loadout, need, need.getQuantity(), true, LoadoutItem.Place.INVENTORY);
					break;
				case SPELL:
					boolean rune = need.getItemId() != ItemID.BANANA;
					boolean fits = pouch && rune && (pouched.contains(need.getItemId())
						|| pouched.size() < setup.facts().pouchRuneKinds());
					if (fits)
					{
						pouched.add(need.getItemId());
					}
					add(loadout, need, need.getQuantity(), rune,
						fits ? LoadoutItem.Place.RUNE_POUCH : LoadoutItem.Place.INVENTORY);
					break;
				case ITEM:
				case WORN:
					if (!loadout.containsKey(need.getItemId()))
					{
						String slot = teleport.getWornSlot();
						boolean wears = teleport.getKind() == Teleport.Kind.WORN && !carried.contains(need.getItemId())
							&& (slot == null || worn.add(slot));
						add(loadout, need, need.getQuantity(), false, wears ? LoadoutItem.Place.WORN : LoadoutItem.Place.INVENTORY);
					}
					LoadoutItem kept = loadout.get(need.getItemId());
					loadout.put(need.getItemId(), kept.withUses(kept.getUses() + 1));
					break;
				default:
					break;
			}
		}
	}

	private static boolean takesStaff(@Nullable Teleport teleport)
	{
		return teleport != null && teleport.isFairyRing() && !teleport.getNeeds().isEmpty();
	}

	private static void cloak(Map<Integer, LoadoutItem> loadout, Set<String> worn, Set<Integer> carried)
	{
		for (int itemId : loadout.keySet())
		{
			if (ARDOUGNE_CLOAKS.contains(itemId))
			{
				return;
			}
		}
		Teleport.Need cloak = CLOAK_TO_FAIRY_RING.getNeeds().get(0);
		String slot = CLOAK_TO_FAIRY_RING.getWornSlot();
		boolean wears = !carried.contains(cloak.getItemId()) && (slot == null || worn.add(slot));
		add(loadout, cloak, 1, false, wears ? LoadoutItem.Place.WORN : LoadoutItem.Place.INVENTORY);
	}

	private static Set<Integer> ardougneCloaks()
	{
		Teleport.Need cloak = CLOAK_TO_FAIRY_RING.getNeeds().get(0);
		Set<Integer> ids = new HashSet<>(cloak.getAlsoCounts());
		ids.add(cloak.getItemId());
		return Collections.unmodifiableSet(ids);
	}

	private static void add(Map<Integer, LoadoutItem> loadout, Teleport.Need need, int quantity, boolean stacks,
		LoadoutItem.Place place)
	{
		add(loadout, need.getItemId(), need.getName(), quantity, stacks, false, need.getAlsoCounts(), need.getSuppliedBy(),
			place);
	}

	private static void add(Map<Integer, LoadoutItem> loadout, int itemId, String name, int quantity, boolean stacks,
		boolean noted, Set<Integer> alsoCounts)
	{
		add(loadout, itemId, name, quantity, stacks, noted, alsoCounts, NONE, LoadoutItem.Place.INVENTORY);
	}

	private static void add(Map<Integer, LoadoutItem> loadout, int itemId, String name, int quantity, boolean stacks,
		boolean noted, Set<Integer> alsoCounts, Set<Integer> suppliedBy, LoadoutItem.Place place)
	{
		LoadoutItem had = loadout.get(itemId);
		int uses = 0;
		if (had != null)
		{
			quantity += had.getQuantity();
			uses = had.getUses();
		}
		loadout.put(itemId, new LoadoutItem(itemId, name, quantity, stacks, noted, alsoCounts, suppliedBy, place, uses));
	}
}
