package com.patchpilot.data;

import javax.annotation.Nullable;
import lombok.Value;

@Value
public class Crop
{
	String key;
	PatchType patchType;
	String name;
	String itemName;
	int itemId;
	int produceItemId;
	int harvestItemId;
	int level;
	@Nullable
	Payment payment;
	double plantXp;
	double checkXp;
	double harvestXp;

	@Override
	public String toString()
	{
		return name;
	}
}
