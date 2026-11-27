package com.patchpilot.data;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class VersionsTest
{
	@Test
	public void aHigherDiaryTierIsBetter()
	{
		assertTrue(Versions.better(ItemID.ARDY_CAPE_ELITE, ItemID.ARDY_CAPE_MEDIUM, 1));
		assertTrue(Versions.better(ItemID.SKILLCAPE_MAX_ARDY, ItemID.ARDY_CAPE_HARD, 1));
		assertFalse(Versions.better(ItemID.ZEAH_BLESSING_HARD, ItemID.ZEAH_BLESSING_ELITE, 1));
	}

	@Test
	public void unlimitedChargesAreBest()
	{
		assertTrue(Versions.better(ItemID.AMULET_OF_GLORY_INF, ItemID.AMULET_OF_GLORY_1, 1));
		assertTrue(Versions.better(ItemID.SLAYER_RING_ETERNAL, ItemID.SLAYER_RING_8, 1));
		assertFalse(Versions.better(ItemID.AMULET_OF_GLORY_6, ItemID.AMULET_OF_GLORY_INF, 1));
	}

	@Test
	public void theFewestChargesThatLastTheLeg()
	{
		assertTrue(Versions.better(ItemID.JEWL_NECKLACE_OF_SKILLS_1, ItemID.JEWL_NECKLACE_OF_SKILLS_4, 1));
		assertTrue(Versions.better(ItemID.JEWL_NECKLACE_OF_SKILLS_2, ItemID.JEWL_NECKLACE_OF_SKILLS_4, 2));
		assertTrue(Versions.better(ItemID.JEWL_NECKLACE_OF_SKILLS_4, ItemID.JEWL_NECKLACE_OF_SKILLS_1, 2));
		assertTrue(Versions.better(ItemID.RING_OF_DUELING_3, ItemID.RING_OF_DUELING_8, 3));
	}

	@Test
	public void theMostChargesWhenNoneLastTheLeg()
	{
		assertTrue(Versions.better(ItemID.NECKLACE_OF_MINIGAMES_3, ItemID.NECKLACE_OF_MINIGAMES_2, 5));
		assertFalse(Versions.better(ItemID.NECKLACE_OF_MINIGAMES_2, ItemID.NECKLACE_OF_MINIGAMES_3, 5));
	}

	@Test
	public void otherItemsAreNoBetter()
	{
		assertFalse(Versions.better(ItemID.SKILLCAPE_FARMING_TRIMMED, ItemID.SKILLCAPE_FARMING, 1));
		assertFalse(Versions.better(ItemID.MISTRUNE, ItemID.AIRRUNE, 1));
		assertFalse(Versions.better(ItemID.AMULET_OF_GLORY_4, ItemID.TRAIL_AMULET_OF_GLORY_4, 1));
	}
}
