package com.patchpilot.plan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import com.patchpilot.data.Compost;
import com.patchpilot.data.Gear;
import com.patchpilot.data.PatchCatalog;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.data.PatchType;
import com.patchpilot.data.Tool;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.setup.PlayerFacts;
import com.patchpilot.setup.RunProfile;
import com.patchpilot.setup.RunStop;
import com.patchpilot.setup.SavedRuns;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class LoadoutPlannerTest
{
	@Test
	public void splitsTheRunAtEachBankStop()
	{
		RunProfile run = run("herb_catherby", "herb_falador", "bank:seers_village", "tree_falador");
		List<Leg> legs = LoadoutPlanner.plan(run, crops());

		assertEquals(2, legs.size());
		assertTrue(legs.get(0).atStart());
		assertEquals(2, legs.get(0).getPatches().size());
		assertEquals(2, legs.get(1).getStopIndex());
		assertEquals("seers_village", legs.get(1).getBank().getKey());
		assertEquals(1, legs.get(1).getPatches().size());
	}

	@Test
	public void aRunThatStartsAtABankHasNothingToBringToIt()
	{
		List<Leg> legs = LoadoutPlanner.plan(run("bank:catherby", "herb_catherby"), crops());

		assertEquals(2, legs.size());
		assertTrue(legs.get(0).getPatches().isEmpty());
		assertTrue(legs.get(0).getLoadout().isEmpty());
		assertEquals(0, legs.get(0).slots());
	}

	@Test
	public void herbsNeedTheirToolsSeedsAndCompost()
	{
		Leg leg = only(run("herb_catherby", "herb_falador"), crops());

		assertEquals(names("Spade", "Rake", "Seed dibber", "Ranarr seed", "Ultracompost"), names(leg));
		assertEquals("seeds stack", 2, item(leg, "Ranarr seed").getQuantity());
		assertEquals(1, item(leg, "Ranarr seed").slots());
		assertEquals("a bucket each", 2, item(leg, "Ultracompost").slots());
		assertEquals("no room kept for the herbs: they're noted as they're picked", 6, leg.slots());
	}

	@Test
	public void noSeedDibberForThoseWhoPlantByHand()
	{
		CropSetup setup = crops();
		setup.facts().setPlantsBarehanded(true);
		Leg leg = only(run("herb_catherby"), setup);

		assertNull(item(leg, "Seed dibber"));
	}

	@Test
	public void protectedTreesNeedNotedPaymentsAndCoinsButNoCompost()
	{
		Leg leg = only(run("tree_falador", "tree_lumbridge", "tree_varrock"), crops());

		assertEquals(names("Spade", "Rake", "Magic sapling", "Coconut", "Coins"), names(leg));
		assertEquals("a slot each", 3, item(leg, "Magic sapling").slots());
		LoadoutItem coconuts = item(leg, "Coconut");
		assertEquals(75, coconuts.getQuantity());
		assertTrue(coconuts.isNoted());
		assertEquals(1, coconuts.slots());
		assertEquals(600, item(leg, "Coins").getQuantity());
		assertEquals(7, leg.slots());
	}

	@Test
	public void skippedPatchesAreLeftOutAndAPaymentOnlyVisitBringsItsPaymentAndTeleport()
	{
		RunProfile run = run("tree_falador falador_tablet", "tree_lumbridge lumbridge_tablet", "tree_varrock");
		Leg leg = LoadoutPlanner.plan(run, crops(), patch -> patch.getKey().equals("tree_falador")
			? LoadoutPlanner.Visit.PROTECT_ONLY
			: patch.getKey().equals("tree_lumbridge") ? LoadoutPlanner.Visit.SKIP : LoadoutPlanner.Visit.FULL).get(0);

		assertEquals(2, leg.getPatches().size());
		assertEquals(names("Spade", "Rake", "Magic sapling", "Coconut", "Coins", "Falador tablet"), names(leg));
		assertEquals(1, item(leg, "Magic sapling").getQuantity());
		assertEquals(50, item(leg, "Coconut").getQuantity());
		assertEquals(200, item(leg, "Coins").getQuantity());
	}

	@Test
	public void aLegWithOnlyAPaymentToMakeNeedsNoTools()
	{
		Leg leg = LoadoutPlanner.plan(run("tree_falador"), crops(), patch -> LoadoutPlanner.Visit.PROTECT_ONLY).get(0);

		assertEquals(names("Coconut"), names(leg));
	}

	@Test
	public void aLegOfProtectedTreesNeedsCompostOnlyForCelastrusBark()
	{
		CropSetup setup = crops();
		setup.choice(PatchType.CELASTRUS).setCrop("celastrus");
		Leg leg = only(run("tree_falador", "fruit_tree_catherby", "celastrus_farming_guild"), setup);
		assertEquals(1, item(leg, "Ultracompost").getQuantity());

		setup.choice(PatchType.CELASTRUS).setCompost(false);
		leg = only(run("tree_falador", "fruit_tree_catherby", "celastrus_farming_guild"), setup);
		assertNull(item(leg, "Ultracompost"));
		setup.choice(PatchType.CELASTRUS).setCompost(true);

		setup.choice(PatchType.CELASTRUS).setHarvest(false);
		leg = only(run("tree_falador", "fruit_tree_catherby", "celastrus_farming_guild"), setup);
		assertNull(item(leg, "Ultracompost"));
	}

	@Test
	public void anUnprotectedTreeGetsCompostInstead()
	{
		CropSetup setup = crops();
		setup.choice(PatchType.TREE).setProtect(false);
		Leg leg = only(run("tree_falador"), setup);

		assertNull(item(leg, "Coconut"));
		assertEquals(1, item(leg, "Ultracompost").getQuantity());
	}

	@Test
	public void theBottomlessBucketIsOneSlotForEveryPatch()
	{
		CropSetup setup = crops();
		setup.setCompost(Compost.BOTTOMLESS);
		Leg leg = only(run("herb_catherby", "herb_falador", "herb_ardougne"), setup);

		assertEquals(1, item(leg, "Bottomless bucket").getQuantity());
		assertEquals(1, item(leg, "Bottomless bucket").slots());
	}

	@Test
	public void noCompostMeansNoBucketsAndSmallerHerbHarvests()
	{
		CropSetup setup = crops();
		setup.setCompost(Compost.NONE);
		Leg leg = only(run("herb_catherby"), setup);

		assertNull(item(leg, "Ultracompost"));
		assertEquals("3 lives, saving 81 in 256", 3 * 256.0 / 175,
			LoadoutPlanner.expectedHarvest(PatchType.HERB, setup, false), 1e-9);
	}

	@Test
	public void woadAndLimpwurtGiveMoreThanOneWhenPicked()
	{
		CropSetup setup = crops();
		setup.choice(PatchType.FLOWER).setCrop("marigold");
		assertEquals(1, LoadoutPlanner.expectedHarvest(PatchType.FLOWER, setup, false), 1e-9);
		setup.choice(PatchType.FLOWER).setCrop("woad");
		assertEquals(3, LoadoutPlanner.expectedHarvest(PatchType.FLOWER, setup, false), 1e-9);
		setup.choice(PatchType.FLOWER).setCrop("limpwurt");
		assertEquals("the average at 99", 7.45, LoadoutPlanner.expectedHarvest(PatchType.FLOWER, setup, false), 1e-9);
	}

	@Test
	public void eachLegListsOnlyTheToolsItUses()
	{
		List<Leg> legs = LoadoutPlanner.plan(run("herb_catherby", "bank:catherby", "tree_falador"), crops());

		assertEquals(names("Spade", "Rake", "Seed dibber", "Ranarr seed", "Ultracompost"), names(legs.get(0)));
		assertEquals(names("Spade", "Rake", "Magic sapling", "Coconut", "Coins"), names(legs.get(1)));
	}

	@Test
	public void aTypeWithNoCropChosenIsFlaggedNotCounted()
	{
		CropSetup setup = new CropSetup();
		Leg leg = only(run("herb_catherby"), setup);

		assertTrue(leg.getMissingCrops().contains(PatchType.HERB));
		assertEquals(names("Spade", "Rake", "Seed dibber"), names(leg));
	}

	@Test
	public void allotmentsTakeThreeSeedsAndProtectionPayments()
	{
		CropSetup setup = crops();
		setup.choice(PatchType.ALLOTMENT).setCrop("potato");
		setup.choice(PatchType.FLOWER).setCrop("marigold");
		Leg leg = only(run("allotment_catherby_north", "allotment_catherby_south", "flower_catherby"), setup);

		assertEquals(names("Spade", "Rake", "Seed dibber", "Potato seed", "Marigold seed", "Ultracompost", "Compost"),
			names(leg));
		assertEquals("3 to an allotment", 6, item(leg, "Potato seed").getQuantity());
		assertEquals(1, item(leg, "Potato seed").slots());
		assertEquals("compost raises an allotment's yield, protected or not", 3,
			item(leg, "Ultracompost").getQuantity());
		LoadoutItem payment = item(leg, "Compost");
		assertEquals("2 buckets a patch", 4, payment.getQuantity());
		assertTrue(payment.isNoted());
		assertEquals(9, leg.slots());
		assertTrue(leg.fits());
	}

	@Test
	public void everyTreeInOneLegDoesntFit()
	{
		CropSetup setup = crops();
		for (PatchType type : PatchType.values())
		{
			setup.choice(type).setProtect(false);
		}
		setup.choice(PatchType.HARDWOOD_TREE).setCrop("mahogany");
		setup.choice(PatchType.CALQUAT).setCrop("calquat");
		setup.choice(PatchType.CELASTRUS).setCrop("celastrus");
		setup.choice(PatchType.REDWOOD).setCrop("redwood");
		RunProfile run = new SavedRuns().create("Every tree");
		for (PatchLocation patch : PatchCatalog.all())
		{
			if (patch.getType().isTree())
			{
				run.add(RunStop.patch(patch.getKey()));
			}
		}
		Leg leg = only(run, setup);

		assertTrue(leg.slots() > LoadoutPlanner.INVENTORY_SLOTS);
		assertFalse(leg.fits());
	}

	@Test
	public void tabletsStackOneForEachStop()
	{
		Leg leg = only(run("herb_catherby catherby_tablet", "fruit_tree_catherby catherby_tablet"), crops());

		LoadoutItem tablets = item(leg, "Catherby tablet");
		assertEquals(2, tablets.getQuantity());
		assertEquals(1, tablets.slots());
	}

	@Test
	public void aTabletTakesASlot()
	{
		Leg walking = only(run("herb_catherby"), crops());
		Leg teleporting = only(run("herb_catherby catherby_tablet"), crops());

		assertEquals(walking.slots() + 1, teleporting.slots());
	}

	@Test
	public void keptItemsAreOneForTheLegAndWornOnesTakeNoSlot()
	{
		Leg leg = only(run("herb_ardougne ardougne_cloak_ardougne_farm", "herb_port_phasmatys ectophial",
			"herb_farming_guild skills_necklace_farming_guild", "celastrus_farming_guild skills_necklace_farming_guild"),
			crops());

		LoadoutItem ectophial = item(leg, "Ectophial");
		assertEquals(LoadoutItem.Place.INVENTORY, ectophial.getPlace());
		assertEquals(1, ectophial.slots());
		LoadoutItem cloak = item(leg, "Ardougne cloak");
		assertEquals(LoadoutItem.Place.WORN, cloak.getPlace());
		assertEquals(0, cloak.slots());
		assertEquals("the necklace has charges for both", 1, item(leg, "Skills necklace").getQuantity());
	}

	@Test
	public void aSpellsRunesGoInTheRunePouch()
	{
		CropSetup setup = crops();
		Leg leg = only(run("herb_catherby camelot_teleport", "fruit_tree_catherby camelot_teleport"), setup);

		assertEquals(1, item(leg, "Rune pouch").slots());
		LoadoutItem air = item(leg, "Air rune");
		assertEquals(10, air.getQuantity());
		assertEquals(LoadoutItem.Place.RUNE_POUCH, air.getPlace());
		assertEquals(0, air.slots());
		assertEquals(2, item(leg, "Law rune").getQuantity());

		setup.setFacts(new PlayerFacts());
		leg = only(run("herb_catherby camelot_teleport"), setup);
		assertNull(item(leg, "Rune pouch"));
		assertEquals("loose, a stack each", 1, item(leg, "Air rune").slots());
		assertEquals(1, item(leg, "Law rune").slots());
	}

	@Test
	public void aFourthKindOfRuneDoesntFitInTheRunePouch()
	{
		Leg leg = only(run("tree_varrock varrock_teleport", "tree_falador falador_teleport"), crops());

		assertEquals(LoadoutItem.Place.RUNE_POUCH, item(leg, "Air rune").getPlace());
		assertEquals(LoadoutItem.Place.RUNE_POUCH, item(leg, "Fire rune").getPlace());
		assertEquals(LoadoutItem.Place.RUNE_POUCH, item(leg, "Law rune").getPlace());
		LoadoutItem water = item(leg, "Water rune");
		assertEquals(LoadoutItem.Place.INVENTORY, water.getPlace());
		assertEquals(1, water.slots());
	}

	@Test
	public void aDivineRunePouchHoldsAFourthKind()
	{
		CropSetup setup = crops();
		PlayerFacts facts = new PlayerFacts();
		facts.setOwned(new HashSet<>(Collections.singleton(ItemID.DIVINE_RUNE_POUCH)));
		setup.setFacts(facts);
		Leg leg = only(run("tree_varrock varrock_teleport", "tree_falador falador_teleport"), setup);

		assertEquals(LoadoutItem.Place.RUNE_POUCH, item(leg, "Water rune").getPlace());
		LoadoutItem pouch = item(leg, "Divine rune pouch");
		assertEquals("one pouch for both spells", 1, pouch.getQuantity());
		assertTrue("a plain one does too", pouch.getAlsoCounts().contains(ItemID.BH_RUNE_POUCH));
		assertNull(item(leg, "Rune pouch"));
	}

	@Test
	public void onlyOneNecklaceCanBeWorn()
	{
		CropSetup setup = crops();
		setup.choice(PatchType.HARDWOOD_TREE).setCrop("mahogany");
		Leg leg = only(run("herb_farming_guild skills_necklace_farming_guild",
			"hardwood_tree_fossil_island_east digsite_pendant_fossil_island"), setup);

		assertEquals(LoadoutItem.Place.WORN, item(leg, "Skills necklace").getPlace());
		LoadoutItem pendant = item(leg, "Digsite pendant");
		assertEquals("the neck is taken, so it's carried", LoadoutItem.Place.INVENTORY, pendant.getPlace());
		assertEquals(1, pendant.slots());
	}

	@Test
	public void gearIsWornAndTakesNoSlots()
	{
		CropSetup setup = crops();
		own(setup, Gear.GRACEFUL);
		Leg plain = only(run("herb_catherby"), crops());
		Leg leg = only(run("herb_catherby"), setup);

		for (String piece : names("Graceful hood", "Graceful cape", "Graceful top", "Graceful legs",
			"Graceful gloves", "Graceful boots"))
		{
			assertEquals(piece, LoadoutItem.Place.WORN, item(leg, piece).getPlace());
		}
		assertEquals(plain.slots(), leg.slots());
		assertTrue("any recolour does", item(leg, "Graceful hood").getAlsoCounts()
			.contains(ItemID.ZEAH_GRACEFUL_HOOD_HOSIDIUS));
	}

	@Test
	public void gearClashingWithATeleportsCapeIsLeftOff()
	{
		CropSetup setup = crops();
		own(setup, Gear.GRACEFUL, Gear.FARMING_CAPE);
		Leg leg = only(run("herb_farming_guild max_cape_farming_guild"), setup);

		assertEquals(LoadoutItem.Place.WORN, item(leg, "Max cape").getPlace());
		assertNull(item(leg, "Graceful cape"));
		assertNull(item(leg, "Farming cape"));
		assertFalse(leg.isFarmingCapeWorn());
	}

	@Test
	public void theFarmingCapeIsWornOverAnArdougneCloak()
	{
		CropSetup setup = crops();
		own(setup, Gear.GRACEFUL, Gear.FARMING_CAPE);
		Leg leg = only(run("herb_ardougne ardougne_cloak_ardougne_farm"), setup);

		assertEquals(LoadoutItem.Place.WORN, item(leg, "Farming cape").getPlace());
		assertTrue(leg.isFarmingCapeWorn());
		LoadoutItem cloak = item(leg, "Ardougne cloak");
		assertEquals("it teleports from the inventory", LoadoutItem.Place.INVENTORY, cloak.getPlace());
		assertEquals(1, cloak.slots());
		assertNull(item(leg, "Graceful cape"));

		leg = only(run("tree_falador", "fruit_tree_catherby ardougne_cloak_ardougne_farm"), setup);
		assertEquals("no herbs, so the cape stays home", LoadoutItem.Place.WORN, item(leg, "Ardougne cloak").getPlace());
		assertNull(item(leg, "Farming cape"));
	}

	@Test
	public void onlyThePiecesOwnedAreWorn()
	{
		CropSetup setup = crops();
		PlayerFacts facts = setup.facts();
		facts.setOwned(new HashSet<>(Arrays.asList(ItemID.GRACEFUL_BOOTS, ItemID.TITHE_REWARD_HAT_MALE)));
		Leg leg = only(run("herb_catherby"), setup);

		assertEquals(LoadoutItem.Place.WORN, item(leg, "Graceful boots").getPlace());
		assertNull(item(leg, "Graceful hood"));
		assertEquals(LoadoutItem.Place.WORN, item(leg, "Farmer's strawhat").getPlace());
		assertEquals("the hat alone, no set bonus", 0.004, leg.getXpBonus(), 1e-9);
	}

	@Test
	public void theFarmersOutfitComesBeforeGracefulAndAddsXp()
	{
		CropSetup setup = crops();
		own(setup, Gear.FARMERS_OUTFIT);
		own(setup, Gear.GRACEFUL);
		Leg leg = only(run("herb_catherby"), setup);

		assertEquals(LoadoutItem.Place.WORN, item(leg, "Farmer's strawhat").getPlace());
		assertNull(item(leg, "Graceful hood"));
		assertEquals("the cape and gloves still go on", LoadoutItem.Place.WORN, item(leg, "Graceful cape").getPlace());
		assertEquals(LoadoutItem.Place.WORN, item(leg, "Graceful gloves").getPlace());
		assertEquals("2.5% with the set", 0.025, leg.getXpBonus(), 1e-9);
		assertTrue("the jacket's other version counts", item(leg, "Farmer's jacket").getAlsoCounts()
			.contains(ItemID.TITHE_REWARD_TORSO_FEMALE));
	}

	@Test
	public void magicSecateursAreCarriedWhenAStaffIsWielded()
	{
		CropSetup setup = crops();
		own(setup, Gear.MAGIC_SECATEURS);
		Leg leg = only(run("herb_farming_guild fairy_ring_cir_south_of_mount_karuulm"), setup);

		assertEquals(LoadoutItem.Place.WORN, item(leg, "Dramen staff").getPlace());
		LoadoutItem secateurs = item(leg, "Magic secateurs");
		assertEquals("they work from the inventory too", LoadoutItem.Place.INVENTORY, secateurs.getPlace());
		assertEquals(1, secateurs.slots());
	}

	@Test
	public void aFairyRingsStaffBringsAnyArdougneCloak()
	{
		CropSetup setup = crops();
		Leg leg = only(run("herb_farming_guild fairy_ring_cir_south_of_mount_karuulm"), setup);

		LoadoutItem cloak = item(leg, "Ardougne cloak");
		assertEquals(ItemID.ARDY_CAPE_EASY, cloak.getItemId());
		assertTrue("any tier does", cloak.getAlsoCounts().containsAll(Arrays.asList(ItemID.ARDY_CAPE_MEDIUM,
			ItemID.ARDY_CAPE_HARD, ItemID.ARDY_CAPE_ELITE, ItemID.SKILLCAPE_MAX_ARDY)));
		assertEquals(LoadoutItem.Place.WORN, cloak.getPlace());

		own(setup, Gear.FARMING_CAPE);
		leg = only(run("herb_farming_guild fairy_ring_cir_south_of_mount_karuulm"), setup);
		assertEquals(LoadoutItem.Place.WORN, item(leg, "Farming cape").getPlace());
		assertEquals(LoadoutItem.Place.INVENTORY, item(leg, "Ardougne cloak").getPlace());

		setup.setCloakWithStaff(false);
		leg = only(run("herb_farming_guild fairy_ring_cir_south_of_mount_karuulm"), setup);
		assertNull(item(leg, "Ardougne cloak"));
		assertEquals(LoadoutItem.Place.WORN, item(leg, "Farming cape").getPlace());

		assertNull("no staff, no cloak", item(only(run("herb_farming_guild skills_necklace_farming_guild"), crops()),
			"Ardougne cloak"));
	}

	@Test
	public void theStaffToTheNextBankBringsTheCloakToo()
	{
		List<Leg> legs = LoadoutPlanner.plan(run("herb_catherby", "bank:zanaris fairy_ring_bks_zanaris", "herb_falador"),
			crops());

		assertEquals(LoadoutItem.Place.WORN, item(legs.get(0), "Ardougne cloak").getPlace());
		assertNull(item(legs.get(1), "Ardougne cloak"));
	}

	@Test
	public void aCloakAlreadyTakenServesTheStaff()
	{
		String farm = "herb_ardougne ardougne_cloak_ardougne_farm";
		String ring = "herb_farming_guild fairy_ring_cir_south_of_mount_karuulm";
		for (RunProfile run : Arrays.asList(run(farm, ring), run(ring, farm)))
		{
			Leg leg = only(run, crops());
			List<String> names = names(leg);
			assertEquals(names.indexOf("Ardougne cloak"), names.lastIndexOf("Ardougne cloak"));
			assertEquals("the farm needs cloak 2 or better", ItemID.ARDY_CAPE_MEDIUM,
				item(leg, "Ardougne cloak").getItemId());
		}
	}

	@Test
	public void theCloakIsCarriedWhenAnotherCapeIsWorn()
	{
		Leg leg = only(run("herb_farming_guild max_cape_farming_guild",
			"herb_catherby fairy_ring_cjr_sinclair_mansion"), crops());

		assertEquals(LoadoutItem.Place.WORN, item(leg, "Max cape").getPlace());
		LoadoutItem cloak = item(leg, "Ardougne cloak");
		assertEquals(LoadoutItem.Place.INVENTORY, cloak.getPlace());
		assertEquals(1, cloak.slots());
	}

	@Test
	public void gearOnlyGoesWhereItHelps()
	{
		CropSetup setup = crops();
		own(setup, Gear.MAGIC_SECATEURS);
		own(setup, Gear.FARMING_CAPE);
		own(setup, Gear.HERB_SACK);
		Leg leg = only(run("tree_falador"), setup);

		assertNull(item(leg, "Magic secateurs"));
		assertNull(item(leg, "Farming cape"));
		assertNull(item(leg, "Herb sack"));
	}

	@Test
	public void secateursAndTheFarmingCapeMeanMoreHerbs()
	{
		CropSetup setup = crops();
		assertEquals("6 lives, saving 81 in 256", 6 * 256.0 / 175, LoadoutPlanner.expectedHarvest(PatchType.HERB, setup, false),
			1e-9);
		own(setup, Gear.MAGIC_SECATEURS);
		assertEquals("88 + 1 in 256", 6 * 256.0 / 167, LoadoutPlanner.expectedHarvest(PatchType.HERB, setup, false), 1e-9);
		assertEquals("92 + 1 in 256", 6 * 256.0 / 163, LoadoutPlanner.expectedHarvest(PatchType.HERB, setup, true), 1e-9);
		assertEquals("the cape's for herbs only", LoadoutPlanner.expectedHarvest(PatchType.ALLOTMENT, setup, false),
			LoadoutPlanner.expectedHarvest(PatchType.ALLOTMENT, setup, true), 1e-9);
	}

	@Test
	public void theHerbSackGoesOnHerbLegsAndTakesASlot()
	{
		CropSetup setup = crops();
		own(setup, Gear.HERB_SACK);
		Leg leg = only(run("herb_catherby", "herb_falador"), setup);
		assertEquals(1, item(leg, "Herb sack").slots());
		assertEquals(LoadoutItem.Place.INVENTORY, item(leg, "Herb sack").getPlace());
	}

	@Test
	public void aBanksTeleportIsCarriedOnTheLegThatGoesToIt()
	{
		List<Leg> legs = LoadoutPlanner.plan(run("herb_catherby", "bank:catherby catherby_tablet", "tree_falador"), crops());

		assertEquals(1, item(legs.get(0), "Catherby tablet").getQuantity());
		assertNull(item(legs.get(1), "Catherby tablet"));
	}

	@Test
	public void notedPaymentsForTheNextLegsComeFromTheStart()
	{
		List<Leg> legs = LoadoutPlanner.plan(run("tree_falador", "tree_lumbridge", "bank:catherby", "tree_varrock",
			"tree_taverley", "tree_gnome_stronghold", "bank:seers_village", "tree_farming_guild"), crops());

		assertEquals(150, item(legs.get(0), "Coconut").getQuantity());
		assertEquals(1, item(legs.get(0), "Coconut").slots());
		assertEquals("what's carried on from here", 100, item(legs.get(1), "Coconut").getQuantity());
		assertEquals(25, item(legs.get(2), "Coconut").getQuantity());
		assertEquals("saplings take a slot each", 2, item(legs.get(0), "Magic sapling").getQuantity());
		assertEquals(1200, item(legs.get(0), "Coins").getQuantity());
		assertEquals(800, item(legs.get(1), "Coins").getQuantity());
		assertEquals(200, item(legs.get(2), "Coins").getQuantity());
	}

	@Test
	public void seedsAndTabletsForTheNextLegsComeFromTheStartButNotBuckets()
	{
		List<Leg> legs = LoadoutPlanner.plan(run("herb_catherby catherby_tablet", "bank:seers_village",
			"herb_falador falador_tablet", "herb_ardougne catherby_tablet"), crops());

		assertEquals(3, item(legs.get(0), "Ranarr seed").getQuantity());
		assertEquals(2, item(legs.get(0), "Catherby tablet").getQuantity());
		assertNull("not a stack the first leg has", item(legs.get(0), "Falador tablet"));
		assertEquals(1, item(legs.get(0), "Ultracompost").getQuantity());
		assertEquals(1, item(legs.get(0), "Spade").getQuantity());
		assertEquals(2, item(legs.get(1), "Ultracompost").getQuantity());
	}

	@Test
	public void keptTeleportItemsAndThePairedCloakAreOneHoweverManyLegs()
	{
		List<Leg> legs = LoadoutPlanner.plan(run("herb_farming_guild fairy_ring_cir_south_of_mount_karuulm",
			"tree_farming_guild skills_necklace_farming_guild", "bank:seers_village",
			"allotment_farming_guild_north fairy_ring_cir_south_of_mount_karuulm",
			"fruit_tree_farming_guild skills_necklace_farming_guild"), crops());

		for (Leg leg : legs)
		{
			assertEquals(1, item(leg, "Ardougne cloak").getQuantity());
			assertEquals(1, item(leg, "Skills necklace").getQuantity());
		}
	}

	@Test
	public void runesForTheNextLegsComeFromTheStart()
	{
		List<Leg> legs = LoadoutPlanner.plan(run("herb_catherby camelot_teleport", "bank:seers_village",
			"herb_falador camelot_teleport"), crops());

		assertEquals(10, item(legs.get(0), "Air rune").getQuantity());
		assertEquals(LoadoutItem.Place.RUNE_POUCH, item(legs.get(0), "Air rune").getPlace());
		assertEquals(5, item(legs.get(1), "Air rune").getQuantity());
		assertEquals(2, item(legs.get(0), "Law rune").getQuantity());
	}

	@Test
	public void theApeAtollTeleportsBananaIsCarriedLooseAndDoesntStack()
	{
		List<Leg> legs = LoadoutPlanner.plan(run("herb_catherby ape_atoll_teleport", "herb_ardougne ape_atoll_teleport",
			"bank:seers_village", "herb_falador ape_atoll_teleport"), crops());

		LoadoutItem banana = item(legs.get(0), "Banana");
		assertEquals(LoadoutItem.Place.INVENTORY, banana.getPlace());
		assertEquals("not the next leg's as well", 2, banana.getQuantity());
		assertEquals(2, banana.slots());
		assertEquals(6, item(legs.get(0), "Law rune").getQuantity());
	}

	@Test
	public void paymentsArentBroughtForwardToALegThatUsesNone()
	{
		List<Leg> legs = LoadoutPlanner.plan(run("herb_catherby", "bank:catherby", "tree_falador"), crops());
		assertNull(item(legs.get(0), "Coconut"));
		assertEquals(25, item(legs.get(1), "Coconut").getQuantity());

		legs = LoadoutPlanner.plan(run("tree_lumbridge", "bank:catherby", "herb_catherby", "bank:seers_village",
			"tree_falador"), crops());
		assertEquals("they'd take a slot on the herb leg", 25, item(legs.get(0), "Coconut").getQuantity());
		assertNull(item(legs.get(1), "Coconut"));
		assertEquals(25, item(legs.get(2), "Coconut").getQuantity());

		CropSetup yews = crops();
		yews.choice(PatchType.TREE).setCrop("yew");
		legs = LoadoutPlanner.plan(run("tree_lumbridge", "bank:catherby", "fruit_tree_catherby"), yews);
		assertNull("another payment isn't a stack to add to", item(legs.get(0), "Coconut"));
	}

	@Test
	public void differentTreesPaidForWithTheSameThingShareItsNotes()
	{
		List<Leg> legs = LoadoutPlanner.plan(run("fruit_tree_catherby", "bank:catherby", "tree_falador"), crops());
		assertEquals("15 for the dragonfruit and 25 for the magic", 40, item(legs.get(0), "Coconut").getQuantity());
	}

	@Test
	public void aLegWithNothingReadyIsLeftOutOfTheOnesAroundIt()
	{
		RunProfile run = run("tree_lumbridge", "bank:catherby catherby_tablet", "herb_catherby",
			"bank:seers_village camelot_tablet", "tree_falador");
		List<Leg> legs = LoadoutPlanner.plan(run, crops(), patch -> patch.getType() == PatchType.HERB
			? LoadoutPlanner.Visit.SKIP : LoadoutPlanner.Visit.FULL);

		assertEquals(3, legs.size());
		assertEquals("nothing's in the way of the last leg's", 50, item(legs.get(0), "Coconut").getQuantity());
		assertNull("that bank's skipped", item(legs.get(0), "Catherby tablet"));
		assertEquals("so this is the next one", 1, item(legs.get(0), "Camelot tablet").getQuantity());
		assertEquals(25, item(legs.get(2), "Coconut").getQuantity());
	}

	@Test
	public void theLastBankNeedsNoTeleportWhenNothingAfterItIsReady()
	{
		RunProfile run = run("tree_lumbridge", "bank:catherby catherby_tablet", "tree_falador");
		List<Leg> legs = LoadoutPlanner.plan(run, crops(), patch -> patch.getKey().equals("tree_falador")
			? LoadoutPlanner.Visit.SKIP : LoadoutPlanner.Visit.FULL);

		assertNull(item(legs.get(0), "Catherby tablet"));
		assertEquals(25, item(legs.get(0), "Coconut").getQuantity());
	}

	@Test
	public void aBankWithNoPatchesAfterItKeepsItsTeleport()
	{
		List<Leg> legs = LoadoutPlanner.plan(run("tree_lumbridge", "bank:catherby catherby_tablet"), crops());
		assertEquals(1, item(legs.get(0), "Catherby tablet").getQuantity());
	}

	@Test
	public void aStopTakesNoTeleportUntilOneIsChosen()
	{
		RunProfile run = new SavedRuns().create("Choosing");
		run.add(RunStop.patch("herb_catherby"));
		assertNull(run.getStops().get(0).teleport());

		run.setTeleport(0, "catherby_tablet");
		assertEquals("Catherby tablet", run.getStops().get(0).teleport().getName());
		assertTrue("still the same stop", run.contains(RunStop.patch("herb_catherby")));
		run.setTeleport(0, "from_a_newer_version");
		assertNull(run.getStops().get(0).teleport());
		run.setTeleport(0, null);
		assertNull(run.getStops().get(0).getTeleportChoice());
	}

	@Test
	public void countsHowManyTeleportsUseAKeptItem()
	{
		Leg leg = only(run("tree_farming_guild skills_necklace_farming_guild",
			"herb_farming_guild skills_necklace_farming_guild"), crops());

		assertEquals(2, item(leg, "Skills necklace").getUses());
		assertEquals(1, item(leg, "Skills necklace").getQuantity());
		assertEquals(0, item(leg, "Spade").getUses());
	}

	private static CropSetup crops()
	{
		CropSetup setup = new CropSetup();
		setup.choice(PatchType.HERB).setCrop("ranarr");
		setup.choice(PatchType.TREE).setCrop("magic");
		setup.choice(PatchType.FRUIT_TREE).setCrop("dragonfruit");
		PlayerFacts facts = new PlayerFacts();
		facts.setOwned(new HashSet<>(Collections.singleton(ItemID.BH_RUNE_POUCH)));
		setup.setFacts(facts);
		return setup;
	}

	static void own(CropSetup setup, Gear... gear)
	{
		PlayerFacts facts = setup.facts();
		Set<Integer> owned = new HashSet<>(facts.getOwned());
		for (Gear each : gear)
		{
			for (Gear.Piece piece : each.getPieces())
			{
				owned.add(piece.getItemId());
			}
		}
		facts.setOwned(owned);
		setup.setFacts(facts);
	}

	private static RunProfile run(String... stops)
	{
		RunProfile run = new SavedRuns().create("Test run");
		for (String stop : stops)
		{
			String[] parts = stop.split(" ");
			String key = parts[0];
			RunStop runStop = key.startsWith("bank:") ? RunStop.bank(key.substring(5)) : RunStop.patch(key);
			run.add(parts.length > 1 ? runStop.withTeleport(parts[1]) : runStop);
		}
		return run;
	}

	private static Leg only(RunProfile run, CropSetup setup)
	{
		List<Leg> legs = LoadoutPlanner.plan(run, setup);
		assertEquals(1, legs.size());
		return legs.get(0);
	}

	private static LoadoutItem item(Leg leg, String name)
	{
		for (LoadoutItem item : leg.getLoadout())
		{
			if (item.getName().equals(name))
			{
				return item;
			}
		}
		return null;
	}

	private static List<String> names(Leg leg)
	{
		List<String> names = new ArrayList<>();
		for (LoadoutItem item : leg.getLoadout())
		{
			names.add(item.getName());
		}
		return names;
	}

	private static List<String> names(String... names)
	{
		List<String> list = new ArrayList<>();
		java.util.Collections.addAll(list, names);
		return list;
	}
}
