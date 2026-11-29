package com.patchpilot.guide;

import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Getter;

final class Arrival
{
	static final int SETTLE_TICKS = 3;
	private static final int NOWHERE = -1;

	@Getter
	@AllArgsConstructor
	static final class Change
	{
		@Nullable
		private final String before;
		@Nullable
		private String after;
	}

	private final Map<String, Change> held = new LinkedHashMap<>();
	private int region = NOWHERE;
	private int arrivedTick;

	void at(int nowRegion, int tick)
	{
		if (nowRegion != region)
		{
			region = nowRegion;
			arrivedTick = tick;
		}
	}

	boolean holds(String patchKey, int tick)
	{
		return isSettling(tick) || held.containsKey(patchKey);
	}

	void add(String patchKey, @Nullable String before, @Nullable String after)
	{
		Change change = held.get(patchKey);
		if (change == null)
		{
			held.put(patchKey, new Change(before, after));
		}
		else
		{
			change.after = after;
		}
	}

	Map<String, Change> settled(int tick)
	{
		Map<String, Change> settled = new LinkedHashMap<>();
		if (!isSettling(tick))
		{
			settled.putAll(held);
			held.clear();
		}
		return settled;
	}

	void clear()
	{
		held.clear();
		region = NOWHERE;
	}

	private boolean isSettling(int tick)
	{
		return region == NOWHERE || tick - arrivedTick < SETTLE_TICKS;
	}
}
