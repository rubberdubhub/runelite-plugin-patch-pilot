package com.patchpilot.plan;

import com.patchpilot.data.Bank;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.data.PatchType;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import lombok.Value;

@Value
public class Leg
{
	int stopIndex;
	@Nullable
	Bank bank;
	List<PatchLocation> patches;
	List<LoadoutItem> loadout;
	Set<PatchType> missingCrops;
	double xpBonus;
	boolean farmingCapeWorn;

	Leg withLoadout(List<LoadoutItem> newLoadout)
	{
		return new Leg(stopIndex, bank, patches, newLoadout, missingCrops, xpBonus, farmingCapeWorn);
	}

	public boolean atStart()
	{
		return stopIndex < 0;
	}

	public int slots()
	{
		int slots = 0;
		for (LoadoutItem item : loadout)
		{
			slots += item.slots();
		}
		return slots;
	}

	public boolean fits()
	{
		return slots() <= LoadoutPlanner.INVENTORY_SLOTS;
	}
}
