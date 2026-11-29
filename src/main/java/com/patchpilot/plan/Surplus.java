package com.patchpilot.plan;

import com.patchpilot.data.Versions;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.Value;

public final class Surplus
{
	@Value
	public static class Stack
	{
		int slot;
		int itemId;
		int quantity;
	}

	private Surplus()
	{
	}

	public static Set<Integer> slots(List<LoadoutItem> loadout, Map<Integer, Integer> held, List<Stack> inventory)
	{
		Set<Integer> slots = new HashSet<>();
		for (Stack stack : inventory)
		{
			slots.add(stack.getSlot());
		}
		for (LoadoutItem item : loadout)
		{
			for (Stack stack : needed(item, held, inventory))
			{
				slots.remove(stack.getSlot());
			}
		}
		return slots;
	}

	private static List<Stack> needed(LoadoutItem item, Map<Integer, Integer> held, List<Stack> inventory)
	{
		List<Stack> needed = new ArrayList<>();
		List<Stack> matching = new ArrayList<>();
		int elsewhere = held.getOrDefault(item.getItemId(), 0);
		for (int other : item.getAlsoCounts())
		{
			elsewhere += held.getOrDefault(other, 0);
		}
		for (Stack stack : inventory)
		{
			if (item.getSuppliedBy().contains(stack.getItemId()))
			{
				needed.add(stack);
			}
			if (stack.getItemId() == item.getItemId() || item.getAlsoCounts().contains(stack.getItemId()))
			{
				matching.add(stack);
				elsewhere -= stack.getQuantity();
			}
		}
		int wanted = item.getQuantity() - Math.max(0, elsewhere);
		while (wanted > 0 && !matching.isEmpty())
		{
			Stack best = matching.get(0);
			for (Stack stack : matching)
			{
				if (better(item, stack, best))
				{
					best = stack;
				}
			}
			matching.remove(best);
			needed.add(best);
			wanted -= best.getQuantity();
		}
		return needed;
	}

	private static boolean better(LoadoutItem item, Stack stack, Stack than)
	{
		boolean better = Versions.better(stack.getItemId(), than.getItemId(), item.getUses());
		if (better || Versions.better(than.getItemId(), stack.getItemId(), item.getUses()))
		{
			return better;
		}
		return stack.getItemId() == item.getItemId() && than.getItemId() != item.getItemId();
	}
}
