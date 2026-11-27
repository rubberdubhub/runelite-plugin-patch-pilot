package com.patchpilot.plan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import com.patchpilot.data.Compost;
import com.patchpilot.data.Gear;
import com.patchpilot.data.PatchType;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.setup.RunProfile;
import com.patchpilot.setup.RunStop;
import com.patchpilot.setup.SavedRuns;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class RunEstimateTest
{
	private static final Map<Integer, Long> PRICES = new HashMap<>();

	static
	{
		PRICES.put(ItemID.PLANTPOT_MAGIC_TREE_SAPLING, 100_000L);
		PRICES.put(ItemID.COCONUT, 1_000L);
		PRICES.put(ItemID.RANARR_SEED, 40_000L);
		PRICES.put(ItemID.UNIDENTIFIED_RANARR, 7_000L);
		PRICES.put(ItemID.BUCKET_ULTRACOMPOST, 1_500L);
		PRICES.put(ItemID.POH_TABLET_CAMELOTTELEPORT, 600L);
	}

	@Test
	public void aProtectedTreeIsItsPlantingAndCheckXpAndCostsItsSaplingPaymentAndFee()
	{
		RunEstimate estimate = RunEstimate.of(run("tree_falador"), crops(), RunEstimateTest::price);

		assertEquals("planting and the health check", 145.5 + 13768.3, estimate.getXp(), 1e-6);
		assertEquals("sapling, 25 coconuts, 200 coins to remove the old one", 100_000 + 25 * 1_000 + 200,
			estimate.getCost());
		assertEquals("nothing to pick", 0, estimate.getHarvestValue());
		assertFalse(estimate.isPricesMissing());
	}

	@Test
	public void herbsAreAnAverageHarvestAtTheirPrice()
	{
		RunEstimate estimate = RunEstimate.of(run("herb_catherby"), crops(), RunEstimateTest::price);

		double herbs = 6 * 256.0 / 175;
		assertEquals(27 + 30.5 * herbs, estimate.getXp(), 1e-6);
		assertEquals("a seed and a bucket", 40_000 + 1_500, estimate.getCost());
		assertEquals(Math.round(7_000 * herbs), estimate.getHarvestValue());
		assertEquals(estimate.getHarvestValue() - estimate.getCost(), estimate.profit());
	}

	@Test
	public void theFarmersOutfitAddsItsXpAndTabletsCost()
	{
		CropSetup setup = crops();
		LoadoutPlannerTest.own(setup, Gear.FARMERS_OUTFIT);
		RunProfile run = run("tree_falador");
		run.setTeleport(0, "camelot_tablet");
		RunEstimate estimate = RunEstimate.of(run, setup, RunEstimateTest::price);

		assertEquals((145.5 + 13768.3) * 1.025, estimate.getXp(), 1e-6);
		assertEquals(100_000 + 25 * 1_000 + 200 + 600, estimate.getCost());
	}

	@Test
	public void aBottomlessBucketUseIsHalfABucketOfUltracompost()
	{
		CropSetup setup = crops();
		setup.setCompost(Compost.BOTTOMLESS);
		RunEstimate estimate = RunEstimate.of(run("herb_catherby"), setup, RunEstimateTest::price);

		assertEquals(40_000 + 750, estimate.getCost());
	}

	@Test
	public void aMissingPriceIsFlagged()
	{
		CropSetup setup = crops();
		setup.choice(PatchType.FRUIT_TREE).setCrop("dragonfruit");
		RunEstimate estimate = RunEstimate.of(run("fruit_tree_catherby"), setup, RunEstimateTest::price);

		assertTrue(estimate.isPricesMissing());
		assertEquals(1, estimate.getPatches());
	}

	private static long price(int itemId)
	{
		return PRICES.getOrDefault(itemId, 0L);
	}

	private static CropSetup crops()
	{
		CropSetup setup = new CropSetup();
		setup.choice(PatchType.HERB).setCrop("ranarr");
		setup.choice(PatchType.TREE).setCrop("magic");
		return setup;
	}

	private static RunProfile run(String... patchKeys)
	{
		RunProfile run = new SavedRuns().create("Estimate");
		for (String key : patchKeys)
		{
			run.add(RunStop.patch(key));
		}
		return run;
	}
}
