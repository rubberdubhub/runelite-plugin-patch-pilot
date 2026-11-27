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
	public void neverOnTheTickItsSeen()
	{
		PendingTasks pending = new PendingTasks();
		pending.add("herb_catherby", EnumSet.of(Task.PLANT), 10);

		assertTrue(pending.release(10, false).isEmpty());
		assertEquals(Collections.singletonMap("herb_catherby", EnumSet.of(Task.PLANT)), pending.release(11, false));
		assertTrue("nothing left", pending.release(12, false).isEmpty());
	}

	@Test
	public void heldWhileTheLastHerbsBeingPicked()
	{
		PendingTasks pending = new PendingTasks();
		pending.add("herb_catherby", EnumSet.of(Task.HARVEST), 10);

		assertTrue(pending.release(11, true).isEmpty());
		assertTrue(pending.release(12, true).isEmpty());
		assertEquals("ticked once the animation stops", Collections.singletonMap("herb_catherby",
			EnumSet.of(Task.HARVEST)), pending.release(13, false));
	}

	@Test
	public void neverHeldLongerThanAFewTicks()
	{
		PendingTasks pending = new PendingTasks();
		pending.add("herb_catherby", EnumSet.of(Task.HARVEST), 10);
		for (int tick = 11; tick < 10 + PendingTasks.MAX_TICKS; tick++)
		{
			assertTrue("tick " + tick, pending.release(tick, true).isEmpty());
		}
		assertEquals("straight on to composting: ticked anyway", 1,
			pending.release(10 + PendingTasks.MAX_TICKS, true).size());
	}

	@Test
	public void aChangeThatTicksNothingIsHeldToo()
	{
		PendingTasks pending = new PendingTasks();
		pending.add("herb_catherby", EnumSet.noneOf(Task.class), 10);

		assertTrue(pending.release(11, true).isEmpty());
		assertEquals(Collections.singletonMap("herb_catherby", EnumSet.noneOf(Task.class)), pending.release(12, false));
	}

	@Test
	public void eachChangeWaitsItsOwnTick()
	{
		PendingTasks pending = new PendingTasks();
		pending.add("herb_catherby", EnumSet.of(Task.HARVEST), 10);
		pending.add("flower_catherby", EnumSet.of(Task.HARVEST), 11);

		assertEquals(Collections.singleton("herb_catherby"), pending.release(11, false).keySet());
		assertEquals(Collections.singleton("flower_catherby"), pending.release(12, false).keySet());
	}

	@Test
	public void tasksSeenOnTheSameTickGoTogether()
	{
		PendingTasks pending = new PendingTasks();
		pending.add("herb_catherby", EnumSet.of(Task.HARVEST), 10);
		pending.add("herb_catherby", EnumSet.of(Task.COMPOST), 10);
		pending.add("flower_catherby", EnumSet.of(Task.PLANT), 10);

		Map<String, Set<Task>> released = pending.release(11, false);
		assertEquals(EnumSet.of(Task.HARVEST, Task.COMPOST), released.get("herb_catherby"));
		assertEquals(EnumSet.of(Task.PLANT), released.get("flower_catherby"));
	}
}
