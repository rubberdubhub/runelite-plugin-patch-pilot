package com.patchpilot.guide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import com.patchpilot.data.PatchType;
import com.patchpilot.plan.LoadoutPlanner;
import com.patchpilot.plan.Leg;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.setup.RunProfile;
import com.patchpilot.setup.RunStop;
import com.patchpilot.setup.SavedRuns;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class BankFilterTest
{
	@Test
	public void theLoadoutInOrderAsTheBankHoldsIt()
	{
		Set<Integer> bank = new HashSet<>(Arrays.asList(ItemID.DRAGON_AXE, ItemID.JEWL_NECKLACE_OF_SKILLS_4));
		List<Integer> layout = BankFilter.layout(trees().getLoadout(), bank::contains, 99);

		assertEquals(Arrays.asList(ItemID.SPADE, ItemID.RAKE, ItemID.DRAGON_AXE, ItemID.PLANTPOT_MAGIC_TREE_SAPLING,
			ItemID.PLANTPOT_CELASTRUS_TREE_SAPLING, ItemID.BUCKET_ULTRACOMPOST, ItemID.COCONUT, ItemID.CACTUS_POTATO,
			ItemID.COINS, ItemID.JEWL_NECKLACE_OF_SKILLS_4), layout);
	}

	@Test
	public void theBestAxeTheBankHas()
	{
		Set<Integer> bank = new HashSet<>(Arrays.asList(ItemID.RUNE_AXE, ItemID.DRAGON_AXE, ItemID.BRONZE_AXE));

		assertEquals(ItemID.DRAGON_AXE, (int) BankFilter.layout(trees().getLoadout(), bank::contains, 99).get(2));
	}

	@Test
	public void theBestAxeTheWoodcuttingLevelCanUse()
	{
		Set<Integer> bank = new HashSet<>(Arrays.asList(ItemID.RUNE_AXE, ItemID.DRAGON_AXE));

		assertEquals(ItemID.RUNE_AXE, (int) BankFilter.layout(trees().getLoadout(), bank::contains, 60).get(2));
	}

	@Test
	public void aRuneAxeWhereTheBankHasNoAxe()
	{
		assertEquals(ItemID.RUNE_AXE, (int) BankFilter.layout(trees().getLoadout(), id -> false, 99).get(2));
	}

	@Test
	public void theFewestChargesThatLastTheLeg()
	{
		CropSetup setup = new CropSetup();
		setup.choice(PatchType.TREE).setCrop("magic");
		setup.choice(PatchType.HERB).setCrop("ranarr");
		RunProfile run = new SavedRuns().create("Guild");
		run.add(RunStop.patch("tree_farming_guild").withTeleport("skills_necklace_farming_guild"));
		run.add(RunStop.patch("herb_farming_guild").withTeleport("skills_necklace_farming_guild"));
		Leg leg = LoadoutPlanner.plan(run, setup).get(0);
		Set<Integer> bank = new HashSet<>(Arrays.asList(ItemID.JEWL_NECKLACE_OF_SKILLS_1,
			ItemID.JEWL_NECKLACE_OF_SKILLS_2, ItemID.JEWL_NECKLACE_OF_SKILLS_4, ItemID.JEWL_NECKLACE_OF_SKILLS_6));

		List<Integer> layout = BankFilter.layout(leg.getLoadout(), bank::contains, 99);

		assertTrue(layout.contains(ItemID.JEWL_NECKLACE_OF_SKILLS_2));
		assertFalse(layout.contains(ItemID.JEWL_NECKLACE_OF_SKILLS_1));
	}

	@Test
	public void theHighestArdougneCloakTheBankHas()
	{
		CropSetup setup = new CropSetup();
		setup.choice(PatchType.HERB).setCrop("ranarr");
		RunProfile run = new SavedRuns().create("Ring");
		run.add(RunStop.patch("herb_farming_guild").withTeleport("fairy_ring_cir_south_of_mount_karuulm"));
		Leg leg = LoadoutPlanner.plan(run, setup).get(0);

		Set<Integer> bank = new HashSet<>(Arrays.asList(ItemID.ARDY_CAPE_EASY, ItemID.ARDY_CAPE_HARD,
			ItemID.ARDY_CAPE_MEDIUM));
		List<Integer> layout = BankFilter.layout(leg.getLoadout(), bank::contains, 99);
		assertTrue(layout.contains(ItemID.ARDY_CAPE_HARD));
		assertFalse(layout.contains(ItemID.ARDY_CAPE_MEDIUM));

		bank.add(ItemID.ARDY_CAPE_ELITE);
		assertTrue(BankFilter.layout(leg.getLoadout(), bank::contains, 99).contains(ItemID.ARDY_CAPE_ELITE));
		assertTrue("none shows the first", BankFilter.layout(leg.getLoadout(), id -> false, 99).contains(ItemID.ARDY_CAPE_EASY));
	}

	private static Leg trees()
	{
		CropSetup setup = new CropSetup();
		setup.choice(PatchType.TREE).setCrop("magic");
		setup.choice(PatchType.CELASTRUS).setCrop("celastrus");
		RunProfile run = new SavedRuns().create("Trees");
		run.add(RunStop.patch("tree_falador"));
		run.add(RunStop.patch("celastrus_farming_guild").withTeleport("skills_necklace_farming_guild"));
		return LoadoutPlanner.plan(run, setup).get(0);
	}
}
