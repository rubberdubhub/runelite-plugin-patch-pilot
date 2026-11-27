package com.patchpilot.guide;

import com.patchpilot.plan.Task;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

final class PendingTasks
{
	static final int MAX_WAIT_TICKS = 5;

	private final Map<String, Set<Task>> held = new LinkedHashMap<>();
	private int waited;

	void add(String patchKey, Set<Task> tasks)
	{
		held.computeIfAbsent(patchKey, k -> EnumSet.noneOf(Task.class)).addAll(tasks);
	}

	Map<String, Set<Task>> releaseIfStill(boolean animating)
	{
		return held.isEmpty() || animating ? Collections.emptyMap() : drain();
	}

	Map<String, Set<Task>> tick(boolean animating)
	{
		if (held.isEmpty())
		{
			return Collections.emptyMap();
		}
		waited++;
		return animating && waited < MAX_WAIT_TICKS ? Collections.emptyMap() : drain();
	}

	void clear()
	{
		held.clear();
		waited = 0;
	}

	private Map<String, Set<Task>> drain()
	{
		Map<String, Set<Task>> released = new LinkedHashMap<>(held);
		clear();
		return released;
	}
}
