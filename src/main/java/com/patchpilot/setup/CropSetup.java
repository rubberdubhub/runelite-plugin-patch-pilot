package com.patchpilot.setup;

import com.patchpilot.data.Compost;
import com.patchpilot.data.Crop;
import com.patchpilot.data.CropCatalog;
import com.patchpilot.data.Gear;
import com.patchpilot.data.PatchType;
import com.patchpilot.data.Tool;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.Nullable;

public class CropSetup
{
	private static final Compost DEFAULT_COMPOST = Compost.ULTRACOMPOST;

	private Map<String, CropChoice> choices = new LinkedHashMap<>();
	@Nullable
	private Compost compost = DEFAULT_COMPOST;
	private boolean cloakWithStaff = true;
	@Nullable
	private transient PlayerFacts facts;

	public CropChoice choice(PatchType type)
	{
		if (choices == null)
		{
			choices = new LinkedHashMap<>();
		}
		return choices.computeIfAbsent(type.name(), k -> new CropChoice());
	}

	@Nullable
	public Crop crop(PatchType type)
	{
		return CropCatalog.find(type, choice(type).getCrop());
	}

	public boolean protects(PatchType type)
	{
		Crop crop = crop(type);
		return crop != null && crop.getPayment() != null && choice(type).isProtect();
	}

	public boolean harvests(PatchType type)
	{
		switch (type.getHarvestRule())
		{
			case ALWAYS:
				return true;
			case OPTIONAL:
				return choice(type).isHarvest();
			default:
				return false;
		}
	}

	public Compost compost()
	{
		return compost != null ? compost : DEFAULT_COMPOST;
	}

	public void setCompost(Compost compost)
	{
		this.compost = compost;
	}

	public boolean composts(PatchType type)
	{
		if (compost() == Compost.NONE)
		{
			return false;
		}
		if (type == PatchType.HERB || type == PatchType.ALLOTMENT || compostsForBark(type))
		{
			return true;
		}
		return !protects(type);
	}

	public boolean compostsForBark(PatchType type)
	{
		return type == PatchType.CELASTRUS && harvests(type) && choice(type).isCompost();
	}

	public boolean pairsCloakWithStaff()
	{
		return cloakWithStaff;
	}

	public void setCloakWithStaff(boolean cloakWithStaff)
	{
		this.cloakWithStaff = cloakWithStaff;
	}

	public boolean brings(Tool tool)
	{
		switch (tool)
		{
			case RUNE_POUCH:
				return facts().ownsRunePouch();
			case SEED_DIBBER:
				return !facts().isPlantsBarehanded();
			default:
				return true;
		}
	}

	public boolean uses(Gear gear)
	{
		return facts().owns(gear);
	}

	public PlayerFacts facts()
	{
		return facts != null ? facts : new PlayerFacts();
	}

	public void setFacts(@Nullable PlayerFacts facts)
	{
		this.facts = facts;
	}
}
