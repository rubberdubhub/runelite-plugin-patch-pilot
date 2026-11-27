package com.patchpilot.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

public class BankCatalogTest
{
	@Test
	public void loadsEveryBank()
	{
		assertEquals(91, BankCatalog.all().size());
	}

	@Test
	public void keysAndNamesAreUnique()
	{
		Set<String> keys = new HashSet<>();
		Set<String> names = new HashSet<>();
		for (Bank bank : BankCatalog.all())
		{
			assertTrue("duplicate key " + bank.getKey(), keys.add(bank.getKey()));
			assertTrue("duplicate name " + bank.getName(), names.add(bank.getName()));
		}
	}

	@Test
	public void isAlphabetical()
	{
		String previous = "";
		for (Bank bank : BankCatalog.all())
		{
			assertTrue(bank.getName() + " is out of order",
				bank.getName().compareToIgnoreCase(previous) > 0);
			previous = bank.getName();
		}
	}

	@Test
	public void findsCommonFarmRunBanks()
	{
		Bank seers = BankCatalog.find("seers_village");
		assertNotNull(seers);
		assertEquals("Seers' Village", seers.getName());
		assertNull(seers.getQuest());
		assertNotNull(BankCatalog.find("catherby"));
		assertNotNull(BankCatalog.find("farming_guild_south"));
		assertEquals("Seers' Village bank", seers.getLabel());
		Bank north = BankCatalog.find("farming_guild_north");
		assertEquals("Farming Guild (north)", north.getName());
		assertEquals("Farming Guild bank (north)", north.getLabel());
		assertEquals("Ghosts Ahoy", BankCatalog.find("port_phasmatys").getQuest());
		assertNull(BankCatalog.find("nowhere"));
	}

	@Test
	public void readsALine()
	{
		Bank bank = BankCatalog.parse("draynor_village\tDraynor Village\t3092\t3243\t0\t");
		assertEquals("Draynor Village", bank.getName());
		assertEquals(3092, bank.getLocation().getX());
		assertNull(bank.getQuest());
	}
}
