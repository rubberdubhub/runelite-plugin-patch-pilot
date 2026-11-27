package com.patchpilot.setup;

import com.patchpilot.data.Gear;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import lombok.Data;
import net.runelite.api.gameval.ItemID;

@Data
public class PlayerFacts
{
	private static final int POUCH_RUNE_KINDS = 3;
	private static final int DIVINE_POUCH_RUNE_KINDS = 4;

	private Set<Integer> owned = new HashSet<>();
	private Set<Integer> withLeprechaun = new HashSet<>();
	private boolean bankSeen;
	private boolean plantsBarehanded;

	public Set<Integer> getOwned()
	{
		return owned != null ? owned : Collections.emptySet();
	}

	public Set<Integer> getWithLeprechaun()
	{
		return withLeprechaun != null ? withLeprechaun : Collections.emptySet();
	}

	public boolean owns(int itemId)
	{
		return getOwned().contains(itemId);
	}

	public boolean owns(Gear gear)
	{
		for (Gear.Piece piece : gear.getPieces())
		{
			if (owns(piece.getItemId()))
			{
				return true;
			}
		}
		return false;
	}

	public boolean ownsRunePouch()
	{
		return owns(ItemID.BH_RUNE_POUCH) || owns(ItemID.DIVINE_RUNE_POUCH);
	}

	public int pouchRuneKinds()
	{
		return owns(ItemID.DIVINE_RUNE_POUCH) ? DIVINE_POUCH_RUNE_KINDS : POUCH_RUNE_KINDS;
	}
}
