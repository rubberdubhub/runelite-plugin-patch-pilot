package com.patchpilot.setup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;

public class SavedRuns
{
	private int version = 1;
	private List<RunProfile> runs = new ArrayList<>();

	public int getVersion()
	{
		return version;
	}

	public List<RunProfile> getRuns()
	{
		return Collections.unmodifiableList(runs());
	}

	@Nullable
	public RunProfile find(String id)
	{
		for (RunProfile run : runs())
		{
			if (run.getId().equals(id))
			{
				return run;
			}
		}
		return null;
	}

	public RunProfile create(String name)
	{
		RunProfile run = new RunProfile(uniqueName(name, null));
		runs().add(run);
		return run;
	}

	public RunProfile duplicate(RunProfile original)
	{
		RunProfile copy = original.copy(uniqueName(original.getName() + " copy", null));
		int at = runs().indexOf(original);
		runs().add(at < 0 ? runs().size() : at + 1, copy);
		return copy;
	}

	public void delete(String id)
	{
		runs().removeIf(run -> run.getId().equals(id));
	}

	public void rename(RunProfile run, String name)
	{
		String trimmed = name == null ? "" : name.trim();
		if (trimmed.isEmpty() || trimmed.equals(run.getName()))
		{
			return;
		}
		run.setName(uniqueName(trimmed, run));
	}

	String uniqueName(String name, @Nullable RunProfile ignore)
	{
		if (!taken(name, ignore))
		{
			return name;
		}
		for (int n = 2; ; n++)
		{
			String numbered = name + " " + n;
			if (!taken(numbered, ignore))
			{
				return numbered;
			}
		}
	}

	private boolean taken(String name, @Nullable RunProfile ignore)
	{
		for (RunProfile run : runs())
		{
			if (run != ignore && run.getName().equalsIgnoreCase(name))
			{
				return true;
			}
		}
		return false;
	}

	private List<RunProfile> runs()
	{
		if (runs == null)
		{
			runs = new ArrayList<>();
		}
		return runs;
	}
}
