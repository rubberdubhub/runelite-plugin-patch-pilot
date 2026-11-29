package com.patchpilot.status;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import com.patchpilot.data.Crop;
import com.patchpilot.data.CropCatalog;
import com.patchpilot.data.PatchCatalog;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.data.PatchType;
import com.patchpilot.setup.CropSetup;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;

public class GrowthTest
{
	private static final long TICK = 1_200_000L;

	private final Map<String, String> states = new HashMap<>();
	private Integer offset;
	private Integer precision;
	private final CropSetup crops = new CropSetup();
	private final Growth.Saved saved = new Growth.Saved()
	{
		@Override
		public String patchState(String key)
		{
			return states.get(key);
		}

		@Override
		public Integer tickOffsetMinutes()
		{
			return offset;
		}

		@Override
		public Integer tickOffsetPrecisionMinutes()
		{
			return precision;
		}
	};

	@Test
	public void readsTheValuesRuneLiteDoes()
	{
		assertEquals(new PatchReading(Plant.RANARR, CropState.GROWING, 3), GrowthTable.read(PatchType.HERB, 35));
		assertEquals(new PatchReading(Plant.RANARR, CropState.HARVESTABLE, 2), GrowthTable.read(PatchType.HERB, 36));
		assertEquals(new PatchReading(Plant.WEEDS, CropState.GROWING, 0), GrowthTable.read(PatchType.HERB, 3));
		assertEquals(Plant.MAGIC, GrowthTable.read(PatchType.TREE, 60).getPlant());
		assertEquals("fully grown, waiting for its health check", 12, GrowthTable.read(PatchType.TREE, 60).getStage());
		assertNull("the redwood patch doesn't use it", GrowthTable.read(PatchType.REDWOOD, 39));
	}

	@Test
	public void everyCropCanBeRecognised()
	{
		for (PatchType type : PatchType.values())
		{
			for (Crop crop : CropCatalog.crops(type))
			{
				Plant found = null;
				for (Plant plant : Plant.values())
				{
					if (crop.getKey().equals(plant.getCropKey()))
					{
						found = plant;
					}
				}
				assertNotNull(crop.getName() + " has no plant", found);
			}
		}
	}

	@Test
	public void usesTimeTrackingsKeyForEachPatch()
	{
		PatchLocation catherby = PatchCatalog.find("herb_catherby");
		assertEquals("11062.4774", Growth.key(catherby));
	}

	@Test
	public void aGrowingHerbIsReadyWhenItsLastTickComes()
	{
		PatchLocation patch = PatchCatalog.find("herb_catherby");
		states.put(Growth.key(patch), "32:" + (TICK + 300));

		PatchStatus growing = Growth.status(patch, saved, TICK + 600);
		assertEquals(PatchStatus.Kind.GROWING, growing.getKind());
		assertEquals(Plant.RANARR, growing.getPlant());
		assertEquals(TICK + 4 * 1200, growing.getReadyAt());
		assertEquals("1h 10m", growing.describe(PatchType.HERB, new CropSetup(), TICK + 600));

		assertEquals(PatchStatus.Kind.READY, Growth.status(patch, saved, TICK + 4 * 1200).getKind());
	}

	@Test
	public void somethingGrownSinceItWasSeenIsReadAsItIsNow()
	{
		PatchLocation tree = PatchCatalog.find("tree_gnome_stronghold");
		states.put(Growth.key(tree), "44:" + TICK);
		PatchStatus yew = Growth.status(tree, saved, TICK + 7 * 24 * 3600);
		assertEquals(PatchStatus.Kind.READY, yew.getKind());
		assertEquals(new PatchReading(Plant.YEW, CropState.GROWING, Plant.YEW.getStages() - 1), yew.getReading());

		PatchLocation herb = PatchCatalog.find("herb_catherby");
		states.put(Growth.key(herb), "32:" + TICK);
		assertEquals("herbs are ready to pick", CropState.HARVESTABLE,
			Growth.status(herb, saved, TICK + 24 * 3600).getReading().getState());
	}

	@Test
	public void anAllotmentGrownSinceItWasSeenIsReadyToHarvest()
	{
		PatchLocation allotment = PatchCatalog.find("allotment_catherby_north");
		assertEquals("11062.4771", Growth.key(allotment));
		states.put(Growth.key(allotment), "6:" + TICK);
		PatchStatus potatoes = Growth.status(allotment, saved, TICK + 24 * 3600);
		assertEquals(PatchStatus.Kind.READY, potatoes.getKind());
		assertEquals(new PatchReading(Plant.POTATO, CropState.HARVESTABLE, 2), potatoes.getReading());
	}

	@Test
	public void aKnownTickOffsetShiftsTheTicks()
	{
		PatchLocation patch = PatchCatalog.find("herb_catherby");
		states.put(Growth.key(patch), "32:" + (TICK + 300));
		offset = 3;
		precision = 20;

		assertEquals(TICK + 4 * 1200 - 180, Growth.status(patch, saved, TICK).getReadyAt());

		precision = 5;
		assertEquals("not trusted yet", TICK + 4 * 1200, Growth.status(patch, saved, TICK).getReadyAt());
	}

	@Test
	public void aGrownTreeSaysWhetherToCheckHarvestOrRemoveIt()
	{
		PatchLocation palm = PatchCatalog.find("fruit_tree_catherby");
		assertEquals("Ready", described(palm, 226));
		assertEquals("Harvest", described(palm, 212));
		assertEquals("one coconut left", "Harvest", described(palm, 207));
		assertEquals("Remove", described(palm, 206));
		assertEquals("chopped to a stump", "Remove", described(palm, 225));

		PatchLocation calquat = PatchCatalog.find("calquat_kastori");
		assertEquals("Ready", described(calquat, 34));
		assertEquals("Harvest", described(calquat, 18));
		assertEquals("Remove", described(calquat, 12));

		PatchLocation yew = PatchCatalog.find("tree_varrock");
		assertEquals("Ready", described(yew, 45));
		assertEquals("no fruit on a yew", "Remove", described(yew, 46));

		PatchLocation celastrus = PatchCatalog.find("celastrus_farming_guild");
		assertEquals("Ready", described(celastrus, 13));
		assertEquals("all its bark", "Harvest", described(celastrus, 14));
		assertEquals("Harvest", described(celastrus, 16));
		assertEquals("Remove", described(celastrus, 17));
		assertEquals("Remove", described(celastrus, 28));

		assertEquals("only trees", "Ready", described(PatchCatalog.find("herb_catherby"), 36));
	}

	@Test
	public void aTreeThatIsntHarvestedGoesFromItsCheckToBeingRemoved()
	{
		crops.choice(PatchType.FRUIT_TREE).setHarvest(false);
		crops.choice(PatchType.CELASTRUS).setHarvest(false);
		crops.choice(PatchType.CALQUAT).setHarvest(false);

		assertEquals("Ready", described(PatchCatalog.find("fruit_tree_catherby"), 226));
		assertEquals("Remove", described(PatchCatalog.find("fruit_tree_catherby"), 212));
		assertEquals("Remove", described(PatchCatalog.find("celastrus_farming_guild"), 14));
		assertEquals("a calquat's always harvested", "Harvest", described(PatchCatalog.find("calquat_kastori"), 18));
	}

	private String described(PatchLocation patch, int value)
	{
		states.put(Growth.key(patch), value + ":" + TICK);
		return Growth.status(patch, saved, TICK).describe(patch.getType(), crops, TICK);
	}

	@Test
	public void weedsDiseaseAndDeathAreReported()
	{
		PatchLocation patch = PatchCatalog.find("herb_catherby");
		states.put(Growth.key(patch), "0:" + TICK);
		assertEquals(PatchStatus.Kind.EMPTY, Growth.status(patch, saved, TICK).getKind());
		states.put(Growth.key(patch), "141:" + TICK);
		PatchStatus diseased = Growth.status(patch, saved, TICK);
		assertEquals(PatchStatus.Kind.DISEASED, diseased.getKind());
		assertEquals(Plant.RANARR, diseased.getPlant());
		states.put(Growth.key(patch), "170:" + TICK);
		assertEquals(PatchStatus.Kind.DEAD, Growth.status(patch, saved, TICK).getKind());
	}

	@Test
	public void unseenOrUnreadablePatchesAreUnknown()
	{
		PatchLocation patch = PatchCatalog.find("herb_catherby");
		assertEquals(PatchStatus.Kind.UNKNOWN, Growth.status(patch, saved, TICK).getKind());
		states.put(Growth.key(patch), "rubbish");
		assertEquals(PatchStatus.Kind.UNKNOWN, Growth.status(patch, saved, TICK).getKind());
		states.put(Growth.key(patch), "32:0");
		assertEquals(PatchStatus.Kind.UNKNOWN, Growth.status(patch, saved, TICK).getKind());
	}

	@Test
	public void timeLeftIsShortAndNeverZero()
	{
		assertEquals("1m", PatchStatus.timeLeft(5));
		assertEquals("20m", PatchStatus.timeLeft(20 * 60));
		assertEquals("1h 0m", PatchStatus.timeLeft(3600));
		assertEquals("2d 4h", PatchStatus.timeLeft((2 * 24 + 4) * 3600 + 120));
	}
}
