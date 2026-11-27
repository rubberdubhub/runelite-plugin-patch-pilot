package com.patchpilot.data;

import java.util.HashMap;
import java.util.Map;
import net.runelite.api.gameval.ItemID;

public final class Versions
{
	private static final int UNLIMITED = Integer.MAX_VALUE;
	private static final Map<Integer, Integer> TIERS = new HashMap<>();
	private static final Map<Integer, Integer> CHARGES = new HashMap<>();

	static
	{
		tiers(ItemID.ARDY_CAPE_ELITE, ItemID.SKILLCAPE_MAX_ARDY, ItemID.ARDY_CAPE_HARD, ItemID.ARDY_CAPE_MEDIUM,
			ItemID.ARDY_CAPE_EASY);
		tiers(ItemID.MORYTANIA_LEGS_ELITE, ItemID.MORYTANIA_LEGS_HARD, ItemID.MORYTANIA_LEGS_MEDIUM,
			ItemID.MORYTANIA_LEGS_EASY);
		tiers(ItemID.LUMBRIDGE_RING_ELITE, ItemID.LUMBRIDGE_RING_HARD, ItemID.LUMBRIDGE_RING_MEDIUM,
			ItemID.LUMBRIDGE_RING_EASY);
		tiers(ItemID.DESERT_AMULET_ELITE, ItemID.DESERT_AMULET_HARD, ItemID.DESERT_AMULET_MEDIUM,
			ItemID.DESERT_AMULET_EASY);
		tiers(ItemID.ZEAH_BLESSING_ELITE, ItemID.ZEAH_BLESSING_HARD, ItemID.ZEAH_BLESSING_MEDIUM,
			ItemID.ZEAH_BLESSING_EASY);

		charged(ItemID.AMULET_OF_GLORY_1, ItemID.AMULET_OF_GLORY_2, ItemID.AMULET_OF_GLORY_3, ItemID.AMULET_OF_GLORY_4,
			ItemID.AMULET_OF_GLORY_5, ItemID.AMULET_OF_GLORY_6);
		charged(ItemID.TRAIL_AMULET_OF_GLORY_1, ItemID.TRAIL_AMULET_OF_GLORY_2, ItemID.TRAIL_AMULET_OF_GLORY_3,
			ItemID.TRAIL_AMULET_OF_GLORY_4, ItemID.TRAIL_AMULET_OF_GLORY_5, ItemID.TRAIL_AMULET_OF_GLORY_6);
		CHARGES.put(ItemID.AMULET_OF_GLORY_INF, UNLIMITED);
		charged(ItemID.RING_OF_DUELING_1, ItemID.RING_OF_DUELING_2, ItemID.RING_OF_DUELING_3, ItemID.RING_OF_DUELING_4,
			ItemID.RING_OF_DUELING_5, ItemID.RING_OF_DUELING_6, ItemID.RING_OF_DUELING_7, ItemID.RING_OF_DUELING_8);
		charged(ItemID.NECKLACE_OF_MINIGAMES_1, ItemID.NECKLACE_OF_MINIGAMES_2, ItemID.NECKLACE_OF_MINIGAMES_3,
			ItemID.NECKLACE_OF_MINIGAMES_4, ItemID.NECKLACE_OF_MINIGAMES_5, ItemID.NECKLACE_OF_MINIGAMES_6,
			ItemID.NECKLACE_OF_MINIGAMES_7, ItemID.NECKLACE_OF_MINIGAMES_8);
		charged(ItemID.JEWL_NECKLACE_OF_SKILLS_1, ItemID.JEWL_NECKLACE_OF_SKILLS_2, ItemID.JEWL_NECKLACE_OF_SKILLS_3,
			ItemID.JEWL_NECKLACE_OF_SKILLS_4, ItemID.JEWL_NECKLACE_OF_SKILLS_5, ItemID.JEWL_NECKLACE_OF_SKILLS_6);
		charged(ItemID.JEWL_BRACELET_OF_COMBAT_1, ItemID.JEWL_BRACELET_OF_COMBAT_2, ItemID.JEWL_BRACELET_OF_COMBAT_3,
			ItemID.JEWL_BRACELET_OF_COMBAT_4, ItemID.JEWL_BRACELET_OF_COMBAT_5, ItemID.JEWL_BRACELET_OF_COMBAT_6);
		charged(ItemID.BURNING_AMULET_1, ItemID.BURNING_AMULET_2, ItemID.BURNING_AMULET_3, ItemID.BURNING_AMULET_4,
			ItemID.BURNING_AMULET_5);
		charged(ItemID.NECKLACE_OF_PASSAGE_1, ItemID.NECKLACE_OF_PASSAGE_2, ItemID.NECKLACE_OF_PASSAGE_3,
			ItemID.NECKLACE_OF_PASSAGE_4, ItemID.NECKLACE_OF_PASSAGE_5);
		charged(ItemID.NECKLACE_OF_DIGSITE_1, ItemID.NECKLACE_OF_DIGSITE_2, ItemID.NECKLACE_OF_DIGSITE_3,
			ItemID.NECKLACE_OF_DIGSITE_4, ItemID.NECKLACE_OF_DIGSITE_5);
		charged(ItemID.RING_OF_RETURNING_1, ItemID.RING_OF_RETURNING_2, ItemID.RING_OF_RETURNING_3,
			ItemID.RING_OF_RETURNING_4, ItemID.RING_OF_RETURNING_5);
		charged(ItemID.RING_OF_WEALTH_1, ItemID.RING_OF_WEALTH_2, ItemID.RING_OF_WEALTH_3, ItemID.RING_OF_WEALTH_4,
			ItemID.RING_OF_WEALTH_5);
		charged(ItemID.RING_OF_WEALTH_I1, ItemID.RING_OF_WEALTH_I2, ItemID.RING_OF_WEALTH_I3, ItemID.RING_OF_WEALTH_I4,
			ItemID.RING_OF_WEALTH_I5);
		charged(ItemID.SLAYER_RING_1, ItemID.SLAYER_RING_2, ItemID.SLAYER_RING_3, ItemID.SLAYER_RING_4,
			ItemID.SLAYER_RING_5, ItemID.SLAYER_RING_6, ItemID.SLAYER_RING_7, ItemID.SLAYER_RING_8);
		CHARGES.put(ItemID.SLAYER_RING_ETERNAL, UNLIMITED);
		charged(ItemID.MOURNING_TELEPORT_CRYSTAL_1, ItemID.MOURNING_TELEPORT_CRYSTAL_2,
			ItemID.MOURNING_TELEPORT_CRYSTAL_3, ItemID.MOURNING_TELEPORT_CRYSTAL_4, ItemID.MOURNING_TELEPORT_CRYSTAL_5);
		charged(ItemID.MAGIC_STRUNG_LYRE, ItemID.MAGIC_STRUNG_LYRE_2, ItemID.MAGIC_STRUNG_LYRE_3,
			ItemID.MAGIC_STRUNG_LYRE_4, ItemID.MAGIC_STRUNG_LYRE_5);
	}

	private Versions()
	{
	}

	public static boolean better(int itemId, int than, int uses)
	{
		Integer tier = TIERS.get(itemId);
		Integer otherTier = TIERS.get(than);
		if (tier != null && otherTier != null)
		{
			return tier < otherTier;
		}
		Integer charges = CHARGES.get(itemId);
		Integer otherCharges = CHARGES.get(than);
		if (charges == null || otherCharges == null)
		{
			return false;
		}
		return moreUseful(charges, otherCharges, uses);
	}

	private static boolean moreUseful(int charges, int than, int uses)
	{
		if (charges == UNLIMITED || than == UNLIMITED)
		{
			return charges == UNLIMITED && than != UNLIMITED;
		}
		boolean enough = charges >= uses;
		if (enough != than >= uses)
		{
			return enough;
		}
		return enough ? charges < than : charges > than;
	}

	private static void tiers(int... bestFirst)
	{
		for (int i = 0; i < bestFirst.length; i++)
		{
			TIERS.put(bestFirst[i], i);
		}
	}

	private static void charged(int... byCharges)
	{
		for (int i = 0; i < byCharges.length; i++)
		{
			CHARGES.put(byCharges[i], i + 1);
		}
	}
}
