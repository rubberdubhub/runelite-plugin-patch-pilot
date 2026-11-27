package com.patchpilot.plan;

import com.patchpilot.data.Compost;
import com.patchpilot.data.Crop;
import com.patchpilot.data.CropCatalog;
import com.patchpilot.data.PatchLocation;
import com.patchpilot.data.PatchType;
import com.patchpilot.data.Payment;
import com.patchpilot.data.Tool;
import com.patchpilot.setup.CropSetup;
import com.patchpilot.status.CropState;
import com.patchpilot.status.PatchReading;
import com.patchpilot.status.PatchStatus;
import com.patchpilot.status.Plant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.annotation.Nullable;
import lombok.Value;
import net.runelite.api.gameval.ItemID;

public final class StopTasks
{
	@Value
	public static class Line
	{
		Task task;
		String label;
		boolean done;
	}

	private StopTasks()
	{
	}

	public static List<Line> lines(PatchLocation patch, CropSetup setup, @Nullable PatchReading reading, Set<Task> done)
	{
		PatchType type = patch.getType();
		Set<Task> needed = EnumSet.noneOf(Task.class);
		if (!done.contains(Task.PLANT))
		{
			needed.addAll(beforePlanting(type, setup, reading));
		}
		if (setup.composts(type))
		{
			needed.add(Task.COMPOST);
		}
		needed.add(Task.PLANT);
		if (setup.protects(type))
		{
			needed.add(Task.PROTECT);
		}
		for (Task task : done)
		{
			if (applies(task, type, setup))
			{
				needed.add(task);
			}
		}

		List<Line> lines = new ArrayList<>();
		for (Task task : needed)
		{
			lines.add(new Line(task, label(task, patch, setup, reading), done.contains(task)));
		}
		return lines;
	}

	@Nullable
	public static Task gardenerNext(PatchType type, List<Line> lines)
	{
		boolean planted = false;
		for (Line line : lines)
		{
			planted |= line.getTask() == Task.PLANT && line.isDone();
		}
		for (Line line : lines)
		{
			if (line.isDone())
			{
				continue;
			}
			if (line.getTask() == Task.REMOVE)
			{
				return type.getRemovalFee() > 0 ? Task.REMOVE : null;
			}
			if (line.getTask() == Task.PROTECT)
			{
				return planted ? Task.PROTECT : null;
			}
			if (!planted)
			{
				return null;
			}
		}
		return null;
	}

	public static Set<Integer> itemsNext(PatchType type, CropSetup setup, List<Line> lines)
	{
		for (Line line : lines)
		{
			if (!line.isDone())
			{
				return itemsFor(line.getTask(), type, setup);
			}
		}
		return Collections.emptySet();
	}

	private static Set<Integer> itemsFor(Task task, PatchType type, CropSetup setup)
	{
		Set<Integer> items = new HashSet<>();
		Crop crop = setup.crop(type);
		switch (task)
		{
			case CLEAR:
				items.add(Tool.SPADE.getItemId());
				break;
			case REMOVE:
				if (type.getRemovalFee() > 0)
				{
					items.add(ItemID.COINS);
				}
				else
				{
					if (type == PatchType.CELASTRUS)
					{
						items.add(Tool.AXE.getItemId());
						items.addAll(Tool.AXE.getAlternatives());
					}
					items.add(Tool.SPADE.getItemId());
				}
				break;
			case RAKE:
				items.add(Tool.RAKE.getItemId());
				break;
			case COMPOST:
				Compost compost = setup.compost();
				if (compost.getItemId() > 0)
				{
					items.add(compost.getItemId());
				}
				break;
			case PLANT:
				if (crop != null)
				{
					items.add(crop.getItemId());
				}
				break;
			case PROTECT:
				Payment payment = crop == null ? null : crop.getPayment();
				if (payment != null)
				{
					items.add(payment.getItemId());
					items.add(payment.getNotedItemId());
				}
				break;
			default:
				break;
		}
		return items;
	}

	public static boolean isDone(PatchLocation patch, CropSetup setup, Set<Task> done)
	{
		return done.contains(Task.PLANT) && (done.contains(Task.PROTECT) || !setup.protects(patch.getType()));
	}

	public static boolean notReady(@Nullable PatchStatus status, Set<Task> done)
	{
		return status != null && status.getKind() == PatchStatus.Kind.GROWING && !done.contains(Task.PLANT);
	}

	public static Set<Task> doneBetween(PatchType type, CropSetup setup, @Nullable PatchReading before,
		@Nullable PatchReading after)
	{
		Set<Task> done = EnumSet.noneOf(Task.class);
		if (before == null || after == null || before.equals(after))
		{
			return done;
		}
		boolean wasWeeds = before.getPlant() == Plant.WEEDS;
		boolean isWeeds = after.getPlant() == Plant.WEEDS;
		if (isWeeds && !wasWeeds)
		{
			if (before.getState() == CropState.DEAD || before.getState() == CropState.DISEASED)
			{
				done.add(Task.CLEAR);
			}
			else
			{
				done.add(type.isTree() ? Task.REMOVE : Task.HARVEST);
			}
		}
		else if (isWeeds && wasWeeds && after.getStage() == 0 && before.getStage() > 0)
		{
			done.add(Task.RAKE);
		}
		else if (!isWeeds && after.getState() == CropState.GROWING && after.getStage() == 0)
		{
			done.add(Task.PLANT);
			done.addAll(beforePlanting(type, setup, before));
		}
		else if (!isWeeds && before.getPlant() == after.getPlant())
		{
			if (before.getState() == CropState.GROWING && isFullyGrown(before) && after.getState() == CropState.HARVESTABLE)
			{
				done.add(Task.CHECK);
			}
			if (before.getState() == CropState.HARVESTABLE && after.getState() == CropState.HARVESTABLE
				&& before.getStage() > 0 && after.getStage() == 0)
			{
				done.add(Task.HARVEST);
			}
		}
		return done;
	}

	private static Set<Task> beforePlanting(PatchType type, CropSetup setup, @Nullable PatchReading reading)
	{
		Set<Task> tasks = EnumSet.noneOf(Task.class);
		if (reading == null)
		{
			if (type.isTree())
			{
				tasks.add(Task.CHECK);
			}
			if (setup.harvests(type))
			{
				tasks.add(Task.HARVEST);
			}
			if (type.isTree())
			{
				tasks.add(Task.REMOVE);
			}
			return tasks;
		}
		if (reading.getPlant() == Plant.WEEDS)
		{
			if (reading.getStage() > 0)
			{
				tasks.add(Task.RAKE);
			}
			return tasks;
		}
		switch (reading.getState())
		{
			case DEAD:
			case DISEASED:
				tasks.add(Task.CLEAR);
				return tasks;
			case GROWING:
				if (type.isTree() && isFullyGrown(reading))
				{
					tasks.add(Task.CHECK);
				}
				break;
			default:
				break;
		}
		boolean grown = reading.getState() == CropState.HARVESTABLE || isFullyGrown(reading);
		if (setup.harvests(type) && (!type.isTree() || reading.getState() != CropState.HARVESTABLE
			|| reading.getStage() > 0))
		{
			tasks.add(Task.HARVEST);
		}
		if (type.isTree())
		{
			tasks.add(Task.REMOVE);
		}
		if (!grown)
		{
			tasks.remove(Task.CHECK);
		}
		return tasks;
	}

	private static boolean applies(Task task, PatchType type, CropSetup setup)
	{
		switch (task)
		{
			case CHECK:
			case REMOVE:
				return type.isTree();
			case PROTECT:
				return CropCatalog.protectable(type);
			case HARVEST:
				return !type.isTree() || type.getHarvestRule() != PatchType.HarvestRule.NONE;
			default:
				return true;
		}
	}

	private static boolean isFullyGrown(PatchReading reading)
	{
		return reading.getStage() >= reading.getPlant().getStages() - 1;
	}

	private static String label(Task task, PatchLocation patch, CropSetup setup, @Nullable PatchReading reading)
	{
		PatchType type = patch.getType();
		switch (task)
		{
			case CHECK:
				return "Check the tree's health";
			case HARVEST:
				return harvestLabel(type);
			case CLEAR:
				boolean dead = reading != null && reading.getState() == CropState.DEAD;
				return type.isTree()
					? "Dig up the " + (dead ? "dead" : "diseased") + " tree"
					: "Clear the " + (dead ? "dead" : "diseased") + " " + cropNoun(type);
			case REMOVE:
				if (type.getRemovalFee() > 0)
				{
					return "Pay the gardener to remove the tree";
				}
				return type == PatchType.CELASTRUS ? "Chop the tree down and dig it up" : "Dig up the tree";
			case RAKE:
				return "Rake the weeds";
			case COMPOST:
				return setup.compostsForBark(type) ? "Compost the patch (improves yield)" : "Compost the patch";
			case PLANT:
				Crop crop = setup.crop(type);
				if (crop == null)
				{
					return "Plant it";
				}
				String item = crop.getItemName().toLowerCase(Locale.ROOT);
				return type.getSeeds() > 1 ? "Plant " + type.getSeeds() + " " + item + "s" : "Plant the " + item;
			default:
				return "Pay the gardener to protect it";
		}
	}

	private static String harvestLabel(PatchType type)
	{
		switch (type)
		{
			case HERB:
				return "Pick the herbs";
			case ALLOTMENT:
				return "Harvest the crop";
			case FLOWER:
				return "Pick the flowers";
			case CELASTRUS:
				return "Harvest the bark";
			default:
				return "Pick the fruit";
		}
	}

	private static String cropNoun(PatchType type)
	{
		switch (type)
		{
			case ALLOTMENT:
				return "crop";
			case FLOWER:
				return "flowers";
			default:
				return "herbs";
		}
	}
}
