package com.patchpilot.setup;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import com.google.gson.Gson;
import com.patchpilot.data.Compost;
import com.patchpilot.data.Gear;
import com.patchpilot.data.PatchType;
import com.patchpilot.data.Tool;
import java.util.Arrays;
import java.util.HashSet;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class CropSetupTest
{
	private final Gson gson = new Gson();

	@Test
	public void protectsOnlyWhenACropWithAPaymentIsChosen()
	{
		CropSetup setup = new CropSetup();
		assertFalse("no crop chosen yet", setup.protects(PatchType.TREE));

		setup.choice(PatchType.TREE).setCrop("magic");
		assertTrue(setup.protects(PatchType.TREE));

		setup.choice(PatchType.TREE).setProtect(false);
		assertFalse(setup.protects(PatchType.TREE));

		setup.choice(PatchType.HERB).setCrop("ranarr");
		assertFalse("herbs can't be protected", setup.protects(PatchType.HERB));
	}

	@Test
	public void harvestFollowsThePatchTypesRule()
	{
		CropSetup setup = new CropSetup();
		assertTrue(setup.harvests(PatchType.HERB));
		assertTrue(setup.harvests(PatchType.CALQUAT));
		assertFalse(setup.harvests(PatchType.TREE));
		assertTrue("optional, on by default", setup.harvests(PatchType.FRUIT_TREE));

		setup.choice(PatchType.FRUIT_TREE).setHarvest(false);
		assertFalse(setup.harvests(PatchType.FRUIT_TREE));
		setup.choice(PatchType.CALQUAT).setHarvest(false);
		assertTrue("calquat fruit is always picked", setup.harvests(PatchType.CALQUAT));
	}

	@Test
	public void survivesASaveAndLoad()
	{
		CropSetup setup = new CropSetup();
		setup.choice(PatchType.HERB).setCrop("snapdragon");
		setup.choice(PatchType.FRUIT_TREE).setCrop("dragonfruit");
		setup.choice(PatchType.FRUIT_TREE).setProtect(false);

		CropSetup loaded = gson.fromJson(gson.toJson(setup), CropSetup.class);
		assertEquals("Snapdragon", loaded.crop(PatchType.HERB).getName());
		assertEquals("Dragonfruit", loaded.crop(PatchType.FRUIT_TREE).getName());
		assertFalse(loaded.protects(PatchType.FRUIT_TREE));
	}

	@Test
	public void oldOrOddSavesStillLoad()
	{
		CropSetup partial = gson.fromJson("{\"choices\":{\"TREE\":{\"crop\":\"yew\"}}}", CropSetup.class);
		assertTrue(partial.protects(PatchType.TREE));

		CropSetup unknown = gson.fromJson(
			"{\"choices\":{\"TREE\":{\"crop\":\"elder\"},\"GONE\":{\"crop\":\"x\"}}}", CropSetup.class);
		assertNull(unknown.crop(PatchType.TREE));

		CropSetup empty = gson.fromJson("{}", CropSetup.class);
		assertNull(empty.crop(PatchType.HERB));

		CropSetup bark = gson.fromJson(
			"{\"choices\":{\"CELASTRUS\":{\"crop\":\"celastrus\",\"protect\":true,\"harvest\":true}}}", CropSetup.class);
		assertTrue("saved before the compost choice, so it composts as it did", bark.composts(PatchType.CELASTRUS));
		assertTrue("saved before the cloak choice, so it's paired", bark.pairsCloakWithStaff());
	}

	@Test
	public void theCloakPairingIsSaved()
	{
		CropSetup fresh = new CropSetup();
		assertTrue(fresh.pairsCloakWithStaff());
		fresh.setCloakWithStaff(false);
		assertFalse(gson.fromJson(gson.toJson(fresh), CropSetup.class).pairsCloakWithStaff());
	}

	@Test
	public void compostHasADefaultAndIsSaved()
	{
		CropSetup fresh = new CropSetup();
		assertEquals(Compost.ULTRACOMPOST, fresh.compost());
		fresh.setCompost(Compost.BOTTOMLESS);
		CropSetup loaded = gson.fromJson(gson.toJson(fresh), CropSetup.class);
		assertEquals(Compost.BOTTOMLESS, loaded.compost());

		CropSetup old = gson.fromJson("{\"choices\":{}}", CropSetup.class);
		assertEquals(Compost.ULTRACOMPOST, old.compost());
		CropSetup odd = gson.fromJson("{\"compost\":\"MAGIC_DUST\",\"toolsLeftBehind\":[\"RAKE\"],"
			+ "\"gear\":[\"GRACEFUL\"]}", CropSetup.class);
		assertEquals(Compost.ULTRACOMPOST, odd.compost());
	}

	@Test
	public void toolsAndGearFollowWhatsOwned()
	{
		CropSetup setup = new CropSetup();
		assertTrue("every tool is taken where it's needed", setup.brings(Tool.SPADE));
		assertFalse("no rune pouch till one's seen", setup.brings(Tool.RUNE_POUCH));
		assertFalse(setup.uses(Gear.GRACEFUL));

		PlayerFacts facts = new PlayerFacts();
		facts.setOwned(new HashSet<>(Arrays.asList(ItemID.BH_RUNE_POUCH, ItemID.GRACEFUL_BOOTS)));
		setup.setFacts(facts);
		assertTrue(setup.brings(Tool.RUNE_POUCH));
		assertTrue("one piece is enough", setup.uses(Gear.GRACEFUL));
		assertFalse(setup.uses(Gear.FARMERS_OUTFIT));
		assertTrue("the facts aren't saved with the setup", gson.toJson(setup).indexOf("owned") < 0);
	}

	@Test
	public void compostGoesOnHerbsHarvestedCelastrusAndUnprotectedTrees()
	{
		CropSetup setup = new CropSetup();
		setup.choice(PatchType.TREE).setCrop("magic");
		setup.choice(PatchType.CELASTRUS).setCrop("celastrus");
		assertTrue("herbs can't be protected", setup.composts(PatchType.HERB));
		assertFalse("the gardener protects it", setup.composts(PatchType.TREE));
		assertTrue("protected, but compost means more bark", setup.composts(PatchType.CELASTRUS));
		setup.choice(PatchType.CELASTRUS).setCompost(false);
		assertFalse("protected, and the extra bark not wanted", setup.composts(PatchType.CELASTRUS));
		setup.choice(PatchType.CELASTRUS).setProtect(false);
		assertTrue("unprotected, so compost guards it", setup.composts(PatchType.CELASTRUS));
		assertFalse(setup.compostsForBark(PatchType.CELASTRUS));
		setup.choice(PatchType.CELASTRUS).setProtect(true);
		setup.choice(PatchType.CELASTRUS).setCompost(true);

		setup.choice(PatchType.TREE).setProtect(false);
		assertTrue(setup.composts(PatchType.TREE));
		setup.choice(PatchType.CELASTRUS).setHarvest(false);
		assertFalse("protected, and no bark to gain", setup.composts(PatchType.CELASTRUS));
		setup.choice(PatchType.CELASTRUS).setProtect(false);
		assertTrue(setup.composts(PatchType.CELASTRUS));

		setup.setCompost(Compost.NONE);
		assertFalse(setup.composts(PatchType.HERB));
	}
}
