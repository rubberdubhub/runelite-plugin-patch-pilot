package com.patchpilot.data;

import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import lombok.Value;
import net.runelite.api.coords.WorldPoint;

@Value
public class Teleport
{
	public enum Kind
	{
		TABLET,
		ITEM,
		WORN,
		SPELL,
		NONE
	}

	String key;
	String name;
	WorldPoint destination;
	Kind kind;
	List<Need> needs;
	@Nullable
	String wornSlot;

	@Value
	public static class Need
	{
		int itemId;
		String name;
		int quantity;
		Set<Integer> alsoCounts;
		Set<Integer> suppliedBy;
	}

	public String shortName()
	{
		int colon = name.indexOf(':');
		if (colon < 0)
		{
			return name;
		}
		String before = name.substring(0, colon);
		if (isFairyRing())
		{
			String after = name.substring(colon + 1).trim();
			int space = after.indexOf(' ');
			return before + " " + (space < 0 ? after : after.substring(0, space));
		}
		return before;
	}

	public boolean isFairyRing()
	{
		return name.startsWith("Fairy ring:");
	}

	public String spokenName()
	{
		int colon = name.indexOf(':');
		return colon < 0 ? name : name.substring(0, colon) + " to " + name.substring(colon + 1).trim();
	}

	public int pictureItemId()
	{
		if (needs.isEmpty())
		{
			return -1;
		}
		return kind == Kind.SPELL ? needs.get(needs.size() - 1).getItemId() : needs.get(0).getItemId();
	}

	@Override
	public String toString()
	{
		return name;
	}
}
