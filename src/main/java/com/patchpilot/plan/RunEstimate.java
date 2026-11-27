package com.patchpilot.plan;

import com.patchpilot.data.Compost;
import com.patchpilot.data.Crop;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.data.PatchType;
import com.patchpilot.data.Teleport;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.setup.RunProfile;
import com.patchpilot.setup.RunStop;
import java.util.function.IntToLongFunction;
import lombok.Value;
import net.runelite.api.gameval.ItemID;

@Value
public class RunEstimate
{
	double xp;
	long cost;
	long harvestValue;
	int patches;
	boolean pricesMissing;

	public long profit()
	{
		return harvestValue - cost;
	}

	public static RunEstimate of(RunProfile run, CropSetup setup, IntToLongFunction price)
	{
		Prices prices = new Prices(price);
		double xp = 0;
		double value = 0;
		int counted = 0;
		for (Leg leg : LoadoutPlanner.plan(run, setup))
		{
			for (PatchLocation patch : leg.getPatches())
			{
				PatchType type = patch.getType();
				Crop crop = setup.crop(type);
				if (crop == null)
				{
					continue;
				}
				counted++;
				double picked = setup.harvests(type)
					? LoadoutPlanner.expectedHarvest(type, setup, leg.isFarmingCapeWorn()) : 0;
				double harvestXp = type == PatchType.FLOWER ? crop.getHarvestXp() : crop.getHarvestXp() * picked;
				xp += (crop.getPlantXp() + crop.getCheckXp() + harvestXp) * (1 + leg.getXpBonus());

				prices.spend(crop.getItemId(), LoadoutPlanner.planted(type));
				if (setup.protects(type))
				{
					prices.spend(crop.getPayment().getItemId(), crop.getPayment().getQuantity());
				}
				if (setup.composts(type))
				{
					compost(prices, setup.compost());
				}
				prices.spend(ItemID.COINS, type.getRemovalFee());
				if (picked > 0 && crop.getHarvestItemId() > 0)
				{
					value += prices.worth(crop.getHarvestItemId(), picked);
				}
			}
		}
		for (RunStop stop : run.getStops())
		{
			Teleport teleport = stop.teleport();
			if (teleport != null && (teleport.getKind() == Teleport.Kind.TABLET
				|| teleport.getKind() == Teleport.Kind.SPELL))
			{
				for (Teleport.Need need : teleport.getNeeds())
				{
					prices.spend(need.getItemId(), need.getQuantity());
				}
			}
		}
		return new RunEstimate(xp, Math.round(prices.spent), Math.round(value), counted, prices.missing);
	}

	private static void compost(Prices prices, Compost compost)
	{
		if (compost == Compost.BOTTOMLESS)
		{
			prices.spend(ItemID.BUCKET_ULTRACOMPOST, 0.5);
		}
		else if (compost.getItemId() > 0)
		{
			prices.spend(compost.getItemId(), 1);
		}
	}

	private static final class Prices
	{
		private final IntToLongFunction price;
		private double spent;
		private boolean missing;

		Prices(IntToLongFunction price)
		{
			this.price = price;
		}

		void spend(int itemId, double quantity)
		{
			if (quantity > 0)
			{
				spent += worth(itemId, quantity);
			}
		}

		double worth(int itemId, double quantity)
		{
			long each = itemId == ItemID.COINS ? 1 : price.applyAsLong(itemId);
			if (each <= 0)
			{
				missing = true;
			}
			return Math.max(0, each) * quantity;
		}
	}
}
