package com.patchpilot.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class AxeTest
{
	@Test
	public void aFellingAxeBeforeThePlainOneOfItsTier()
	{
		assertEquals(ItemID.DRAGON_AXE_2H, best(99, ItemID.DRAGON_AXE, ItemID.DRAGON_AXE_2H, ItemID.RUNE_AXE_2H));
		assertEquals(ItemID.RUNE_AXE_2H, best(99, ItemID.RUNE_AXE, ItemID.RUNE_AXE_2H, ItemID.ADAMANT_AXE_2H));
	}

	@Test
	public void aHigherTierBeforeAFellingAxe()
	{
		assertEquals(ItemID.CRYSTAL_AXE, best(99, ItemID.CRYSTAL_AXE, ItemID.DRAGON_AXE_2H));
		assertEquals(ItemID.INFERNAL_AXE_EMPTY, best(99, ItemID.INFERNAL_AXE_EMPTY, ItemID.RUNE_AXE_2H));
	}

	@Test
	public void anInactiveCrystalAxeWorksAsADragonAxe()
	{
		assertEquals(ItemID.DRAGON_AXE_2H, best(99, ItemID.CRYSTAL_AXE_INACTIVE, ItemID.DRAGON_AXE_2H));
		assertEquals(ItemID.CRYSTAL_AXE_INACTIVE, best(99, ItemID.CRYSTAL_AXE_INACTIVE, ItemID.RUNE_AXE));
	}

	@Test
	public void onlyAxesTheLevelCanUse()
	{
		assertEquals(ItemID.DRAGON_AXE, best(70, ItemID.CRYSTAL_AXE, ItemID.DRAGON_AXE));
		assertEquals(ItemID.BLACK_AXE, best(20, ItemID.MITHRIL_AXE, ItemID.BLACK_AXE, ItemID.STEEL_AXE));
		assertEquals(-1, best(40, ItemID.RUNE_AXE));
	}

	@Test
	public void theToolCountsEveryAxe()
	{
		Set<Integer> axe = new HashSet<>(Tool.AXE.getAlternatives());
		axe.add(Tool.AXE.getItemId());
		assertEquals(Axe.values().length, axe.size());
		for (Axe each : Axe.values())
		{
			assertTrue(each.name(), axe.contains(each.getItemId()));
		}
	}

	private static int best(int woodcutting, Integer... bank)
	{
		Set<Integer> held = new HashSet<>(Arrays.asList(bank));
		return Axe.best(held::contains, woodcutting);
	}
}
