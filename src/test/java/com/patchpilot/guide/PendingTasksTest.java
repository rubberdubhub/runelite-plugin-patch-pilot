package com.patchpilot.guide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import com.patchpilot.plan.Task;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import org.junit.Test;

public class PendingTasksTest
{
	@Test
	public void tickedAtOnceWhenThePlayersStill()
	{
		PendingTasks pending = new PendingTasks();
		pending.add("herb_catherby", EnumSet.of(Task.PLANT));

		assertEquals(Collections.singletonMap("herb_catherby", EnumSet.of(Task.PLANT)), pending.releaseIfStill(false));
		assertTrue("nothing left", pending.tick(false).isEmpty());
	}

	@Test
	public void heldWhileTheLastHerbsBeingPicked()
	{
		PendingTasks pending = new PendingTasks();
		pending.add("herb_catherby", EnumSet.of(Task.HARVEST));

		assertTrue(pending.releaseIfStill(true).isEmpty());
		assertTrue(pending.tick(true).isEmpty());
		assertEquals("ticked once the animation stops", Collections.singletonMap("herb_catherby",
			EnumSet.of(Task.HARVEST)), pending.tick(false));
	}

	@Test
	public void neverHeldLongerThanAFewTicks()
	{
		PendingTasks pending = new PendingTasks();
		pending.add("herb_catherby", EnumSet.of(Task.HARVEST));
		for (int tick = 1; tick < PendingTasks.MAX_WAIT_TICKS; tick++)
		{
			assertTrue("tick " + tick, pending.tick(true).isEmpty());
		}
		assertEquals("straight on to composting: ticked anyway", 1, pending.tick(true).size());
	}

	@Test
	public void aChangeThatTicksNothingIsHeldToo()
	{
		PendingTasks pending = new PendingTasks();
		pending.add("herb_catherby", EnumSet.noneOf(Task.class));

		assertTrue(pending.tick(true).isEmpty());
		assertEquals(Collections.singletonMap("herb_catherby", EnumSet.noneOf(Task.class)), pending.tick(false));
	}

	@Test
	public void tasksSeenWhileHeldGoTogether()
	{
		PendingTasks pending = new PendingTasks();
		pending.add("herb_catherby", EnumSet.of(Task.HARVEST));
		pending.add("herb_catherby", EnumSet.of(Task.COMPOST));
		pending.add("flower_catherby", EnumSet.of(Task.PLANT));

		Map<String, Set<Task>> released = pending.tick(false);
		assertEquals(EnumSet.of(Task.HARVEST, Task.COMPOST), released.get("herb_catherby"));
		assertEquals(EnumSet.of(Task.PLANT), released.get("flower_catherby"));
	}
}
