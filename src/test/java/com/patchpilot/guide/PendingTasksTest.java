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
	public void heldForOneTick()
	{
		PendingTasks pending = new PendingTasks();
		pending.add("herb_catherby", EnumSet.of(Task.HARVEST), 10);

		assertTrue("not on the tick it's seen", pending.release(10).isEmpty());
		assertEquals(Collections.singletonMap("herb_catherby", EnumSet.of(Task.HARVEST)), pending.release(11));
		assertTrue("nothing left", pending.release(12).isEmpty());
	}

	@Test
	public void aChangeThatTicksNothingIsHeldToo()
	{
		PendingTasks pending = new PendingTasks();
		pending.add("herb_catherby", EnumSet.noneOf(Task.class), 10);

		assertTrue(pending.release(10).isEmpty());
		assertEquals(Collections.singletonMap("herb_catherby", EnumSet.noneOf(Task.class)), pending.release(11));
	}

	@Test
	public void eachChangeWaitsItsOwnTick()
	{
		PendingTasks pending = new PendingTasks();
		pending.add("herb_catherby", EnumSet.of(Task.HARVEST), 10);
		pending.add("flower_catherby", EnumSet.of(Task.HARVEST), 11);

		assertEquals(Collections.singleton("herb_catherby"), pending.release(11).keySet());
		assertEquals(Collections.singleton("flower_catherby"), pending.release(12).keySet());
	}

	@Test
	public void tasksSeenOnTheSameTickGoTogether()
	{
		PendingTasks pending = new PendingTasks();
		pending.add("herb_catherby", EnumSet.of(Task.HARVEST), 10);
		pending.add("herb_catherby", EnumSet.of(Task.COMPOST), 10);
		pending.add("flower_catherby", EnumSet.of(Task.PLANT), 10);

		Map<String, Set<Task>> released = pending.release(11);
		assertEquals(EnumSet.of(Task.HARVEST, Task.COMPOST), released.get("herb_catherby"));
		assertEquals(EnumSet.of(Task.PLANT), released.get("flower_catherby"));
	}
}
