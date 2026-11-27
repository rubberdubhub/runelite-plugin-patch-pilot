package com.patchpilot.setup;

import com.patchpilot.data.Bank;
import com.patchpilot.data.BankCatalog;
import com.patchpilot.data.PatchCatalog;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.data.Teleport;
import com.patchpilot.data.TeleportCatalog;
import java.util.Objects;
import javax.annotation.Nullable;
import net.runelite.api.coords.WorldPoint;

public class RunStop
{
	public enum Kind
	{
		PATCH,
		BANK
	}

	private Kind kind;
	private String key;
	@Nullable
	private String teleport;

	RunStop()
	{
	}

	private RunStop(Kind kind, String key)
	{
		this.kind = kind;
		this.key = key;
	}

	public static RunStop patch(String patchKey)
	{
		return new RunStop(Kind.PATCH, patchKey);
	}

	public static RunStop bank(String bankKey)
	{
		return new RunStop(Kind.BANK, bankKey);
	}

	public Kind getKind()
	{
		return kind;
	}

	public String getKey()
	{
		return key;
	}

	@Nullable
	public String getTeleportChoice()
	{
		return teleport;
	}

	public RunStop withTeleport(@Nullable String choice)
	{
		RunStop copy = new RunStop(kind, key);
		copy.teleport = choice;
		return copy;
	}

	@Nullable
	public Teleport teleport()
	{
		return teleport == null ? null : TeleportCatalog.find(teleport);
	}

	@Nullable
	public WorldPoint location()
	{
		PatchLocation patch = patch();
		if (patch != null)
		{
			return patch.getLocation();
		}
		Bank bank = bank();
		return bank == null ? null : bank.getLocation();
	}

	public boolean isPatch()
	{
		return kind == Kind.PATCH;
	}

	public boolean isBank()
	{
		return kind == Kind.BANK;
	}

	@Nullable
	public PatchLocation patch()
	{
		return isPatch() ? PatchCatalog.find(key) : null;
	}

	@Nullable
	public Bank bank()
	{
		return isBank() ? BankCatalog.find(key) : null;
	}

	public boolean isKnown()
	{
		return patch() != null || bank() != null;
	}

	@Override
	public boolean equals(Object other)
	{
		if (!(other instanceof RunStop))
		{
			return false;
		}
		RunStop stop = (RunStop) other;
		return kind == stop.kind && Objects.equals(key, stop.key);
	}

	@Override
	public int hashCode()
	{
		return Objects.hash(kind, key);
	}

	@Override
	public String toString()
	{
		return kind + ":" + key;
	}
}
