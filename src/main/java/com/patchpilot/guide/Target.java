package com.patchpilot.guide;

import javax.annotation.Nullable;
import com.patchpilot.data.PatchType;
import lombok.Value;
import net.runelite.api.coords.WorldPoint;

@Value
public class Target
{
	WorldPoint location;
	int objectId;
	String label;
	@Nullable
	PatchType patchType;
	@Nullable
	String patchKey;
	int pictureItemId;
}
