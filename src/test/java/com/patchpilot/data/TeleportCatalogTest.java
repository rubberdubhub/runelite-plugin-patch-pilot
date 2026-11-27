package com.patchpilot.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.SpriteID;
import org.junit.Test;

public class TeleportCatalogTest
{
	@Test
	public void everyTeleportHasAUniqueKeyAndWhatItTakes()
	{
		Set<String> keys = new HashSet<>();
		for (Teleport teleport : TeleportCatalog.all())
		{
			assertTrue("duplicate key " + teleport.getKey(), keys.add(teleport.getKey()));
			assertEquals(teleport.getName(), teleport.getKind() == Teleport.Kind.NONE, teleport.getNeeds().isEmpty());
			for (Teleport.Need need : teleport.getNeeds())
			{
				assertTrue(teleport.getName(), need.getItemId() > 0 && need.getQuantity() > 0);
			}
		}
		assertTrue(keys.size() > 200);
	}

	@Test
	public void readsTabletsJewelleryAndSpells()
	{
		Teleport tablet = TeleportCatalog.find("camelot_tablet");
		assertEquals(Teleport.Kind.TABLET, tablet.getKind());
		assertEquals(ItemID.POH_TABLET_CAMELOTTELEPORT, tablet.getNeeds().get(0).getItemId());

		Teleport necklace = TeleportCatalog.find("skills_necklace_farming_guild");
		assertEquals(Teleport.Kind.WORN, necklace.getKind());
		assertEquals("Skills necklace", necklace.getNeeds().get(0).getName());
		assertFalse("other charges count", necklace.getNeeds().get(0).getAlsoCounts().isEmpty());

		Teleport spell = TeleportCatalog.find("camelot_teleport");
		assertEquals(Teleport.Kind.SPELL, spell.getKind());
		Teleport.Need air = spell.getNeeds().get(0);
		assertEquals(ItemID.AIRRUNE, air.getItemId());
		assertEquals(5, air.getQuantity());
		assertTrue(air.getAlsoCounts().contains(ItemID.DUSTRUNE));
		assertTrue(air.getSuppliedBy().contains(ItemID.STAFF_OF_AIR));

		assertNull(TeleportCatalog.find("from_a_newer_version"));
	}

	@Test
	public void everyWornTeleportKnowsWhereItsWorn()
	{
		for (Teleport teleport : TeleportCatalog.all())
		{
			if (teleport.getKind() == Teleport.Kind.WORN)
			{
				assertNotNull(teleport.getName(), teleport.getWornSlot());
			}
			else
			{
				assertNull(teleport.getName(), teleport.getWornSlot());
			}
		}
		assertEquals("neck", TeleportCatalog.find("digsite_pendant_fossil_island").getWornSlot());
		assertEquals("ring", TeleportCatalog.find("ring_of_dueling_castle_wars").getWornSlot());
		assertEquals("cape", TeleportCatalog.find("max_cape_farming_guild").getWornSlot());
		assertEquals("weapon", TeleportCatalog.find("fairy_ring_cir_south_of_mount_karuulm").getWornSlot());

		for (String[] worn : new String[][]{{"Xeric's talisman", "neck"}, {"Book of the dead", "shield"},
			{"Chronicle", "shield"}, {"Drakan's medallion", "neck"}, {"Pharaoh's sceptre", "weapon"},
			{"Rada's blessing", "ammo"}, {"Skull sceptre", "weapon"}, {"Western banner", "weapon"}})
		{
			Teleport teleport = named(worn[0]);
			assertEquals(worn[0], Teleport.Kind.WORN, teleport.getKind());
			assertEquals(worn[0], worn[1], teleport.getWornSlot());
		}
		for (String kept : new String[]{"Ectophial", "Enchanted lyre", "Royal seed pod"})
		{
			assertEquals(kept, Teleport.Kind.ITEM, named(kept).getKind());
		}
	}

	private static Teleport named(String start)
	{
		for (Teleport teleport : TeleportCatalog.all())
		{
			if (teleport.getName().startsWith(start))
			{
				return teleport;
			}
		}
		throw new AssertionError("no teleport named " + start);
	}

	@Test
	public void everySpellHasItsSpellbookIcon()
	{
		for (Teleport teleport : TeleportCatalog.all())
		{
			boolean spell = teleport.getKind() == Teleport.Kind.SPELL;
			boolean battlefront = teleport.getName().startsWith("Battlefront Teleport");
			assertEquals(teleport.getName(), spell && !battlefront, SpellIcons.of(teleport) >= 0);
		}
		assertEquals(SpriteID.Magicon.VARROCK_TELEPORT,
			SpellIcons.of(TeleportCatalog.find("varrock_teleport_grand_exchange")));
	}

	@Test
	public void nearestFirstWithinReach()
	{
		PatchLocation catherby = PatchCatalog.find("herb_catherby");
		List<Teleport> near = TeleportCatalog.near(catherby.getLocation());
		assertFalse(near.isEmpty());
		int last = 0;
		for (Teleport teleport : near)
		{
			int distance = TeleportCatalog.distance(teleport, catherby.getLocation());
			assertTrue(distance >= last && distance <= TeleportCatalog.REACH);
			last = distance;
		}
	}

	@Test
	public void camelotReachesTheCatherbyFruitTree()
	{
		PatchLocation fruitTree = PatchCatalog.find("fruit_tree_catherby");
		assertTrue(TeleportCatalog.near(fruitTree.getLocation())
			.contains(TeleportCatalog.find("camelot_teleport")));
	}

	@Test
	public void aTeleportLandingUpstairsStillCounts()
	{
		PatchLocation fossil = PatchCatalog.find("hardwood_tree_fossil_island_east");
		assertTrue(TeleportCatalog.near(fossil.getLocation())
			.contains(TeleportCatalog.find("digsite_pendant_fossil_island")));
	}

	@Test
	public void namesForRowsAndForTheRun()
	{
		assertEquals("Skills necklace", TeleportCatalog.find("skills_necklace_farming_guild").shortName());
		assertEquals("Skills necklace to Farming Guild",
			TeleportCatalog.find("skills_necklace_farming_guild").spokenName());
		assertEquals("Fairy ring CIR", TeleportCatalog.find("fairy_ring_cir_south_of_mount_karuulm").shortName());
		assertEquals("Camelot tablet", TeleportCatalog.find("camelot_tablet").spokenName());
		assertEquals("Spirit tree to Farming Guild",
			TeleportCatalog.find("spirit_tree_farming_guild_planted").spokenName());
	}
}
