package com.patchpilot.guide;

import com.patchpilot.PatchPilotConfig;
import com.patchpilot.plan.Leg;
import com.patchpilot.plan.LoadoutCheck;
import com.patchpilot.plan.Surplus;
import com.patchpilot.setup.RunProgress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Skill;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;

@Singleton
public class BankHelper
{
	@Inject
	private Client client;
	@Inject
	private PatchPilotConfig config;

	@Nullable
	private volatile RunGuide guide;
	private volatile boolean stale = true;
	private Set<Integer> toWithdraw = Collections.emptySet();
	private Set<Integer> toDeposit = Collections.emptySet();
	private final Runnable guideListener = () -> stale = true;

	public void start(RunGuide runGuide)
	{
		guide = runGuide;
		stale = true;
		runGuide.onChange(guideListener);
	}

	public void stop()
	{
		RunGuide was = guide;
		guide = null;
		stale = true;
		if (was != null)
		{
			was.removeListener(guideListener);
		}
	}

	boolean shouldWithdraw(int itemId)
	{
		update();
		return toWithdraw.contains(itemId);
	}

	boolean shouldDeposit(int slot)
	{
		update();
		return toDeposit.contains(slot);
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		int container = event.getContainerId();
		if (container == InventoryID.INV || container == InventoryID.WORN || container == InventoryID.BANK)
		{
			stale = true;
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (PatchPilotConfig.GROUP.equals(event.getGroup()))
		{
			stale = true;
		}
	}

	private void update()
	{
		if (!stale)
		{
			return;
		}
		stale = false;
		toWithdraw = Collections.emptySet();
		toDeposit = Collections.emptySet();
		RunGuide current = guide;
		RunProgress progress = current == null ? null : current.progress();
		Leg leg = progress == null || !config.highlightBankItems() ? null : current.loadoutFor(progress.getStop());
		if (leg == null)
		{
			return;
		}
		ItemContainer bank = client.getItemContainer(InventoryID.BANK);
		Set<Integer> wanted = new HashSet<>(BankFilter.layout(
			LoadoutCheck.missing(leg.getLoadout(), current.heldForLoadout()),
			id -> bank != null && bank.count(id) > 0, client.getRealSkillLevel(Skill.WOODCUTTING)));
		wanted.removeIf(id -> bank == null || bank.count(id) == 0);
		toWithdraw = wanted;
		toDeposit = Surplus.slots(leg.getLoadout(), current.held(), inventory());
	}

	private List<Surplus.Stack> inventory()
	{
		List<Surplus.Stack> stacks = new ArrayList<>();
		ItemContainer container = client.getItemContainer(InventoryID.INV);
		Item[] items = container == null ? new Item[0] : container.getItems();
		for (int slot = 0; slot < items.length; slot++)
		{
			if (items[slot].getId() > 0 && items[slot].getQuantity() > 0)
			{
				stacks.add(new Surplus.Stack(slot, items[slot].getId(), items[slot].getQuantity()));
			}
		}
		return stacks;
	}
}
