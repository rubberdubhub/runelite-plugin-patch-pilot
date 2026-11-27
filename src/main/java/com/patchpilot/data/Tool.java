package com.patchpilot.data;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import net.runelite.api.gameval.ItemID;

@Getter
public enum Tool
{
	SPADE("Spade", ItemID.SPADE),
	RAKE("Rake", ItemID.RAKE),
	SEED_DIBBER("Seed dibber", ItemID.DIBBER),
	AXE("Axe", ItemID.RUNE_AXE, Axe.itemIds()),
	RUNE_POUCH("Rune pouch", ItemID.BH_RUNE_POUCH, ItemID.BH_RUNE_POUCH_TROUVER, ItemID.DIVINE_RUNE_POUCH,
		ItemID.DIVINE_RUNE_POUCH_TROUVER);

	private final String displayName;
	private final int itemId;
	private final Set<Integer> alternatives;

	Tool(String displayName, int itemId, int... alternatives)
	{
		this.displayName = displayName;
		this.itemId = itemId;
		Set<Integer> others = new HashSet<>();
		for (int other : alternatives)
		{
			if (other != itemId)
			{
				others.add(other);
			}
		}
		this.alternatives = Collections.unmodifiableSet(others);
	}
}
