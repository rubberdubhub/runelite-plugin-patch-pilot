package com.patchpilot.plan;

import static org.junit.Assert.assertEquals;
import com.patchpilot.data.PatchType;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.setup.RunProfile;
import com.patchpilot.setup.RunStop;
import com.patchpilot.setup.SavedRuns;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class SurplusTest
{
	private final Map<Integer, Integer> elsewhere = new HashMap<>();

	@Test
	public void whatTheLegDoesntUseIsSurplus()
	{
		assertEquals("the whip and the herbs", slots(1, 3), surplus(trees(), ItemID.SPADE, ItemID.ABYSSAL_WHIP,
			ItemID.RAKE, ItemID.UNIDENTIFIED_RANARR, ItemID.PLANTPOT_MAGIC_TREE_SAPLING));
	}

	@Test
	public void saplingsPastTheNumberPlantedAreSurplus()
	{
		assertEquals("two trees, so the third and fourth", slots(2, 3), surplus(trees(),
			ItemID.PLANTPOT_MAGIC_TREE_SAPLING, ItemID.PLANTPOT_MAGIC_TREE_SAPLING,
			ItemID.PLANTPOT_MAGIC_TREE_SAPLING, ItemID.PLANTPOT_MAGIC_TREE_SAPLING));
	}

	@Test
	public void aStackIsKeptWholeHoweverBig()
	{
		List<Surplus.Stack> inventory = Arrays.asList(new Surplus.Stack(0, ItemID.COINS, 100_000),
			new Surplus.Stack(1, ItemID.Cert.COCONUT, 500));
		assertEquals(slots(), Surplus.slots(trees(), held(inventory), inventory));
	}

	@Test
	public void unnotedPaymentsAreSurplusOnceTheNotesCoverThem()
	{
		List<Surplus.Stack> inventory = Arrays.asList(new Surplus.Stack(0, ItemID.COCONUT, 1),
			new Surplus.Stack(1, ItemID.Cert.COCONUT, 50));
		assertEquals(slots(0), Surplus.slots(trees(), held(inventory), inventory));

		inventory = Arrays.asList(new Surplus.Stack(0, ItemID.COCONUT, 1), new Surplus.Stack(1, ItemID.Cert.COCONUT, 49));
		assertEquals("the last one's needed", slots(), Surplus.slots(trees(), held(inventory), inventory));
	}

	@Test
	public void theVersionThatSuitsTheLegIsKept()
	{
		CropSetup setup = new CropSetup();
		setup.choice(PatchType.TREE).setCrop("magic");
		List<LoadoutItem> loadout = loadout(setup, RunStop.patch("tree_farming_guild")
			.withTeleport("skills_necklace_farming_guild"));

		assertEquals("the fewest charges that last", slots(0), surplus(loadout, ItemID.JEWL_NECKLACE_OF_SKILLS_4,
			ItemID.JEWL_NECKLACE_OF_SKILLS_1));
	}

	@Test
	public void aSpareOfSomethingWornIsSurplus()
	{
		CropSetup setup = new CropSetup();
		setup.choice(PatchType.TREE).setCrop("magic");
		List<LoadoutItem> loadout = loadout(setup, RunStop.patch("tree_farming_guild")
			.withTeleport("skills_necklace_farming_guild"));

		assertEquals(slots(), surplus(loadout, ItemID.JEWL_NECKLACE_OF_SKILLS_4));
		elsewhere.put(ItemID.JEWL_NECKLACE_OF_SKILLS_6, 1);
		assertEquals(slots(0), surplus(loadout, ItemID.JEWL_NECKLACE_OF_SKILLS_4));
	}

	@Test
	public void aStaffThatSuppliesTheRunesIsKept()
	{
		List<LoadoutItem> loadout = loadout(new CropSetup(), RunStop.patch("herb_catherby")
			.withTeleport("camelot_teleport"));

		assertEquals(slots(2), surplus(loadout, ItemID.STAFF_OF_AIR, ItemID.LAWRUNE, ItemID.STAFF_OF_FIRE));
	}

	private Set<Integer> surplus(List<LoadoutItem> loadout, int... itemIds)
	{
		List<Surplus.Stack> inventory = new ArrayList<>();
		for (int slot = 0; slot < itemIds.length; slot++)
		{
			inventory.add(new Surplus.Stack(slot, itemIds[slot], 1));
		}
		return Surplus.slots(loadout, held(inventory), inventory);
	}

	private Map<Integer, Integer> held(List<Surplus.Stack> inventory)
	{
		Map<Integer, Integer> held = new HashMap<>(elsewhere);
		for (Surplus.Stack stack : inventory)
		{
			held.merge(stack.getItemId(), stack.getQuantity(), Integer::sum);
		}
		return held;
	}

	private static List<LoadoutItem> trees()
	{
		CropSetup setup = new CropSetup();
		setup.choice(PatchType.TREE).setCrop("magic");
		return loadout(setup, RunStop.patch("tree_falador"), RunStop.patch("tree_lumbridge"));
	}

	private static List<LoadoutItem> loadout(CropSetup setup, RunStop... stops)
	{
		RunProfile run = new SavedRuns().create("Test run");
		for (RunStop stop : stops)
		{
			run.add(stop);
		}
		return LoadoutPlanner.plan(run, setup).get(0).getLoadout();
	}

	private static Set<Integer> slots(Integer... slots)
	{
		return slots.length == 0 ? Collections.emptySet() : new HashSet<>(Arrays.asList(slots));
	}
}
