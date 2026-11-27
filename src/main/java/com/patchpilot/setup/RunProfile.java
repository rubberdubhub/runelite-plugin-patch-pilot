package com.patchpilot.setup;

import com.patchpilot.data.PatchCatalog;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.data.PatchType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;

public class RunProfile
{
	private String id;
	private String name;
	private List<RunStop> stops = new ArrayList<>();

	RunProfile()
	{
	}

	RunProfile(String name)
	{
		this.id = UUID.randomUUID().toString();
		this.name = name;
	}

	public String getId()
	{
		return id;
	}

	public String getName()
	{
		return name;
	}

	public void setName(String name)
	{
		this.name = name;
	}

	public List<RunStop> getStops()
	{
		return Collections.unmodifiableList(stops());
	}

	public void add(RunStop stop)
	{
		stops().add(stop);
	}

	public void remove(int index)
	{
		stops().remove(index);
	}

	public boolean remove(RunStop stop)
	{
		return stops().remove(stop);
	}

	public void setTeleport(int index, @Nullable String choice)
	{
		stops().set(index, stops().get(index).withTeleport(choice));
	}

	public void move(int from, int to)
	{
		RunStop stop = stops().remove(from);
		stops().add(Math.max(0, Math.min(to, stops().size())), stop);
	}

	public boolean contains(RunStop stop)
	{
		return stops().contains(stop);
	}

	public List<PatchLocation> patchesToAdd(PatchType type)
	{
		List<PatchLocation> missing = new ArrayList<>();
		for (PatchLocation patch : PatchCatalog.ofType(type))
		{
			if (!contains(RunStop.patch(patch.getKey())))
			{
				missing.add(patch);
			}
		}
		return missing;
	}

	public int patchCount()
	{
		int count = 0;
		for (RunStop stop : stops())
		{
			if (stop.isPatch())
			{
				count++;
			}
		}
		return count;
	}

	public int bankCount()
	{
		return stops().size() - patchCount();
	}

	RunProfile copy(String newName)
	{
		RunProfile copy = new RunProfile(newName);
		copy.stops.addAll(stops());
		return copy;
	}

	private List<RunStop> stops()
	{
		if (stops == null)
		{
			stops = new ArrayList<>();
		}
		return stops;
	}
}
