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
	AXE("Axe", ItemID.RUNE_AXE, ItemID.BRONZE_AXE, ItemID.IRON_AXE, ItemID.STEEL_AXE, ItemID.BLACK_AXE,
		ItemID.MITHRIL_AXE, ItemID.ADAMANT_AXE, ItemID.DRAGON_AXE, ItemID.INFERNAL_AXE, ItemID.INFERNAL_AXE_EMPTY,
		ItemID._3A_AXE, ItemID.CRYSTAL_AXE, ItemID.CRYSTAL_AXE_INACTIVE, ItemID.TRAILBLAZER_AXE,
		ItemID.LEAGUE_TRAILBLAZER_AXE, ItemID.TRAILBLAZER_AXE_EMPTY, ItemID.TRAILBLAZER_AXE_NO_INFERNAL,
		ItemID.TRAIL_GILDED_AXE, ItemID.TRAILBLAZER_RELOADED_AXE, ItemID.TRAILBLAZER_RELOADED_AXE_EMPTY,
		ItemID.TRAILBLAZER_RELOADED_AXE_NO_INFERNAL,
		ItemID.BRONZE_AXE_2H, ItemID.IRON_AXE_2H, ItemID.STEEL_AXE_2H, ItemID.BLACK_AXE_2H, ItemID.MITHRIL_AXE_2H,
		ItemID.ADAMANT_AXE_2H, ItemID.RUNE_AXE_2H, ItemID.DRAGON_AXE_2H, ItemID.CRYSTAL_AXE_2H,
		ItemID.CRYSTAL_AXE_2H_INACTIVE, ItemID._3A_AXE_2H),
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
			others.add(other);
		}
		this.alternatives = Collections.unmodifiableSet(others);
	}
}
