package com.patchpilot.guide;

import com.patchpilot.data.Tool;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.EnumComposition;
import net.runelite.api.EnumID;
import net.runelite.api.gameval.VarbitID;

@Singleton
class RunePouch
{
	private static final int[] RUNES = {VarbitID.RUNE_POUCH_TYPE_1, VarbitID.RUNE_POUCH_TYPE_2,
		VarbitID.RUNE_POUCH_TYPE_3, VarbitID.RUNE_POUCH_TYPE_4, VarbitID.RUNE_POUCH_TYPE_5, VarbitID.RUNE_POUCH_TYPE_6};
	private static final int[] AMOUNTS = {VarbitID.RUNE_POUCH_QUANTITY_1, VarbitID.RUNE_POUCH_QUANTITY_2,
		VarbitID.RUNE_POUCH_QUANTITY_3, VarbitID.RUNE_POUCH_QUANTITY_4, VarbitID.RUNE_POUCH_QUANTITY_5,
		VarbitID.RUNE_POUCH_QUANTITY_6};

	@Inject
	private Client client;

	static boolean isVarbit(int varbit)
	{
		for (int i = 0; i < RUNES.length; i++)
		{
			if (varbit == RUNES[i] || varbit == AMOUNTS[i])
			{
				return true;
			}
		}
		return false;
	}

	void addRunes(Map<Integer, Integer> items)
	{
		EnumComposition runes = isAmong(items) ? client.getEnum(EnumID.RUNEPOUCH_RUNE) : null;
		if (runes == null)
		{
			return;
		}
		for (int i = 0; i < RUNES.length; i++)
		{
			int rune = client.getVarbitValue(RUNES[i]);
			int amount = client.getVarbitValue(AMOUNTS[i]);
			int itemId = rune > 0 ? runes.getIntValue(rune) : 0;
			if (itemId > 0 && amount > 0)
			{
				items.merge(itemId, amount, Integer::sum);
			}
		}
	}

	private static boolean isAmong(Map<Integer, Integer> items)
	{
		if (items.containsKey(Tool.RUNE_POUCH.getItemId()))
		{
			return true;
		}
		for (int other : Tool.RUNE_POUCH.getAlternatives())
		{
			if (items.containsKey(other))
			{
				return true;
			}
		}
		return false;
	}
}
