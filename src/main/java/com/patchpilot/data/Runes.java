package com.patchpilot.data;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.runelite.api.gameval.ItemID;

final class Runes
{
	private static final Map<Integer, Set<Integer>> ALSO_COUNTS = new HashMap<>();
	private static final Map<Integer, Set<Integer>> SUPPLIED_BY = new HashMap<>();

	static
	{
		rune(ItemID.AIRRUNE, ids(ItemID.MISTRUNE, ItemID.DUSTRUNE, ItemID.SMOKERUNE),
			ids(ItemID.STAFF_OF_AIR, ItemID.AIR_BATTLESTAFF, ItemID.MYSTIC_AIR_STAFF, ItemID.MIST_BATTLESTAFF,
				ItemID.DUST_BATTLESTAFF, ItemID.SMOKE_BATTLESTAFF, ItemID.MYSTIC_MIST_BATTLESTAFF,
				ItemID.MYSTIC_DUST_BATTLESTAFF, ItemID.MYSTIC_SMOKE_BATTLESTAFF, ItemID.SHADOWFLAME_QUADRANT));
		rune(ItemID.WATERRUNE, ids(ItemID.MISTRUNE, ItemID.MUDRUNE, ItemID.STEAMRUNE),
			ids(ItemID.STAFF_OF_WATER, ItemID.WATER_BATTLESTAFF, ItemID.MYSTIC_WATER_STAFF, ItemID.MIST_BATTLESTAFF,
				ItemID.MUD_BATTLESTAFF, ItemID.STEAM_BATTLESTAFF, ItemID.MYSTIC_MIST_BATTLESTAFF, ItemID.MYSTIC_MUD_STAFF,
				ItemID.MYSTIC_STEAM_BATTLESTAFF, ItemID.TWINFLAME_STAFF, ItemID.SHADOWFLAME_QUADRANT,
				ItemID.TOME_OF_WATER));
		rune(ItemID.EARTHRUNE, ids(ItemID.DUSTRUNE, ItemID.MUDRUNE, ItemID.LAVARUNE),
			ids(ItemID.STAFF_OF_EARTH, ItemID.EARTH_BATTLESTAFF, ItemID.MYSTIC_EARTH_STAFF, ItemID.DUST_BATTLESTAFF,
				ItemID.MUD_BATTLESTAFF, ItemID.LAVA_BATTLESTAFF, ItemID.MYSTIC_DUST_BATTLESTAFF, ItemID.MYSTIC_MUD_STAFF,
				ItemID.MYSTIC_LAVA_STAFF, ItemID.SHADOWFLAME_QUADRANT, ItemID.TOME_OF_EARTH));
		rune(ItemID.FIRERUNE, ids(ItemID.SMOKERUNE, ItemID.STEAMRUNE, ItemID.LAVARUNE),
			ids(ItemID.STAFF_OF_FIRE, ItemID.FIRE_BATTLESTAFF, ItemID.MYSTIC_FIRE_STAFF, ItemID.SMOKE_BATTLESTAFF,
				ItemID.STEAM_BATTLESTAFF, ItemID.LAVA_BATTLESTAFF, ItemID.MYSTIC_SMOKE_BATTLESTAFF,
				ItemID.MYSTIC_STEAM_BATTLESTAFF, ItemID.MYSTIC_LAVA_STAFF, ItemID.TWINFLAME_STAFF,
				ItemID.SHADOWFLAME_QUADRANT, ItemID.TOME_OF_FIRE));
		rune(ItemID.NATURERUNE, ids(), ids(ItemID.NATURE_STAFF_CHARGED));
		rune(ItemID.SOULRUNE, ids(ItemID.AETHERRUNE), ids());
		rune(ItemID.COSMICRUNE, ids(ItemID.AETHERRUNE), ids());
	}

	private Runes()
	{
	}

	static Set<Integer> alsoCounts(int rune)
	{
		return ALSO_COUNTS.getOrDefault(rune, Collections.emptySet());
	}

	static Set<Integer> suppliedBy(int rune)
	{
		return SUPPLIED_BY.getOrDefault(rune, Collections.emptySet());
	}

	private static void rune(int rune, Set<Integer> alsoCounts, Set<Integer> suppliedBy)
	{
		ALSO_COUNTS.put(rune, alsoCounts);
		SUPPLIED_BY.put(rune, suppliedBy);
	}

	private static Set<Integer> ids(int... ids)
	{
		Set<Integer> set = new HashSet<>();
		for (int id : ids)
		{
			set.add(id);
		}
		return Collections.unmodifiableSet(set);
	}
}
