package com.patchpilot.guide;

import static org.junit.Assert.assertEquals;
import com.patchpilot.data.PatchType;
import com.patchpilot.plan.LoadoutPlanner;
import com.patchpilot.plan.ShoppingList;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.setup.RunProfile;
import com.patchpilot.setup.RunStop;
import com.patchpilot.setup.SavedRuns;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class StockWatcherTest
{
	private static final Map<Integer, Integer> NOTHING = Collections.emptyMap();

	@Test
	public void whatLeavesTheCollectionBoxAndDoesntReachTheBagIsBanked()
	{
		assertEquals(one(ItemID.COCONUT, 25),
			StockWatcher.collectedToBank(one(ItemID.COCONUT, 25), NOTHING, NOTHING, NOTHING));
		assertEquals("collected to the inventory", NOTHING, StockWatcher.collectedToBank(one(ItemID.COCONUT, 25),
			NOTHING, one(ItemID.COCONUT, 3), one(ItemID.COCONUT, 28)));
		assertEquals("as many as fitted, the rest banked", one(ItemID.COCONUT, 15),
			StockWatcher.collectedToBank(one(ItemID.COCONUT, 25), NOTHING, NOTHING, one(ItemID.COCONUT, 10)));
	}

	@Test
	public void buyingMoreOrSellingFromTheBagBanksNothing()
	{
		assertEquals(NOTHING, StockWatcher.collectedToBank(one(ItemID.COCONUT, 5), one(ItemID.COCONUT, 25), NOTHING,
			NOTHING));
		assertEquals(NOTHING, StockWatcher.collectedToBank(one(ItemID.COCONUT, 5), one(ItemID.COCONUT, 5),
			one(ItemID.COCONUT, 9), NOTHING));
	}

	@Test
	public void theExchangeListsWhatsStillShort()
	{
		CropSetup setup = new CropSetup();
		setup.choice(PatchType.TREE).setCrop("magic");
		RunProfile run = new SavedRuns().create("Trees");
		run.add(RunStop.patch("tree_falador"));
		run.add(RunStop.patch("tree_varrock"));
		ShoppingList list = ShoppingList.of(run, setup, patch -> LoadoutPlanner.Visit.FULL);

		Map<Integer, Integer> all = new HashMap<>();
		all.put(ItemID.PLANTPOT_MAGIC_TREE_SAPLING, 2);
		all.put(ItemID.COCONUT, 50);
		assertEquals("everything when the bank hasn't been seen", all, ExchangeHelper.toBuy(list, null, NOTHING));

		Map<Integer, Integer> stock = new HashMap<>();
		stock.put(ItemID.PLANTPOT_MAGIC_TREE_SAPLING, 2);
		stock.put(ItemID.COCONUT, 20);
		assertEquals(one(ItemID.COCONUT, 30), ExchangeHelper.toBuy(list, stock, NOTHING));
	}

	private static Map<Integer, Integer> one(int itemId, int quantity)
	{
		return Collections.singletonMap(itemId, quantity);
	}
}
