package com.patchpilot.guide;

import static org.junit.Assert.assertEquals;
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
		CropSetup setup = new CropSetup();
		setup.choice(PatchType.TREE).setCrop("magic");
		setup.choice(PatchType.CELASTRUS).setCrop("celastrus");
		RunProfile run = new SavedRuns().create("Trees");
		run.add(RunStop.patch("tree_falador"));
		run.add(RunStop.patch("celastrus_farming_guild").withTeleport("skills_necklace_farming_guild"));
		Leg leg = LoadoutPlanner.plan(run, setup).get(0);

		Set<Integer> bank = new HashSet<>(Arrays.asList(ItemID.DRAGON_AXE, ItemID.JEWL_NECKLACE_OF_SKILLS_4));
		List<Integer> layout = BankFilter.layout(leg, bank::contains);

		assertEquals(Arrays.asList(ItemID.SPADE, ItemID.RAKE, ItemID.DRAGON_AXE, ItemID.PLANTPOT_MAGIC_TREE_SAPLING,
			ItemID.PLANTPOT_CELASTRUS_TREE_SAPLING, ItemID.BUCKET_ULTRACOMPOST, ItemID.COCONUT, ItemID.CACTUS_POTATO,
			ItemID.COINS, ItemID.JEWL_NECKLACE_OF_SKILLS_4), layout);
	}
}
