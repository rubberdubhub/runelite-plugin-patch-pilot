package com.patchpilot.data;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.runelite.api.coords.WorldPoint;

public final class BankCatalog
{
	private static final String FILE = "banks.tsv";
	private static final List<Bank> BANKS = load();

	private BankCatalog()
	{
	}

	public static List<Bank> all()
	{
		return BANKS;
	}

	@Nullable
	public static Bank find(@Nullable String key)
	{
		for (Bank bank : BANKS)
		{
			if (bank.getKey().equals(key))
			{
				return bank;
			}
		}
		return null;
	}

	private static List<Bank> load()
	{
		InputStream in = BankCatalog.class.getResourceAsStream(FILE);
		if (in == null)
		{
			throw new IllegalStateException(FILE + " is missing from the plugin");
		}
		List<Bank> banks = new ArrayList<>();
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)))
		{
			String line;
			while ((line = reader.readLine()) != null)
			{
				if (line.isEmpty() || line.startsWith("#"))
				{
					continue;
				}
				banks.add(parse(line));
			}
		}
		catch (IOException e)
		{
			throw new IllegalStateException("Couldn't read " + FILE, e);
		}
		return Collections.unmodifiableList(banks);
	}

	static Bank parse(String line)
	{
		String[] cells = line.split("\t", -1);
		if (cells.length != 6)
		{
			throw new IllegalArgumentException("Expected 6 columns in " + FILE + ": " + line);
		}
		WorldPoint location = new WorldPoint(
			Integer.parseInt(cells[2]), Integer.parseInt(cells[3]), Integer.parseInt(cells[4]));
		String quest = cells[5].isEmpty() ? null : cells[5];
		return new Bank(cells[0], cells[1], location, quest);
	}
}
