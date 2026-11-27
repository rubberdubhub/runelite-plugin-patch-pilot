package com.patchpilot.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

public class PatchCatalogTest
{
	@Test
	public void hasEveryPatchOfEachType()
	{
		assertEquals(10, PatchCatalog.ofType(PatchType.HERB).size());
		assertEquals(17, PatchCatalog.ofType(PatchType.ALLOTMENT).size());
		assertEquals(9, PatchCatalog.ofType(PatchType.FLOWER).size());
		assertEquals(7, PatchCatalog.ofType(PatchType.TREE).size());
		assertEquals(7, PatchCatalog.ofType(PatchType.FRUIT_TREE).size());
		assertEquals(5, PatchCatalog.ofType(PatchType.HARDWOOD_TREE).size());
		assertEquals(3, PatchCatalog.ofType(PatchType.CALQUAT).size());
		assertEquals(1, PatchCatalog.ofType(PatchType.CELASTRUS).size());
		assertEquals(1, PatchCatalog.ofType(PatchType.REDWOOD).size());
		assertEquals(60, PatchCatalog.all().size());
	}

	@Test
	public void keysAreUniqueAndStable()
	{
		Set<String> keys = new HashSet<>();
		for (PatchLocation patch : PatchCatalog.all())
		{
			assertTrue("duplicate key " + patch.getKey(), keys.add(patch.getKey()));
		}
		assertEquals("fruit_tree_catherby", PatchCatalog.find("fruit_tree_catherby").getKey());
		assertEquals("hardwood_tree_anglers_retreat",
			PatchCatalog.key(PatchType.HARDWOOD_TREE, "Anglers' Retreat"));
		assertEquals("Ardougne (north)", PatchCatalog.find("allotment_ardougne_north").getName());
		assertEquals("Falador (north-west)", PatchCatalog.find("allotment_falador_north_west").getName());
		assertNull(PatchCatalog.find("herb_nowhere"));
		assertNull(PatchCatalog.find(null));
	}

	@Test
	public void everyPatchIsOnTheSurfaceWithASensiblePosition()
	{
		for (PatchLocation patch : PatchCatalog.all())
		{
			String where = patch.getLabel();
			assertEquals(where, 0, patch.getLocation().getPlane());
			int x = patch.getLocation().getX();
			int y = patch.getLocation().getY();
			boolean prifddinas = patch.getName().startsWith("Prifddinas");
			assertTrue(where, x > 1000 && x < 4000);
			assertTrue(where, prifddinas ? y > 5900 && y < 6200 : y > 2200 && y < 4000);
			assertNotEquals(where + " has no varbit", 0, patch.getVarbit());
		}
	}

	@Test
	public void onlyHerbsFlowersAndHarmonysAllotmentHaveNoGardener()
	{
		for (PatchLocation patch : PatchCatalog.all())
		{
			boolean none = patch.getType() == PatchType.HERB || patch.getType() == PatchType.FLOWER
				|| patch.getKey().equals("allotment_harmony_island");
			assertEquals(patch.getLabel(), none, patch.getGardenerNpcId() == -1);
		}
	}

	@Test
	public void labelsReadNaturally()
	{
		assertEquals("Catherby fruit tree", PatchCatalog.find("fruit_tree_catherby").getLabel());
		assertEquals("Fossil Island hardwood tree (west)",
			PatchCatalog.find("hardwood_tree_fossil_island_west").getLabel());
		assertEquals("Falador allotment (north-west)", PatchCatalog.find("allotment_falador_north_west").getLabel());
		assertEquals("Kastori flower", PatchCatalog.find("flower_kastori").getLabel());
	}
}
