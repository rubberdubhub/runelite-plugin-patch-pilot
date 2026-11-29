package com.patchpilot.ui;

import com.patchpilot.data.Crop;
import com.patchpilot.data.CropCatalog;
import com.patchpilot.data.PatchType;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.status.PatchStatus;
import com.patchpilot.status.Plant;
import java.awt.Color;
import java.time.Instant;
import java.util.Locale;
import javax.annotation.Nullable;

final class StatusText
{
	private StatusText()
	{
	}

	static long now()
	{
		return Instant.now().getEpochSecond();
	}

	@Nullable
	static String detail(PatchType type, PatchStatus status, CropSetup setup, long now)
	{
		Plant plant = status.getPlant();
		switch (status.getKind())
		{
			case UNKNOWN:
				return null;
			case GROWING:
				return plant.getDisplayName() + ", ready in " + status.describe(type, setup, now);
			default:
				String state = status.describe(type, setup, now);
				return plant == null ? state : plant.getDisplayName() + ", " + state.toLowerCase(Locale.ROOT);
		}
	}

	static Color colour(PatchStatus status, Color usual)
	{
		switch (status.getKind())
		{
			case READY:
				return Kit.GOOD;
			case DISEASED:
				return Kit.WARN;
			case DEAD:
				return Kit.BAD;
			default:
				return usual;
		}
	}

	static int pictureItemId(PatchType type, Plant plant)
	{
		Crop crop = CropCatalog.find(type, plant.getCropKey());
		return crop != null ? crop.getProduceItemId() : plant.getItemId();
	}
}
