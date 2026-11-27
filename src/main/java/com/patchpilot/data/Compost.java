package com.patchpilot.data;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.ItemID;

@Getter
@RequiredArgsConstructor
public enum Compost
{
	NONE("None", 0, -1, false),
	COMPOST("Compost", 1, ItemID.BUCKET_COMPOST, false),
	SUPERCOMPOST("Supercompost", 2, ItemID.BUCKET_SUPERCOMPOST, false),
	ULTRACOMPOST("Ultracompost", 3, ItemID.BUCKET_ULTRACOMPOST, false),
	BOTTOMLESS("Bottomless bucket", 3, ItemID.BOTTOMLESS_COMPOST_BUCKET_FILLED, true);

	private final String displayName;
	private final int extraLives;
	private final int itemId;
	private final boolean reusable;
}
