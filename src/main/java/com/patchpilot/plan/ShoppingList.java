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

	public static ShoppingList of(RunProfile run, CropSetup setup)
	{
		ShoppingList list = new ShoppingList();
		for (RunStop stop : run.getStops())
		{
			if (stop.patch() != null)
			{
				list.addPatch(stop.patch(), setup);
			}
		}
		for (RunStop stop : run.getStops())
		{
			list.addTeleport(stop.teleport());
		}
		return list;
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

	private void addPatch(PatchLocation patch, CropSetup setup)
	{
		PatchType type = patch.getType();
		Crop crop = setup.crop(type);
		if (crop == null)
		{
			missingCrops.add(type);
			return;
		}
		add(Group.PLANT, crop.getItemId(), crop.getItemName(), LoadoutPlanner.planted(type), Collections.emptySet(),
			Collections.emptySet());
		if (setup.protects(type))
		{
			Payment payment = crop.getPayment();
			add(Group.PAYMENTS, payment.getItemId(), payment.getItemName(), payment.getQuantity(),
				Collections.emptySet(), Collections.emptySet());
		}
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
