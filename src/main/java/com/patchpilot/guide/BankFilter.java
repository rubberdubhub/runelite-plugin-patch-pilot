package com.patchpilot.guide;

import com.patchpilot.PatchPilotConfig;
import com.patchpilot.data.Axe;
import com.patchpilot.data.Tool;
import com.patchpilot.data.Versions;
import com.patchpilot.plan.LoadoutItem;
import com.patchpilot.plan.Leg;
import com.patchpilot.setup.RunProgress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.IntPredicate;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.ItemContainer;
import net.runelite.api.ScriptID;
import net.runelite.api.Skill;
import net.runelite.api.events.ScriptPostFired;
import net.runelite.api.events.WidgetClosed;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.SoundEffectID;
import net.runelite.api.gameval.SpriteID;
import net.runelite.api.widgets.JavaScriptCallback;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.banktags.BankTagsService;
import net.runelite.client.plugins.banktags.TagManager;
import net.runelite.client.plugins.banktags.tabs.Layout;
import net.runelite.client.plugins.banktags.tabs.LayoutManager;

@Singleton
public class BankFilter
{
	private static final String TAG = "patch pilot";
	private static final String PLUGINS_GROUP = "runelite";
	private static final String BANK_TAGS_PLUGIN = "banktagsplugin";
	private static final int BUTTON_X = 380;
	private static final int BUTTON_Y = 5;
	private static final int BUTTON_SIZE = 25;
	private static final int ICON_INSET = 3;
	private static final String NAME = "<col=ff9040>Patch Pilot</col>";

	@Inject
	private Client client;
	@Inject
	private ClientThread clientThread;
	@Inject
	private TagManager tagManager;
	@Inject
	private BankTagsService bankTags;
	@Inject
	private LayoutManager layoutManager;
	@Inject
	private PatchPilotConfig config;
	@Inject
	private ConfigManager configManager;

	@Nullable
	private volatile RunGuide guide;
	private volatile Set<Integer> items = Collections.emptySet();
	private final Runnable guideListener = this::guideChanged;
	@Nullable
	private String seenStep;
	@Nullable
	private Widget button;
	@Nullable
	private Widget icon;

	public void start(RunGuide runGuide)
	{
		guide = runGuide;
		tagManager.registerTag(TAG, id -> items.contains(id));
		runGuide.onChange(guideListener);
	}

	public void stop()
	{
		RunGuide was = guide;
		guide = null;
		if (was != null)
		{
			was.removeListener(guideListener);
		}
		clientThread.invoke(() ->
		{
			hide();
			removeButton();
			tagManager.unregisterTag(TAG);
		});
	}

	@Subscribe
	public void onWidgetLoaded(WidgetLoaded event)
	{
		if (event.getGroupId() != InterfaceID.BANKMAIN || !bankTagsOn())
		{
			return;
		}
		clientThread.invokeLater(() ->
		{
			seenStep = step();
			if (loadout() != null && config.filterBank())
			{
				show();
			}
			else if (filtered())
			{
				hide();
			}
			updateButton();
		});
	}

	@Subscribe
	public void onWidgetClosed(WidgetClosed event)
	{
		if (event.getGroupId() == InterfaceID.BANKMAIN)
		{
			button = null;
			icon = null;
		}
	}

	@Subscribe
	public void onScriptPostFired(ScriptPostFired event)
	{
		if (event.getScriptId() == ScriptID.BANKMAIN_FINISHBUILDING && bankTagsOn())
		{
			updateButton();
		}
	}

	private void guideChanged()
	{
		clientThread.invokeLater(() ->
		{
			String step = step();
			if (Objects.equals(step, seenStep) || !bankOpen() || !bankTagsOn())
			{
				seenStep = step;
				return;
			}
			seenStep = step;
			if (step == null)
			{
				hide();
			}
			else if (loadout() != null && config.filterBank())
			{
				show();
			}
			updateButton();
		});
	}

	private void toggle()
	{
		if (filtered())
		{
			hide();
		}
		else
		{
			show();
		}
		client.playSoundEffect(SoundEffectID.INTERFACE_SELECT1);
		updateButton();
	}

	private void show()
	{
		Leg leg = loadout();
		if (leg == null)
		{
			return;
		}
		ItemContainer bank = client.getItemContainer(InventoryID.BANK);
		List<Integer> layout = layout(leg.getLoadout(), id -> bank != null && bank.count(id) > 0,
			client.getRealSkillLevel(Skill.WOODCUTTING));
		items = Collections.unmodifiableSet(new LinkedHashSet<>(layout));
		int[] slots = new int[layout.size()];
		for (int i = 0; i < slots.length; i++)
		{
			slots[i] = layout.get(i);
		}
		layoutManager.saveLayout(new Layout(TAG, slots));
		bankTags.closeBankTag();
		bankTags.openBankTag(TAG, 0);
	}

	private void hide()
	{
		if (bankTagsOn() && filtered())
		{
			bankTags.closeBankTag();
		}
		layoutManager.removeLayout(TAG);
	}

	private boolean filtered()
	{
		return TAG.equals(bankTags.getActiveTag());
	}

	private void updateButton()
	{
		Widget universe = client.getWidget(InterfaceID.Bankmain.UNIVERSE);
		if (universe == null)
		{
			return;
		}
		boolean wanted = loadout() != null || filtered();
		if (wanted)
		{
			addButton(universe);
		}
		if (button == null || icon == null)
		{
			return;
		}
		button.setHidden(!wanted);
		icon.setHidden(!wanted);
		style();
	}

	private void addButton(Widget universe)
	{
		Widget[] children = universe.getDynamicChildren();
		if (button != null && children != null && Arrays.asList(children).contains(button))
		{
			return;
		}
		button = universe.createChild(-1, WidgetType.GRAPHIC);
		icon = universe.createChild(-1, WidgetType.GRAPHIC);
		place(button, 0);
		place(icon, ICON_INSET);
		icon.setSpriteId(SpriteID.Staticons2.FARMING);
		button.setName(NAME);
		button.setHasListener(true);
		button.setNoClickThrough(true);
		button.setOnMouseOverListener((JavaScriptCallback) ev ->
			button.setSpriteId(SpriteID.Miscgraphics3.UNKNOWN_BUTTON_SQUARE_SMALL_SELECTED));
		button.setOnMouseLeaveListener((JavaScriptCallback) ev -> style());
		button.setOnOpListener((JavaScriptCallback) ev -> toggle());
		style();
		button.revalidate();
		icon.revalidate();
	}

	private static void place(Widget widget, int inset)
	{
		widget.setOriginalX(BUTTON_X + inset);
		widget.setOriginalY(BUTTON_Y + inset);
		widget.setOriginalWidth(BUTTON_SIZE - 2 * inset);
		widget.setOriginalHeight(BUTTON_SIZE - 2 * inset);
	}

	private void style()
	{
		if (button == null)
		{
			return;
		}
		boolean loadoutShowing = filtered();
		button.setSpriteId(loadoutShowing ? SpriteID.Miscgraphics3.UNKNOWN_BUTTON_SQUARE_SMALL_SELECTED
			: SpriteID.Miscgraphics3.UNKNOWN_BUTTON_SQUARE_SMALL);
		button.setAction(0, loadoutShowing ? "Show the whole bank" : "Show the run's loadout");
	}

	private void removeButton()
	{
		Widget universe = client.getWidget(InterfaceID.Bankmain.UNIVERSE);
		if (button != null)
		{
			button.setHidden(true);
		}
		if (icon != null)
		{
			icon.setHidden(true);
		}
		if (universe != null)
		{
			universe.revalidate();
		}
		button = null;
		icon = null;
	}

	static List<Integer> layout(List<LoadoutItem> loadout, IntPredicate inBank, int woodcutting)
	{
		Set<Integer> ids = new LinkedHashSet<>();
		for (LoadoutItem item : loadout)
		{
			ids.add(bankId(item, inBank, woodcutting));
		}
		return new ArrayList<>(ids);
	}

	private static int bankId(LoadoutItem item, IntPredicate inBank, int woodcutting)
	{
		if (item.getItemId() == Tool.AXE.getItemId())
		{
			int axe = Axe.best(inBank, woodcutting);
			return axe > 0 ? axe : item.getItemId();
		}
		List<Integer> candidates = new ArrayList<>();
		if (!item.isNoted())
		{
			candidates.add(item.getItemId());
		}
		candidates.addAll(item.getAlsoCounts());
		int best = -1;
		for (int candidate : candidates)
		{
			if (inBank.test(candidate) && (best < 0 || Versions.better(candidate, best, item.getUses())))
			{
				best = candidate;
			}
		}
		if (best > 0)
		{
			return best;
		}
		return candidates.isEmpty() ? item.getItemId() : candidates.get(0);
	}

	@Nullable
	private Leg loadout()
	{
		RunGuide current = guide;
		RunProgress progress = current == null ? null : current.progress();
		return progress == null ? null : current.loadoutFor(progress.getStop());
	}

	@Nullable
	private String step()
	{
		RunGuide current = guide;
		RunProgress progress = current == null ? null : current.progress();
		return progress == null ? null : progress.getRunId() + ":" + progress.getStop();
	}

	private boolean bankOpen()
	{
		return client.getWidget(InterfaceID.Bankmain.UNIVERSE) != null;
	}

	private boolean bankTagsOn()
	{
		return !"false".equals(configManager.getConfiguration(PLUGINS_GROUP, BANK_TAGS_PLUGIN));
	}
}
