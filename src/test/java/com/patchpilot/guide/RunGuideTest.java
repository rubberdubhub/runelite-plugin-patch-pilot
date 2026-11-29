package com.patchpilot.guide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.data.PatchType;
import com.patchpilot.plan.LoadoutItem;
import com.patchpilot.plan.LoadoutPlanner;
import com.patchpilot.plan.ShoppingList;
import com.patchpilot.plan.Leg;
import com.patchpilot.plan.Task;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.setup.RunProfile;
import com.patchpilot.setup.RunProgress;
import com.patchpilot.setup.RunStop;
import com.patchpilot.setup.SavedRuns;
import com.patchpilot.status.PatchStatus;
import com.patchpilot.status.Plant;
import com.patchpilot.status.StatusSource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.gameval.ItemID;
import org.junit.Before;
import org.junit.Test;

public class RunGuideTest
{
	private SavedRuns runs;
	private RunProfile herbs;
	private CropSetup crops;
	private final List<RunProgress> saved = new ArrayList<>();
	private final Map<String, PatchStatus> statuses = new HashMap<>();
	private final Set<String> composted = new HashSet<>();
	private final Set<String> paidFor = new HashSet<>();
	private int changes;
	private RunGuide guide;

	private final StatusSource timeTracking = new StatusSource()
	{
		@Override
		public PatchStatus status(PatchLocation patch)
		{
			return statuses.getOrDefault(patch.getKey(), PatchStatus.unknown());
		}

		@Override
		public boolean isComposted(PatchLocation patch)
		{
			return composted.contains(patch.getKey());
		}

		@Override
		public boolean isProtected(PatchLocation patch)
		{
			return paidFor.contains(patch.getKey());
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

	@Before
	public void setUp()
	{
		runs = new SavedRuns();
		herbs = runs.create("Herb run");
		herbs.add(RunStop.patch("herb_catherby"));
		herbs.add(RunStop.bank("seers_village"));
		herbs.add(RunStop.patch("herb_falador"));
		crops = new CropSetup();
		crops.choice(PatchType.HERB).setCrop("ranarr");
		guide = new RunGuide(() -> runs, () -> crops, timeTracking, saved::add);
		guide.onChange(() -> changes++);
	}

	@Test
	public void startsByGettingTheLoadoutWhenTheRunBeginsWithAPatch()
	{
		guide.start(herbs.getId());

		assertTrue(guide.isDoing(herbs.getId()));
		assertEquals(RunProgress.START, guide.progress().getStop());
		assertTrue(guide.progress().getStartedAt() > 0);
		assertNull("nowhere to go yet", guide.target());
		assertEquals(1, saved.size());
	}

	@Test
	public void theLoadoutStepIsDoneOnceEverythingIsHeld()
	{
		guide.start(herbs.getId());
		guide.setHeld(Collections.singletonMap(ItemID.SPADE, 1));
		assertEquals(RunProgress.START, guide.progress().getStop());

		guide.setHeld(loadoutAt(RunProgress.START));
		assertEquals(0, guide.progress().getStop());
		Target target = guide.target();
		assertEquals("Catherby herb", target.getLabel());
		assertEquals("herb_catherby", target.getPatchKey());
		assertEquals(ItemID.RANARR_WEED, target.getPictureItemId());
	}

	@Test
	public void startWaitsForAnOpenBankToClose()
	{
		guide.start(herbs.getId());
		guide.setBankOpen(true);
		guide.setHeld(loadoutAt(RunProgress.START));
		assertEquals("there may be things to deposit", RunProgress.START, guide.progress().getStop());

		guide.setBankOpen(false);
		assertEquals(0, guide.progress().getStop());
	}

	@Test
	public void startingWithEveryPatchGrowingEndsTheRunWithTheBankOpenToo()
	{
		growing("herb_catherby", Plant.RANARR);
		growing("herb_falador", Plant.RANARR);
		guide.setBankOpen(true);

		guide.start(herbs.getId());
		assertNull(guide.progress());
	}

	@Test
	public void whatsHeldOnlyRedrawsTheRunAtALoadoutStep()
	{
		guide.start(herbs.getId());
		int before = changes;
		guide.setHeld(Collections.singletonMap(ItemID.SPADE, 1));
		assertEquals("the loadout's ticks follow it", before + 1, changes);

		guide.goTo(0);
		before = changes;
		guide.setHeld(Collections.singletonMap(ItemID.UNIDENTIFIED_RANARR, 9));
		assertEquals("at a patch the herbs landing changes nothing shown", before, changes);
	}

	@Test
	public void startingWithTheLoadoutAlreadyHeldGoesStraightToTheFirstPatch()
	{
		guide.setHeld(loadoutAt(RunProgress.START));
		guide.start(herbs.getId());

		assertEquals(0, guide.progress().getStop());
		assertTrue(guide.isStepDone(RunProgress.START));
	}

	@Test
	public void plantingAPatchMovesTheRunOn()
	{
		guide.restore(new RunProgress(herbs.getId(), 0));
		guide.tasksDone("herb_catherby", EnumSet.of(Task.HARVEST));
		assertEquals(0, guide.progress().getStop());
		assertEquals(EnumSet.of(Task.HARVEST), guide.done("herb_catherby"));

		guide.tasksDone("herb_catherby", EnumSet.of(Task.PLANT));
		assertEquals(1, guide.progress().getStop());
		assertTrue(guide.isStepDone(0));
		assertEquals("kept for the character", 1, saved.get(saved.size() - 1).getStop());
		assertTrue(saved.get(saved.size() - 1).done().get("herb_catherby").contains("PLANT"));
	}

	@Test
	public void aBankStopIsDoneWhenTheBankClosesWithTheLoadoutHeld()
	{
		guide.restore(new RunProgress(herbs.getId(), 1));
		Map<Integer, Integer> loadout = loadoutAt(1);
		guide.setHeld(loadout);
		assertEquals("the bank hasn't been visited", 1, guide.progress().getStop());

		guide.setBankOpen(true);
		assertEquals("still open", 1, guide.progress().getStop());
		guide.setBankOpen(false);
		assertEquals(2, guide.progress().getStop());
	}

	@Test
	public void closingTheBankWithoutTheLoadoutStaysPut()
	{
		guide.restore(new RunProgress(herbs.getId(), 1));
		guide.setBankOpen(true);
		guide.setBankOpen(false);
		assertEquals(1, guide.progress().getStop());
	}

	@Test
	public void patchesDoneOutOfOrderAreSkipped()
	{
		RunProfile three = runs.create("Three herbs");
		three.add(RunStop.patch("herb_catherby"));
		three.add(RunStop.patch("herb_falador"));
		three.add(RunStop.patch("herb_ardougne"));
		guide.restore(new RunProgress(three.getId(), 0));

		guide.tasksDone("herb_ardougne", EnumSet.of(Task.PLANT));
		assertEquals("not the current stop", 0, guide.progress().getStop());
		guide.tasksDone("herb_catherby", EnumSet.of(Task.PLANT));
		assertEquals(1, guide.progress().getStop());
		guide.tasksDone("herb_falador", EnumSet.of(Task.PLANT));
		assertNull("Ardougne was already done, so the run is over", guide.progress());
	}

	@Test
	public void movesBackAndForthByHandAndEndsAfterTheLastStop()
	{
		guide.start(herbs.getId());
		guide.next();
		guide.next();
		Target bank = guide.target();
		assertEquals("Seers' Village bank", bank.getLabel());
		assertNull(bank.getPatchType());

		guide.back();
		guide.back();
		guide.back();
		assertEquals("can't go back past the start", RunProgress.START, guide.progress().getStop());

		guide.goTo(2);
		guide.next();
		assertNull("finished", guide.progress());
		assertNull("forgotten", saved.get(saved.size() - 1));
	}

	@Test
	public void restoringDoesntSaveAgain()
	{
		guide.restore(new RunProgress(herbs.getId(), 2));

		assertEquals(2, guide.progress().getStop());
		assertTrue(saved.isEmpty());
	}

	@Test
	public void progressForAMissingRunOrStopIsDroppedOrKeptInRange()
	{
		guide.restore(new RunProgress("no-such-run", 0));
		assertNull(guide.progress());

		guide.restore(new RunProgress(herbs.getId(), 9));
		assertEquals("the last stop", 2, guide.progress().getStop());
	}

	@Test
	public void followsEditsToTheRun()
	{
		guide.restore(new RunProgress(herbs.getId(), 2));

		herbs.remove(2);
		guide.refresh();
		assertEquals("its stop was removed", 1, guide.progress().getStop());
		assertEquals(1, saved.get(saved.size() - 1).getStop());

		runs.delete(herbs.getId());
		guide.refresh();
		assertNull(guide.progress());
		assertFalse(guide.isDoing(herbs.getId()));
	}

	@Test
	public void onlyRealChangesAreAnnounced()
	{
		guide.start(herbs.getId());
		int before = changes;
		guide.refresh();
		guide.back();
		guide.tasksDone("herb_ardougne", EnumSet.of(Task.PLANT));
		assertEquals(before, changes);
	}

	@Test
	public void startingARunAgainSkipsThePatchesItAlreadyPlanted()
	{
		guide.start(herbs.getId());
		guide.setHeld(loadoutAt(RunProgress.START));
		guide.tasksDone("herb_catherby", EnumSet.of(Task.PLANT));
		growing("herb_catherby", Plant.RANARR);
		guide.end();

		guide.start(herbs.getId());
		assertEquals("Start and Catherby are skipped, so straight to the bank", 1, guide.progress().getStop());
		assertTrue(guide.isWaiting("herb_catherby"));
		assertTrue(guide.isStepDone(0));
		assertEquals(EnumSet.of(Task.PLANT), guide.done("herb_catherby"));
	}

	@Test
	public void aBankWithNothingToFetchIsSkippedAndTheRunEndsWhenAllThatsLeftIsGrowing()
	{
		growing("herb_falador", Plant.RANARR);
		guide.restore(new RunProgress(herbs.getId(), 0));

		guide.tasksDone("herb_catherby", EnumSet.of(Task.PLANT));
		assertNull("the bank was only there for Falador", guide.progress());
	}

	@Test
	public void aMiddleBankIsSkippedAndTheLastOneKept()
	{
		RunProfile run = runs.create("Three legs");
		run.add(RunStop.patch("herb_catherby"));
		run.add(RunStop.bank("seers_village"));
		run.add(RunStop.patch("herb_falador"));
		run.add(RunStop.patch("herb_ardougne"));
		run.add(RunStop.bank("catherby"));
		run.add(RunStop.patch("herb_hosidius"));
		growing("herb_falador", Plant.RANARR);
		growing("herb_ardougne", Plant.RANARR);
		guide.restore(new RunProgress(run.getId(), 0));

		guide.tasksDone("herb_catherby", EnumSet.of(Task.PLANT));
		assertEquals(4, guide.progress().getStop());
	}

	@Test
	public void aBankIsKeptWhileOneOfItsPatchesIsReady()
	{
		herbs.add(RunStop.patch("herb_ardougne"));
		growing("herb_falador", Plant.RANARR);
		guide.restore(new RunProgress(herbs.getId(), 0));

		guide.tasksDone("herb_catherby", EnumSet.of(Task.PLANT));
		assertEquals(1, guide.progress().getStop());
	}

	@Test
	public void aRunThatStartsAtABankWithNothingToFetchSkipsIt()
	{
		RunProfile run = runs.create("Bank first");
		run.add(RunStop.bank("seers_village"));
		run.add(RunStop.patch("herb_falador"));
		run.add(RunStop.bank("catherby"));
		run.add(RunStop.patch("herb_ardougne"));
		growing("herb_falador", Plant.RANARR);

		guide.start(run.getId());
		assertEquals(2, guide.progress().getStop());
	}

	@Test
	public void paymentsBroughtForwardCountAtTheNextBank()
	{
		crops.choice(PatchType.TREE).setCrop("magic");
		RunProfile run = runs.create("Trees with a bank");
		run.add(RunStop.patch("tree_lumbridge"));
		run.add(RunStop.bank("seers_village"));
		run.add(RunStop.patch("tree_falador"));
		guide.start(run.getId());
		assertEquals(50, quantity(guide.loadoutFor(RunProgress.START), "Coconut"));

		guide.restore(new RunProgress(run.getId(), 1));
		assertEquals(25, quantity(guide.loadoutFor(1), "Coconut"));
	}

	@Test
	public void startingARunWithEveryPatchGrowingEndsIt()
	{
		growing("herb_catherby", Plant.RANARR);
		growing("herb_falador", Plant.RANARR);

		guide.start(herbs.getId());
		assertNull(guide.progress());
		assertFalse(guide.isDoing(herbs.getId()));
	}

	@Test
	public void theStopYoureAtWaitsForItsTickWhenThePatchStartsGrowing()
	{
		guide.restore(new RunProgress(herbs.getId(), 0));
		growing("herb_catherby", Plant.RANARR);
		guide.setHeld(Collections.singletonMap(ItemID.UNIDENTIFIED_RANARR, 9));
		guide.refresh();
		assertEquals("Time Tracking saw the seed go in, but the tick is held back", 0, guide.progress().getStop());

		guide.tasksDone("herb_catherby", EnumSet.of(Task.PLANT));
		assertEquals(1, guide.progress().getStop());
	}

	@Test
	public void aGrowingTreeNotYetPaidForIsVisitedJustToPay()
	{
		RunProfile trees = trees();
		growing("tree_lumbridge", Plant.MAGIC);
		composted.add("tree_lumbridge");

		guide.start(trees.getId());
		Leg leg = guide.loadoutFor(RunProgress.START);
		assertEquals("only Falador's sapling", 1, quantity(leg, "Magic sapling"));
		assertEquals("both trees' payments", 50, quantity(leg, "Coconut"));
		assertEquals("only Falador's tree to remove", 200, quantity(leg, "Coins"));
		assertEquals(1, quantity(leg, "Lumbridge tablet"));
		assertFalse(guide.isWaiting("tree_lumbridge"));
		assertEquals(EnumSet.of(Task.COMPOST, Task.PLANT), guide.done("tree_lumbridge"));

		guide.next();
		assertEquals(0, guide.progress().getStop());
		paidFor.add("tree_lumbridge");
		guide.tasksDone("tree_lumbridge", EnumSet.of(Task.PROTECT));
		assertEquals(1, guide.progress().getStop());
	}

	@Test
	public void aGrowingTreePaidForOrNotTheChosenCropIsSkipped()
	{
		RunProfile trees = trees();
		trees.add(RunStop.patch("tree_varrock"));
		growing("tree_lumbridge", Plant.MAGIC);
		paidFor.add("tree_lumbridge");
		growing("tree_falador", Plant.YEW);

		guide.start(trees.getId());
		Leg leg = guide.loadoutFor(RunProgress.START);
		assertEquals(1, leg.getPatches().size());
		assertEquals("no coconuts for a yew", 25, quantity(leg, "Coconut"));
		assertEquals(0, quantity(leg, "Lumbridge tablet"));
		assertTrue(guide.isWaiting("tree_lumbridge"));
		assertTrue(guide.isWaiting("tree_falador"));

		guide.next();
		assertEquals(2, guide.progress().getStop());
	}

	@Test
	public void theShoppingListFollowsThePatches()
	{
		RunProfile trees = trees();
		growing("tree_lumbridge", Plant.MAGIC);
		assertEquals("only to pay for", 0, bought(trees, ShoppingList.Group.PLANT, "Lumbridge tablet"));
		assertEquals(1, bought(trees, ShoppingList.Group.PLANT, "Magic sapling"));
		assertEquals(50, bought(trees, ShoppingList.Group.PAYMENTS, "Coconut"));

		paidFor.add("tree_lumbridge");
		assertEquals(25, bought(trees, ShoppingList.Group.PAYMENTS, "Coconut"));
		growing("tree_falador", Plant.YEW);
		assertTrue(guide.shoppingList(trees).isEmpty());
	}

	@Test
	public void theShoppingListOfTheRunUnderWayLeavesOutWhatsPlanted()
	{
		RunProfile trees = trees();
		guide.restore(new RunProgress(trees.getId(), 0));
		guide.tasksDone("tree_lumbridge", EnumSet.of(Task.PLANT, Task.PROTECT));

		assertEquals(1, bought(trees, ShoppingList.Group.PLANT, "Magic sapling"));
		assertEquals(trees, guide.shoppingRun());
		guide.setShoppingRun(herbs.getId());
		assertEquals(herbs, guide.shoppingRun());
	}

	private int bought(RunProfile run, ShoppingList.Group group, String name)
	{
		for (LoadoutItem item : guide.shoppingList(run).items(group))
		{
			if (item.getName().equals(name))
			{
				return item.getQuantity();
			}
		}
		return 0;
	}

	private RunProfile trees()
	{
		crops.choice(PatchType.TREE).setCrop("magic");
		RunProfile trees = runs.create("Trees");
		trees.add(RunStop.patch("tree_lumbridge").withTeleport("lumbridge_tablet"));
		trees.add(RunStop.patch("tree_falador"));
		return trees;
	}

	private void growing(String patchKey, Plant plant)
	{
		statuses.put(patchKey, PatchStatus.of(PatchStatus.Kind.GROWING, plant, 3600));
	}

	private static int quantity(Leg leg, String name)
	{
		for (LoadoutItem item : leg.getLoadout())
		{
			if (item.getName().equals(name))
			{
				return item.getQuantity();
			}
		}
		return 0;
	}

	private Map<Integer, Integer> loadoutAt(int step)
	{
		Map<Integer, Integer> held = new HashMap<>();
		for (Leg leg : LoadoutPlanner.plan(herbs, crops))
		{
			if (leg.getStopIndex() == step)
			{
				for (LoadoutItem item : leg.getLoadout())
				{
					held.put(item.getItemId(), item.getQuantity());
				}
			}
		}
		return held;
	}
}
