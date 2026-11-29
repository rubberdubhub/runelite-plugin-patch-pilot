package com.patchpilot.plan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import com.patchpilot.data.PatchCatalog;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.data.PatchType;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.status.CropState;
import com.patchpilot.status.Growth;
import com.patchpilot.status.PatchReading;
import com.patchpilot.status.Plant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class StopTasksTest
{
	private static final PatchLocation HERB = PatchCatalog.find("herb_catherby");
	private static final PatchLocation TREE = PatchCatalog.find("tree_falador");
	private static final PatchLocation FRUIT = PatchCatalog.find("fruit_tree_catherby");
	private static final PatchLocation CALQUAT = PatchCatalog.find("calquat_tai_bwo_wannai");
	private static final PatchLocation ALLOTMENT = PatchCatalog.find("allotment_catherby_north");
	private static final PatchLocation FLOWER = PatchCatalog.find("flower_catherby");

	private static final PatchReading WEEDY = new PatchReading(Plant.WEEDS, CropState.GROWING, 3);
	private static final PatchReading RAKED = new PatchReading(Plant.WEEDS, CropState.GROWING, 0);
	private static final PatchReading HERBS_READY = new PatchReading(Plant.RANARR, CropState.HARVESTABLE, 2);
	private static final PatchReading HERBS_PLANTED = new PatchReading(Plant.RANARR, CropState.GROWING, 0);
	private static final PatchReading HERBS_GROWING = new PatchReading(Plant.RANARR, CropState.GROWING, 2);
	private static final PatchReading HERBS_DEAD = new PatchReading(Plant.ANY_HERB, CropState.DEAD, 1);
	private static final PatchReading MAGIC_UNCHECKED = new PatchReading(Plant.MAGIC, CropState.GROWING, 12);
	private static final PatchReading MAGIC_CHECKED = new PatchReading(Plant.MAGIC, CropState.HARVESTABLE, 0);
	private static final PatchReading MAGIC_PLANTED = new PatchReading(Plant.MAGIC, CropState.GROWING, 0);
	private static final PatchReading YEW_UNCHECKED = new PatchReading(Plant.YEW, CropState.GROWING, 10);

	@Test
	public void aGrownProtectedTreeIsCheckedRemovedPlantedAndPaidFor()
	{
		List<StopTasks.Line> lines = StopTasks.lines(TREE, crops(), MAGIC_UNCHECKED, none());

		assertEquals(Arrays.asList("Check the tree's health", "Pay the gardener to remove the tree",
			"Plant the magic sapling", "Pay the gardener to protect it"), labels(lines));
	}

	@Test
	public void anUnprotectedTreeIsCompostedToo()
	{
		CropSetup setup = crops();
		setup.choice(PatchType.TREE).setProtect(false);

		assertEquals(EnumSet.of(Task.CHECK, Task.REMOVE, Task.COMPOST, Task.PLANT),
			tasks(StopTasks.lines(TREE, setup, MAGIC_UNCHECKED, none())));
	}

	@Test
	public void herbsArePickedCompostedAndPlanted()
	{
		assertEquals(Arrays.asList("Pick the herbs", "Compost the patch", "Plant the ranarr seed"),
			labels(StopTasks.lines(HERB, crops(), HERBS_READY, none())));
	}

	@Test
	public void anEmptyPatchOnlyNeedsRakingIfWeedsHaveGrown()
	{
		assertEquals(EnumSet.of(Task.COMPOST, Task.PLANT), tasks(StopTasks.lines(HERB, crops(), RAKED, none())));
		assertEquals(EnumSet.of(Task.RAKE, Task.COMPOST, Task.PLANT), tasks(StopTasks.lines(HERB, crops(), WEEDY, none())));
	}

	@Test
	public void anAllotmentIsHarvestedCompostedSownAndPaidFor()
	{
		assertEquals(Arrays.asList("Harvest the crop", "Compost the patch", "Plant 3 potato seeds",
			"Pay the gardener to protect it"), labels(StopTasks.lines(ALLOTMENT, crops(), null, none())));
		assertEquals("picked bare, as herbs are", EnumSet.of(Task.HARVEST), StopTasks.doneBetween(PatchType.ALLOTMENT,
			crops(), new PatchReading(Plant.POTATO, CropState.HARVESTABLE, 2), RAKED));
	}

	@Test
	public void aFlowerPatchHasNoGardenerToPay()
	{
		assertEquals(Arrays.asList("Pick the flowers", "Compost the patch", "Plant the marigold seed"),
			labels(StopTasks.lines(FLOWER, crops(), null, none())));
		assertEquals("Clear the dead flowers", StopTasks.lines(FLOWER, crops(),
			new PatchReading(Plant.MARIGOLD, CropState.DEAD, 1), none()).get(0).getLabel());
	}

	@Test
	public void theNextTasksItemsArePickedOut()
	{
		CropSetup setup = crops();
		assertEquals("picking needs nothing held", Collections.emptySet(),
			StopTasks.itemsNext(PatchType.HERB, setup, StopTasks.lines(HERB, setup, HERBS_READY, none())));
		assertEquals(Collections.singleton(setup.compost().getItemId()), StopTasks.itemsNext(PatchType.HERB, setup,
			StopTasks.lines(HERB, setup, HERBS_READY, EnumSet.of(Task.HARVEST))));
		assertEquals(Collections.singleton(ItemID.RANARR_SEED), StopTasks.itemsNext(PatchType.HERB, setup,
			StopTasks.lines(HERB, setup, HERBS_READY, EnumSet.of(Task.HARVEST, Task.COMPOST))));
		assertEquals("all done", Collections.emptySet(), StopTasks.itemsNext(PatchType.HERB, setup,
			StopTasks.lines(HERB, setup, HERBS_PLANTED, EnumSet.of(Task.HARVEST, Task.COMPOST, Task.PLANT))));
		assertEquals(Collections.singleton(ItemID.RAKE),
			StopTasks.itemsNext(PatchType.HERB, setup, StopTasks.lines(HERB, setup, WEEDY, none())));
		assertEquals(Collections.singleton(ItemID.SPADE),
			StopTasks.itemsNext(PatchType.HERB, setup, StopTasks.lines(HERB, setup, HERBS_DEAD, none())));
	}

	@Test
	public void theGardenersPaidWithWhatTheyTake()
	{
		CropSetup setup = crops();
		assertEquals("coins to remove the tree", Collections.singleton(ItemID.COINS), StopTasks.itemsNext(
			PatchType.TREE, setup, StopTasks.lines(TREE, setup, MAGIC_UNCHECKED, EnumSet.of(Task.CHECK))));
		assertEquals("coconuts, noted or not, to protect it",
			new HashSet<>(Arrays.asList(ItemID.COCONUT, ItemID.Cert.COCONUT)), StopTasks.itemsNext(PatchType.TREE,
				setup, StopTasks.lines(TREE, setup, MAGIC_PLANTED, EnumSet.of(Task.CHECK, Task.REMOVE, Task.PLANT))));
	}

	@Test
	public void aDeadPlantIsCleared()
	{
		List<StopTasks.Line> lines = StopTasks.lines(HERB, crops(), HERBS_DEAD, none());
		assertEquals("Clear the dead herbs", lines.get(0).getLabel());
	}

	@Test
	public void anUnseenPatchIsExpectedToBeGrown()
	{
		assertEquals(EnumSet.of(Task.CHECK, Task.HARVEST, Task.REMOVE, Task.PLANT, Task.PROTECT),
			tasks(StopTasks.lines(FRUIT, crops(), null, none())));
		assertEquals("the gardener chops a calquat down too", "Pay the gardener to remove the tree",
			StopTasks.lines(CALQUAT, crops(), null, none()).get(2).getLabel());
		for (StopTasks.Line line : StopTasks.lines(PatchCatalog.find("celastrus_farming_guild"), crops(), null, none()))
		{
			if (line.getTask() == Task.REMOVE)
			{
				assertEquals("a celastrus needs the axe first", "Chop the tree down and dig it up", line.getLabel());
			}
		}
	}

	@Test
	public void aCelastrusIsCompostedForItsBarkOnlyIfChosen()
	{
		PatchLocation celastrus = PatchCatalog.find("celastrus_farming_guild");
		CropSetup setup = crops();
		setup.choice(PatchType.CELASTRUS).setCrop("celastrus");
		List<StopTasks.Line> lines = StopTasks.lines(celastrus, setup, null, none());
		assertTrue(labels(lines).contains("Compost the patch (improves yield)"));

		setup.choice(PatchType.CELASTRUS).setCompost(false);
		assertFalse(tasks(StopTasks.lines(celastrus, setup, null, none())).contains(Task.COMPOST));

		setup.choice(PatchType.CELASTRUS).setProtect(false);
		assertTrue("unprotected, it's composted against disease",
			labels(StopTasks.lines(celastrus, setup, null, none())).contains("Compost the patch"));
	}

	@Test
	public void aCheckedCelastrusStillHasItsBarkToHarvest()
	{
		PatchLocation celastrus = PatchCatalog.find("celastrus_farming_guild");
		CropSetup setup = crops();
		setup.choice(PatchType.CELASTRUS).setCrop("celastrus");
		PatchReading checked = Growth.read(PatchType.CELASTRUS, "14:1");
		PatchReading bare = Growth.read(PatchType.CELASTRUS, "17:1");

		assertTrue(tasks(StopTasks.lines(celastrus, setup, checked, EnumSet.of(Task.CHECK))).contains(Task.HARVEST));
		assertFalse(tasks(StopTasks.lines(celastrus, setup, bare, none())).contains(Task.HARVEST));
		assertEquals("picked between two looks", EnumSet.of(Task.HARVEST),
			StopTasks.doneBetween(PatchType.CELASTRUS, setup, checked, bare));
		assertEquals(EnumSet.of(Task.HARVEST), StopTasks.doneBetween(PatchType.CELASTRUS, setup,
			Growth.read(PatchType.CELASTRUS, "16:1"), bare));
	}

	@Test
	public void theGardenerIsPaidOnceTheTreesCheckedAndOnceTheNewOnesPlanted()
	{
		assertEquals("check the tree first", null,
			StopTasks.gardenerNext(PatchType.TREE, StopTasks.lines(TREE, crops(), null, none())));
		assertEquals(Task.REMOVE, StopTasks.gardenerNext(PatchType.TREE,
			StopTasks.lines(TREE, crops(), null, EnumSet.of(Task.CHECK))));
		assertEquals("compost and plant first", null, StopTasks.gardenerNext(PatchType.TREE,
			StopTasks.lines(TREE, crops(), null, EnumSet.of(Task.CHECK, Task.REMOVE))));
		assertEquals("composting or not", Task.PROTECT, StopTasks.gardenerNext(PatchType.TREE,
			StopTasks.lines(TREE, crops(), null, EnumSet.of(Task.CHECK, Task.REMOVE, Task.PLANT))));
		assertEquals("a calquat's picked, then paid for", Task.REMOVE, StopTasks.gardenerNext(PatchType.CALQUAT,
			StopTasks.lines(CALQUAT, crops(), null, EnumSet.of(Task.CHECK, Task.HARVEST))));
		assertEquals("pick the fruit first", null, StopTasks.gardenerNext(PatchType.CALQUAT,
			StopTasks.lines(CALQUAT, crops(), null, EnumSet.of(Task.CHECK))));
	}

	@Test
	public void ticksThatDontBelongToTheKindOfPatchArentShown()
	{
		Set<Task> done = EnumSet.of(Task.CHECK, Task.HARVEST, Task.REMOVE, Task.PLANT);
		List<StopTasks.Line> lines = StopTasks.lines(TREE, crops(), MAGIC_PLANTED, done);

		assertEquals(EnumSet.of(Task.CHECK, Task.REMOVE, Task.PLANT, Task.PROTECT), tasks(lines));
	}

	@Test
	public void doneTasksStayTickedOnceThePatchHasMovedOn()
	{
		Set<Task> done = EnumSet.of(Task.HARVEST, Task.PLANT);
		List<StopTasks.Line> lines = StopTasks.lines(HERB, crops(), HERBS_PLANTED, done);

		assertEquals(EnumSet.of(Task.HARVEST, Task.COMPOST, Task.PLANT), tasks(lines));
		assertTrue(lines.get(0).isDone());
		assertFalse("compost wasn't seen", lines.get(1).isDone());
		assertTrue(lines.get(2).isDone());
	}

	@Test
	public void aStopIsDoneOncePlantedAndPaidFor()
	{
		assertTrue(StopTasks.isDone(HERB, crops(), EnumSet.of(Task.PLANT)));
		assertFalse(StopTasks.isDone(TREE, crops(), EnumSet.of(Task.PLANT)));
		assertTrue(StopTasks.isDone(TREE, crops(), EnumSet.of(Task.PLANT, Task.PROTECT)));
	}

	@Test
	public void changesInThePatchShowWhatWasDone()
	{
		assertEquals(EnumSet.of(Task.HARVEST), StopTasks.doneBetween(PatchType.HERB, crops(), HERBS_READY, RAKED));
		assertEquals(EnumSet.of(Task.CHECK),
			StopTasks.doneBetween(PatchType.TREE, crops(), MAGIC_UNCHECKED, MAGIC_CHECKED));
		assertEquals("no fruit on a magic tree", EnumSet.of(Task.REMOVE),
			StopTasks.doneBetween(PatchType.TREE, crops(), MAGIC_CHECKED, RAKED));
		assertEquals(EnumSet.of(Task.RAKE), StopTasks.doneBetween(PatchType.HERB, crops(), WEEDY, RAKED));
		assertEquals(EnumSet.of(Task.CLEAR), StopTasks.doneBetween(PatchType.HERB, crops(), HERBS_DEAD, RAKED));
		assertEquals(EnumSet.of(Task.HARVEST), StopTasks.doneBetween(PatchType.FRUIT_TREE, crops(),
			new PatchReading(Plant.DRAGONFRUIT, CropState.HARVESTABLE, 6),
			new PatchReading(Plant.DRAGONFRUIT, CropState.HARVESTABLE, 0)));
		assertTrue("growing on its own isn't a task", StopTasks.doneBetween(PatchType.HERB, crops(),
			HERBS_PLANTED, HERBS_GROWING).isEmpty());
		assertTrue(StopTasks.doneBetween(PatchType.HERB, crops(), null, HERBS_PLANTED).isEmpty());
	}

	@Test
	public void herbsAndAllotmentsArePickedOnceThePatchIsEmpty()
	{
		assertEquals(Arrays.asList(none(), none(), EnumSet.of(Task.HARVEST)),
			doneThrough(PatchType.HERB, "72:1", "73:2", "74:3", "3:4"));
		assertEquals(Arrays.asList(none(), none(), EnumSet.of(Task.HARVEST)),
			doneThrough(PatchType.ALLOTMENT, "60:1", "61:2", "62:3", "3:4"));
	}

	private static List<Set<Task>> doneThrough(PatchType type, String... values)
	{
		List<Set<Task>> done = new ArrayList<>();
		for (int i = 1; i < values.length; i++)
		{
			done.add(StopTasks.doneBetween(type, crops(), Growth.read(type, values[i - 1]),
				Growth.read(type, values[i])));
		}
		return done;
	}

	@Test
	public void plantingTicksOnlyWhatThePatchNeededFirst()
	{
		assertEquals("cleared already: nothing else to tick", EnumSet.of(Task.PLANT),
			StopTasks.doneBetween(PatchType.TREE, crops(), RAKED, MAGIC_PLANTED));
		assertEquals("weeds have to be raked before planting", EnumSet.of(Task.RAKE, Task.PLANT),
			StopTasks.doneBetween(PatchType.HERB, crops(), WEEDY, HERBS_PLANTED));
		assertEquals("the steps between were missed", EnumSet.of(Task.REMOVE, Task.PLANT),
			StopTasks.doneBetween(PatchType.TREE, crops(), MAGIC_CHECKED, MAGIC_PLANTED));
	}

	private static CropSetup crops()
	{
		CropSetup setup = new CropSetup();
		setup.choice(PatchType.HERB).setCrop("ranarr");
		setup.choice(PatchType.TREE).setCrop("magic");
		setup.choice(PatchType.FRUIT_TREE).setCrop("dragonfruit");
		setup.choice(PatchType.CALQUAT).setCrop("calquat");
		setup.choice(PatchType.ALLOTMENT).setCrop("potato");
		setup.choice(PatchType.FLOWER).setCrop("marigold");
		return setup;
	}

	private static Set<Task> none()
	{
		return EnumSet.noneOf(Task.class);
	}

	private static Set<Task> tasks(List<StopTasks.Line> lines)
	{
		Set<Task> tasks = EnumSet.noneOf(Task.class);
		for (StopTasks.Line line : lines)
		{
			tasks.add(line.getTask());
		}
		return tasks;
	}

	private static List<String> labels(List<StopTasks.Line> lines)
	{
		List<String> labels = new ArrayList<>();
		for (StopTasks.Line line : lines)
		{
			labels.add(line.getLabel());
		}
		return labels;
	}
}
