package com.patchpilot.guide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import com.patchpilot.data.PatchType;
import com.patchpilot.plan.StopTasks;
import com.patchpilot.plan.Task;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.status.Growth;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;

public class ArrivalTest
{
	private static final int CATHERBY = 11062;
	private static final int AUBURNVALE = 5427;
	private static final String TREE = "tree_auburnvale";

	private final Arrival arrival = new Arrival();

	@Before
	public void longInCatherby()
	{
		arrival.at(CATHERBY, 1_000);
	}

	@Test
	public void aWrongReadingOnArrivalTicksNothing()
	{
		assertEquals("as it looked without waiting", EnumSet.of(Task.REMOVE), tasks(PatchType.TREE, "45:1", "200:2"));

		arrival.at(AUBURNVALE, 1_880);
		arrival.add(TREE, "45:1", "200:2");
		arrival.add(TREE, "200:2", "45:2");
		Map<String, Arrival.Change> settled = arrival.settled(1_883);

		Arrival.Change change = settled.get(TREE);
		assertEquals(Collections.emptySet(), tasks(PatchType.TREE, change.getBefore(), change.getAfter()));
	}

	@Test
	public void aWrongPlantingOnArrivalTicksNothing()
	{
		assertTrue(tasks(PatchType.TREE, "45:1", "8:2").contains(Task.PLANT));

		arrival.at(AUBURNVALE, 1_880);
		arrival.add(TREE, "45:1", "8:2");
		arrival.add(TREE, "8:2", "45:2");
		Arrival.Change change = arrival.settled(1_883).get(TREE);

		assertEquals(Collections.emptySet(), tasks(PatchType.TREE, change.getBefore(), change.getAfter()));
	}

	@Test
	public void whatWasReallyDoneIsTickedOnceItSettles()
	{
		arrival.at(AUBURNVALE, 1_880);
		arrival.add(TREE, "45:1", "200:2");
		arrival.add(TREE, "200:2", "45:2");
		arrival.add(TREE, "45:2", "46:3");
		Arrival.Change change = arrival.settled(1_883).get(TREE);

		assertEquals(EnumSet.of(Task.CHECK), tasks(PatchType.TREE, change.getBefore(), change.getAfter()));
	}

	@Test
	public void waitsThreeTicksAfterArriving()
	{
		assertFalse(arrival.holds(TREE, 1_100));
		arrival.at(AUBURNVALE, 1_880);
		assertTrue(arrival.holds(TREE, 1_881));
		arrival.at(AUBURNVALE, 1_882);
		assertTrue(arrival.holds(TREE, 1_882));
		arrival.add(TREE, "45:1", "200:2");
		assertTrue(arrival.settled(1_882).isEmpty());
		assertFalse("nothing held for it", arrival.holds("calquat_kastori", 1_883));
		assertTrue("a late correction joins what's held", arrival.holds(TREE, 1_883));
		assertEquals(1, arrival.settled(1_883).size());
		assertFalse(arrival.holds(TREE, 1_883));
		assertTrue("given once", arrival.settled(1_884).isEmpty());
	}

	@Test
	public void loggingInCountsAsArriving()
	{
		arrival.clear();
		assertTrue(arrival.holds(TREE, 5_000));
		arrival.at(CATHERBY, 5_000);
		assertTrue(arrival.holds(TREE, 5_002));
		assertFalse(arrival.holds(TREE, 5_003));
	}

	private static Set<Task> tasks(PatchType type, String before, String after)
	{
		return StopTasks.doneBetween(type, new CropSetup(), Growth.read(type, before), Growth.read(type, after));
	}
}
