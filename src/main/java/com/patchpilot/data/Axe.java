package com.patchpilot.data;

import java.util.function.IntPredicate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.runelite.api.gameval.ItemID;

@Getter
@AllArgsConstructor
public enum Axe
{
	CRYSTAL_FELLING(ItemID.CRYSTAL_AXE_2H, 71),
	CRYSTAL(ItemID.CRYSTAL_AXE, 71),
	DRAGON_FELLING(ItemID.DRAGON_AXE_2H, 61),
	THIRD_AGE_FELLING(ItemID._3A_AXE_2H, 61),
	CRYSTAL_FELLING_INACTIVE(ItemID.CRYSTAL_AXE_2H_INACTIVE, 71),
	INFERNAL(ItemID.INFERNAL_AXE, 61),
	TRAILBLAZER_RELOADED(ItemID.TRAILBLAZER_RELOADED_AXE, 61),
	TRAILBLAZER(ItemID.TRAILBLAZER_AXE, 61),
	LEAGUE_TRAILBLAZER(ItemID.LEAGUE_TRAILBLAZER_AXE, 61),
	INFERNAL_UNCHARGED(ItemID.INFERNAL_AXE_EMPTY, 61),
	TRAILBLAZER_RELOADED_UNCHARGED(ItemID.TRAILBLAZER_RELOADED_AXE_EMPTY, 61),
	TRAILBLAZER_UNCHARGED(ItemID.TRAILBLAZER_AXE_EMPTY, 61),
	TRAILBLAZER_RELOADED_PLAIN(ItemID.TRAILBLAZER_RELOADED_AXE_NO_INFERNAL, 61),
	TRAILBLAZER_PLAIN(ItemID.TRAILBLAZER_AXE_NO_INFERNAL, 61),
	THIRD_AGE(ItemID._3A_AXE, 61),
	DRAGON(ItemID.DRAGON_AXE, 61),
	CRYSTAL_INACTIVE(ItemID.CRYSTAL_AXE_INACTIVE, 71),
	RUNE_FELLING(ItemID.RUNE_AXE_2H, 41),
	RUNE(ItemID.RUNE_AXE, 41),
	GILDED(ItemID.TRAIL_GILDED_AXE, 41),
	ADAMANT_FELLING(ItemID.ADAMANT_AXE_2H, 31),
	ADAMANT(ItemID.ADAMANT_AXE, 31),
	MITHRIL_FELLING(ItemID.MITHRIL_AXE_2H, 21),
	MITHRIL(ItemID.MITHRIL_AXE, 21),
	BLACK_FELLING(ItemID.BLACK_AXE_2H, 11),
	BLACK(ItemID.BLACK_AXE, 11),
	STEEL_FELLING(ItemID.STEEL_AXE_2H, 6),
	STEEL(ItemID.STEEL_AXE, 6),
	IRON_FELLING(ItemID.IRON_AXE_2H, 1),
	IRON(ItemID.IRON_AXE, 1),
	BRONZE_FELLING(ItemID.BRONZE_AXE_2H, 1),
	BRONZE(ItemID.BRONZE_AXE, 1);

	private final int itemId;
	private final int woodcuttingLevel;

	public static int[] itemIds()
	{
		Axe[] axes = values();
		int[] ids = new int[axes.length];
		for (int i = 0; i < axes.length; i++)
		{
			ids[i] = axes[i].itemId;
		}
		return ids;
	}

	public static int best(IntPredicate has, int woodcutting)
	{
		for (Axe axe : values())
		{
			if (axe.woodcuttingLevel <= woodcutting && has.test(axe.itemId))
			{
				return axe.itemId;
			}
		}
		return -1;
	}
}
