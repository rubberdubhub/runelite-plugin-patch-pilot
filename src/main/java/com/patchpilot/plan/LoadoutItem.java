package com.patchpilot.plan;

import java.util.Set;
import lombok.Value;

@Value
public class LoadoutItem
{
	public enum Place
	{
		INVENTORY,
		WORN,
		RUNE_POUCH
	}

	int itemId;
	String name;
	int quantity;
	boolean stacks;
	boolean noted;
	Set<Integer> alsoCounts;
	Set<Integer> suppliedBy;
	Place place;

	public int slots()
	{
		if (place != Place.INVENTORY)
		{
			return 0;
		}
		return stacks ? 1 : quantity;
	}

	public LoadoutItem withQuantity(int newQuantity)
	{
		return new LoadoutItem(itemId, name, newQuantity, stacks, noted, alsoCounts, suppliedBy, place);
	}
}
