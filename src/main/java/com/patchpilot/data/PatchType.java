package com.patchpilot.data;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PatchType
{
	HERB("Herb", 1, HarvestRule.ALWAYS, null, 0),
	ALLOTMENT("Allotment", 3, HarvestRule.ALWAYS, null, 0),
	FLOWER("Flower", 1, HarvestRule.ALWAYS, null, 0),
	TREE("Tree", 0, HarvestRule.NONE, null, 200),
	FRUIT_TREE("Fruit tree", 0, HarvestRule.OPTIONAL, "Pick the fruit", 200),
	HARDWOOD_TREE("Hardwood tree", 0, HarvestRule.NONE, null, 200),
	CALQUAT("Calquat", 0, HarvestRule.ALWAYS, null, 200),
	CELASTRUS("Celastrus", 0, HarvestRule.OPTIONAL, "Harvest the bark", 0),
	REDWOOD("Redwood", 0, HarvestRule.NONE, null, 2000);

	private final String displayName;
	private final int seeds;
	private final HarvestRule harvestRule;
	private final String harvestLabel;
	private final int removalFee;

	public boolean isTree()
	{
		return seeds == 0;
	}

	public enum HarvestRule
	{
		ALWAYS,
		OPTIONAL,
		NONE
	}
}
