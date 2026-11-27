package com.patchpilot.guide;

import com.patchpilot.plan.Task;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

final class PendingTasks
{
	static final int MIN_TICKS = 1;
	static final int MAX_TICKS = 5;

	private static final class Change
	{
		private final Set<Task> tasks = EnumSet.noneOf(Task.class);
		private int tick;
	}

	private final Map<String, Change> held = new LinkedHashMap<>();

	void add(String patchKey, Set<Task> tasks, int tick)
	{
		Change change = held.computeIfAbsent(patchKey, k -> new Change());
		change.tasks.addAll(tasks);
		change.tick = tick;
	}

	Map<String, Set<Task>> release(int tick, boolean animating)
	{
		Map<String, Set<Task>> released = new LinkedHashMap<>();
		Iterator<Map.Entry<String, Change>> changes = held.entrySet().iterator();
		while (changes.hasNext())
		{
			Map.Entry<String, Change> change = changes.next();
			int waited = tick - change.getValue().tick;
			if (waited >= MIN_TICKS && (!animating || waited >= MAX_TICKS))
			{
				released.put(change.getKey(), change.getValue().tasks);
				changes.remove();
			}
		}
		return released;
	}

	void clear()
	{
		held.clear();
	}
}
