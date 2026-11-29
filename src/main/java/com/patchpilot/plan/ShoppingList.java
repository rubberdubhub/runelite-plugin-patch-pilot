package com.patchpilot.plan;

import com.patchpilot.data.Compost;
import com.patchpilot.data.Crop;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.data.PatchType;
import com.patchpilot.data.Payment;
import com.patchpilot.data.Teleport;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.setup.RunProfile;
import com.patchpilot.setup.RunStop;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

public final class ShoppingList
{
	@Getter
	@RequiredArgsConstructor
	public enum Group
	{
		PLANT("To plant"),
		PAYMENTS("Payments"),
		OTHER("Other");

		private final String displayName;
	}

	private final Map<Group, Map<Integer, LoadoutItem>> items = new EnumMap<>(Group.class);
	@Getter
	private final Set<PatchType> missingCrops = EnumSet.noneOf(PatchType.class);

	private ShoppingList()
	{
		for (Group group : Group.values())
		{
			items.put(group, new LinkedHashMap<>());
		}
	}

	public static ShoppingList of(RunProfile run, CropSetup setup, Function<PatchLocation, LoadoutPlanner.Visit> visits)
	{
		ShoppingList list = new ShoppingList();
		List<RunStop> stops = run.getStops();
		for (RunStop stop : stops)
		{
			if (stop.patch() != null)
			{
				list.addPatch(stop.patch(), setup, visits.apply(stop.patch()));
			}
		}
		for (int i = 0; i < stops.size(); i++)
		{
			if (!isSkipped(stops, i, visits))
			{
				list.addTeleport(stops.get(i).teleport());
			}
		}
		return list;
	}

	private static boolean isSkipped(List<RunStop> stops, int index,
		Function<PatchLocation, LoadoutPlanner.Visit> visits)
	{
		if (stops.get(index).patch() != null)
		{
			return visits.apply(stops.get(index).patch()) == LoadoutPlanner.Visit.SKIP;
		}
		boolean patches = false;
		for (int i = index + 1; i < stops.size() && !stops.get(i).isBank(); i++)
		{
			if (stops.get(i).patch() != null)
			{
				if (visits.apply(stops.get(i).patch()) != LoadoutPlanner.Visit.SKIP)
				{
					return false;
				}
				patches = true;
			}
		}
		return patches;
	}

	public List<LoadoutItem> items(Group group)
	{
		return Collections.unmodifiableList(new ArrayList<>(items.get(group).values()));
	}

	public boolean isEmpty()
	{
		return items.values().stream().allMatch(Map::isEmpty);
	}

	public static int have(LoadoutItem item, Map<Integer, Integer> stock, Map<Integer, Integer> held)
	{
		for (int supplier : item.getSuppliedBy())
		{
			if (held.getOrDefault(supplier, 0) > 0)
			{
				return item.getQuantity();
			}
		}
		int count = stock.getOrDefault(item.getItemId(), 0);
		for (int other : item.getAlsoCounts())
		{
			count += stock.getOrDefault(other, 0);
		}
		return count;
	}

	private void addPatch(PatchLocation patch, CropSetup setup, LoadoutPlanner.Visit visit)
	{
		if (visit == LoadoutPlanner.Visit.SKIP)
		{
			return;
		}
		PatchType type = patch.getType();
		Crop crop = setup.crop(type);
		if (crop == null)
		{
			missingCrops.add(type);
			return;
		}
		if (visit == LoadoutPlanner.Visit.FULL)
		{
			addPlanting(type, crop, setup);
		}
		if (setup.protects(type))
		{
			Payment payment = crop.getPayment();
			add(Group.PAYMENTS, payment.getItemId(), payment.getItemName(), payment.getQuantity(),
				Collections.emptySet(), Collections.emptySet());
		}
	}

	private void addPlanting(PatchType type, Crop crop, CropSetup setup)
	{
		add(Group.PLANT, crop.getItemId(), crop.getItemName(), LoadoutPlanner.planted(type), Collections.emptySet(),
			Collections.emptySet());
		Compost compost = setup.compost();
		if (setup.composts(type) && !compost.isReusable())
		{
			add(Group.OTHER, compost.getItemId(), compost.getDisplayName(), 1, Collections.emptySet(),
				Collections.emptySet());
		}
	}

	private void addTeleport(@Nullable Teleport teleport)
	{
		if (teleport == null || teleport.getKind() != Teleport.Kind.TABLET && teleport.getKind() != Teleport.Kind.SPELL)
		{
			return;
		}
		for (Teleport.Need need : teleport.getNeeds())
		{
			add(Group.OTHER, need.getItemId(), need.getName(), need.getQuantity(), need.getAlsoCounts(),
				need.getSuppliedBy());
		}
	}

	private void add(Group group, int itemId, String name, int quantity, Set<Integer> alsoCounts, Set<Integer> suppliedBy)
	{
		LoadoutItem had = items.get(group).get(itemId);
		int total = quantity + (had == null ? 0 : had.getQuantity());
		items.get(group).put(itemId, new LoadoutItem(itemId, name, total, true, false, alsoCounts, suppliedBy,
			LoadoutItem.Place.INVENTORY, 0));
	}
}
