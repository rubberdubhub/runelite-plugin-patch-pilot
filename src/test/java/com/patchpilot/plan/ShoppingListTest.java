package com.patchpilot.plan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import com.patchpilot.data.Compost;
import com.patchpilot.data.PatchType;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.setup.RunProfile;
import com.patchpilot.setup.RunStop;
import com.patchpilot.setup.SavedRuns;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class ShoppingListTest
{
	@Test
	public void addsUpTheWholeRunWhateverTheLegs()
	{
		ShoppingList list = list(run(RunStop.patch("tree_falador"), RunStop.bank("catherby"),
			RunStop.patch("herb_catherby"), RunStop.bank("seers_village"), RunStop.patch("tree_varrock"),
			RunStop.patch("fruit_tree_catherby")), crops());

		assertEquals(Arrays.asList("2 Magic sapling", "1 Ranarr seed", "1 Dragonfruit sapling"),
			lines(list, ShoppingList.Group.PLANT));
		assertEquals("25 for each magic and 15 for the dragonfruit", Collections.singletonList("65 Coconut"),
			lines(list, ShoppingList.Group.PAYMENTS));
		assertEquals("only the herbs are composted", Collections.singletonList("1 Ultracompost"),
			lines(list, ShoppingList.Group.OTHER));
	}

	@Test
	public void teleportsThatAreUsedUpCountIncludingToBanks()
	{
		ShoppingList list = list(run(RunStop.patch("herb_catherby").withTeleport("camelot_teleport"),
			RunStop.bank("catherby").withTeleport("catherby_tablet"),
			RunStop.patch("herb_falador").withTeleport("catherby_tablet"),
			RunStop.patch("herb_farming_guild").withTeleport("skills_necklace_farming_guild")), crops());

		assertEquals("no skills necklace: it's kept", Arrays.asList("3 Ultracompost", "5 Air rune", "1 Law rune",
			"2 Catherby tablet"), lines(list, ShoppingList.Group.OTHER));
	}

	@Test
	public void theBottomlessBucketIsntBought()
	{
		CropSetup setup = crops();
		setup.setCompost(Compost.BOTTOMLESS);
		ShoppingList list = list(run(RunStop.patch("herb_catherby")), setup);

		assertTrue(list.items(ShoppingList.Group.OTHER).isEmpty());
	}

	@Test
	public void unprotectedTreesHaveNoPayment()
	{
		CropSetup setup = crops();
		setup.choice(PatchType.TREE).setProtect(false);
		ShoppingList list = list(run(RunStop.patch("tree_falador")), setup);

		assertTrue(list.items(ShoppingList.Group.PAYMENTS).isEmpty());
		assertEquals(Collections.singletonList("1 Ultracompost"), lines(list, ShoppingList.Group.OTHER));
	}

	@Test
	public void aTypeWithNoCropChosenIsFlagged()
	{
		ShoppingList list = list(run(RunStop.patch("calquat_kastori")), crops());

		assertTrue(list.isEmpty());
		assertEquals(Collections.singleton(PatchType.CALQUAT), list.getMissingCrops());
		assertTrue(list(run(), crops()).getMissingCrops().isEmpty());
	}

	@Test
	public void countsWhatTheyHave()
	{
		ShoppingList list = list(run(RunStop.patch("herb_catherby").withTeleport("camelot_teleport")), crops());
		LoadoutItem air = list.items(ShoppingList.Group.OTHER).get(1);
		assertEquals("Air rune", air.getName());
		Map<Integer, Integer> stock = new HashMap<>();
		stock.put(ItemID.AIRRUNE, 2);
		stock.put(ItemID.DUSTRUNE, 1);
		assertEquals("combination runes too", 3, ShoppingList.have(air, stock, Collections.emptyMap()));

		stock.put(ItemID.STAFF_OF_AIR, 1);
		assertEquals("a staff in the bank isn't withdrawn for them", 3,
			ShoppingList.have(air, stock, Collections.emptyMap()));
		assertEquals(5, ShoppingList.have(air, stock, Collections.singletonMap(ItemID.STAFF_OF_AIR, 1)));
		assertFalse(list.isEmpty());
	}

	@Test
	public void leavesOutPatchesWithNothingToDo()
	{
		ShoppingList list = ShoppingList.of(run(RunStop.patch("tree_falador").withTeleport("falador_tablet"),
			RunStop.patch("tree_varrock").withTeleport("varrock_tablet"),
			RunStop.bank("catherby").withTeleport("catherby_tablet"),
			RunStop.patch("herb_catherby").withTeleport("camelot_tablet"),
			RunStop.patch("calquat_kastori")), crops(), patch -> patch.getKey().equals("tree_falador")
			? LoadoutPlanner.Visit.FULL : LoadoutPlanner.Visit.SKIP);

		assertEquals(Collections.singletonList("1 Magic sapling"), lines(list, ShoppingList.Group.PLANT));
		assertEquals(Collections.singletonList("25 Coconut"), lines(list, ShoppingList.Group.PAYMENTS));
		assertEquals("nor the bank before them", Collections.singletonList("1 Falador tablet"),
			lines(list, ShoppingList.Group.OTHER));
		assertTrue("a growing calquat needs no crop chosen", list.getMissingCrops().isEmpty());
	}

	@Test
	public void aTreeOnlyToBePaidForNeedsItsPaymentAndTeleport()
	{
		ShoppingList list = ShoppingList.of(run(RunStop.patch("tree_falador").withTeleport("falador_tablet")), crops(),
			patch -> LoadoutPlanner.Visit.PROTECT_ONLY);

		assertTrue(list.items(ShoppingList.Group.PLANT).isEmpty());
		assertEquals(Collections.singletonList("25 Coconut"), lines(list, ShoppingList.Group.PAYMENTS));
		assertEquals(Collections.singletonList("1 Falador tablet"), lines(list, ShoppingList.Group.OTHER));
	}

	@Test
	public void nothingToBuyWhenEverythingsGrowing()
	{
		assertTrue(ShoppingList.of(run(RunStop.patch("tree_falador")), crops(), patch -> LoadoutPlanner.Visit.SKIP)
			.isEmpty());
	}

	private static ShoppingList list(RunProfile run, CropSetup setup)
	{
		return ShoppingList.of(run, setup, patch -> LoadoutPlanner.Visit.FULL);
	}

	private static List<String> lines(ShoppingList list, ShoppingList.Group group)
	{
		List<String> lines = new java.util.ArrayList<>();
		for (LoadoutItem item : list.items(group))
		{
			lines.add(item.getQuantity() + " " + item.getName());
		}
		return lines;
	}

	private static RunProfile run(RunStop... stops)
	{
		RunProfile run = new SavedRuns().create("Test run");
		for (RunStop stop : stops)
		{
			run.add(stop);
		}
		return run;
	}

	private static CropSetup crops()
	{
		CropSetup setup = new CropSetup();
		setup.choice(PatchType.HERB).setCrop("ranarr");
		setup.choice(PatchType.TREE).setCrop("magic");
		setup.choice(PatchType.FRUIT_TREE).setCrop("dragonfruit");
		return setup;
	}
}
