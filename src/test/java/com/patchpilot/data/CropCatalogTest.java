package com.patchpilot.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;

public class CropCatalogTest
{
	@Test
	public void everyPatchTypeHasCrops()
	{
		for (PatchType type : PatchType.values())
		{
			assertFalse(type + " has no crops", CropCatalog.crops(type).isEmpty());
		}
	}

	@Test
	public void cropsAreLowestLevelFirstWithUniqueKeys()
	{
		for (PatchType type : PatchType.values())
		{
			List<Crop> crops = CropCatalog.crops(type);
			Set<String> keys = new HashSet<>();
			int previous = 0;
			for (Crop crop : crops)
			{
				assertEquals(type, crop.getPatchType());
				assertTrue("duplicate key " + crop.getKey(), keys.add(crop.getKey()));
				assertTrue(crop.getName() + " is out of level order", crop.getLevel() > previous);
				previous = crop.getLevel();
			}
		}
	}

	@Test
	public void herbsAndFlowersCantBeProtectedButTreesAndAllotmentsCan()
	{
		assertFalse(CropCatalog.protectable(PatchType.HERB));
		assertFalse(CropCatalog.protectable(PatchType.FLOWER));
		assertTrue(CropCatalog.protectable(PatchType.ALLOTMENT));
		for (PatchType type : PatchType.values())
		{
			for (Crop crop : CropCatalog.crops(type))
			{
				if (type == PatchType.HERB || type == PatchType.FLOWER)
				{
					assertNull(crop.getPayment());
				}
				else
				{
					assertNotNull(crop.getName() + " has no payment", crop.getPayment());
				}
			}
		}
	}

	@Test
	public void findsByKey()
	{
		assertEquals("Dwarf weed", CropCatalog.find(PatchType.HERB, "dwarf_weed").getName());
		assertEquals(25, CropCatalog.find(PatchType.TREE, "magic").getPayment().getQuantity());
		assertNull(CropCatalog.find(PatchType.TREE, "ranarr"));
		assertNull(CropCatalog.find(PatchType.TREE, null));
	}
}
