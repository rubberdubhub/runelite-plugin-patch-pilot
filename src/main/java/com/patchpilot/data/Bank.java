package com.patchpilot.data;

import javax.annotation.Nullable;
import lombok.Value;
import net.runelite.api.coords.WorldPoint;

@Value
public class Bank
{
	String key;
	String name;
	WorldPoint location;
	@Nullable
	String quest;

	public String getLabel()
	{
		int side = name.indexOf(" (");
		return side < 0 ? name + " bank" : name.substring(0, side) + " bank" + name.substring(side);
	}

	@Override
	public String toString()
	{
		return name;
	}
}
