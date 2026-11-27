package com.patchpilot.ui;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class ReorderListTest
{
	private static final int[] FIVE_ROWS = {40, 40, 40, 40, 40};

	@Test
	public void takesTheNearestSlot()
	{
		assertEquals(0, ReorderList.nearestSlot(FIVE_ROWS, 4, 0));
		assertEquals(1, ReorderList.nearestSlot(FIVE_ROWS, 4, 44));
		assertEquals(3, ReorderList.nearestSlot(FIVE_ROWS, 4, 140));
	}

	@Test
	public void switchesSlotHalfwayBetweenThem()
	{
		assertEquals(0, ReorderList.nearestSlot(FIVE_ROWS, 4, 21));
		assertEquals(1, ReorderList.nearestSlot(FIVE_ROWS, 4, 23));
	}

	@Test
	public void staysWithinTheList()
	{
		assertEquals(0, ReorderList.nearestSlot(FIVE_ROWS, 4, -100));
		assertEquals("after the last of the five", 5, ReorderList.nearestSlot(FIVE_ROWS, 4, 1000));
		assertEquals("a list of one has only one slot", 0, ReorderList.nearestSlot(new int[0], 4, 50));
	}

	@Test
	public void allowsForRowsOfDifferentHeights()
	{
		int[] mixed = {60, 30};
		assertEquals(1, ReorderList.nearestSlot(mixed, 4, 70));
		assertEquals(2, ReorderList.nearestSlot(mixed, 4, 95));
	}
}
