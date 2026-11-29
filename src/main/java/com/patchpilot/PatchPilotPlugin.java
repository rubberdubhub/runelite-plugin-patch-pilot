package com.patchpilot;

import com.google.inject.Provides;
import com.patchpilot.guide.BankFilter;
import com.patchpilot.guide.BankHelper;
import com.patchpilot.guide.BankItemsOverlay;
import com.patchpilot.guide.ExchangeHelper;
import com.patchpilot.guide.FactsWatcher;
import com.patchpilot.guide.Gardeners;
import com.patchpilot.guide.GuideOverlay;
import com.patchpilot.guide.Guidance;
import com.patchpilot.guide.MinimapArrowOverlay;
import com.patchpilot.guide.NeededItemsOverlay;
import com.patchpilot.guide.PatchObjects;
import com.patchpilot.guide.ProgressWatcher;
import com.patchpilot.guide.RunGuide;
import com.patchpilot.guide.StatusOverlay;
import com.patchpilot.guide.StockWatcher;
import com.patchpilot.setup.RunProgress;
import com.patchpilot.setup.SetupStore;
import com.patchpilot.status.TimeTrackingStatus;
import com.patchpilot.ui.PatchPilotPanel;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.ProfileChanged;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDependency;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.banktags.BankTagsPlugin;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;

@Slf4j
@PluginDescriptor(
	name = "Patch Pilot",
	description = "Plan your farm runs with a fully customisable list of patches, in any order you choose"
		+ " including bank stops to re-stock along the way for long runs.",
	tags = {"farming", "tree", "run"}
)
@PluginDependency(BankTagsPlugin.class)
public class PatchPilotPlugin extends Plugin
{
	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private SetupStore setupStore;

	@Inject
	private ItemManager itemManager;

	@Inject
	private SpriteManager spriteManager;

	@Inject
	private EventBus eventBus;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private Guidance guidance;

	@Inject
	private GuideOverlay guideOverlay;

	@Inject
	private MinimapArrowOverlay minimapArrowOverlay;

	@Inject
	private NeededItemsOverlay neededItemsOverlay;

	@Inject
	private PatchObjects patchObjects;

	@Inject
	private Gardeners gardeners;

	@Inject
	private StatusOverlay statusOverlay;

	@Inject
	private TimeTrackingStatus timeTrackingStatus;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ProgressWatcher progressWatcher;

	@Inject
	private FactsWatcher factsWatcher;

	@Inject
	private BankFilter bankFilter;

	@Inject
	private BankHelper bankHelper;

	@Inject
	private StockWatcher stockWatcher;

	@Inject
	private ExchangeHelper exchangeHelper;

	@Inject
	private BankItemsOverlay bankItemsOverlay;

	private RunGuide guide;
	private volatile boolean progressUnsaved;
	@Nullable
	private PatchPilotPanel panel;
	@Nullable
	private NavigationButton navigationButton;

	@Override
	protected void startUp()
	{
		guide = new RunGuide(setupStore::loadRuns, setupStore::loadCropSetup, timeTrackingStatus, this::saveProgress);
		guide.restore(setupStore.loadProgress());
		eventBus.register(patchObjects);
		eventBus.register(gardeners);
		clientThread.invoke(patchObjects::scan);
		clientThread.invoke(gardeners::scan);
		guidance.start(guide);
		eventBus.register(guidance);
		progressWatcher.start(guide);
		eventBus.register(progressWatcher);
		clientThread.invoke(progressWatcher::readHeld);
		eventBus.register(factsWatcher);
		clientThread.invoke(factsWatcher::readVarbits);
		eventBus.register(bankFilter);
		bankFilter.start(guide);
		eventBus.register(bankHelper);
		bankHelper.start(guide);
		eventBus.register(stockWatcher);
		stockWatcher.start(guide);
		eventBus.register(exchangeHelper);
		exchangeHelper.start(guide);
		overlayManager.add(guideOverlay);
		overlayManager.add(minimapArrowOverlay);
		overlayManager.add(statusOverlay);
		overlayManager.add(neededItemsOverlay);
		overlayManager.add(bankItemsOverlay);

		RunGuide panelGuide = guide;
		SwingUtilities.invokeLater(() ->
		{
			panel = new PatchPilotPanel(setupStore, panelGuide, timeTrackingStatus, itemManager, spriteManager,
				clientThread);
			navigationButton = NavigationButton.builder()
				.tooltip("Patch Pilot")
				.icon(ImageUtil.loadImageResource(PatchPilotPlugin.class, "icon.png"))
				.priority(6)
				.panel(panel)
				.build();
			clientToolbar.addNavigation(navigationButton);
		});
		log.debug("Patch Pilot started");
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(guideOverlay);
		overlayManager.remove(minimapArrowOverlay);
		overlayManager.remove(statusOverlay);
		overlayManager.remove(neededItemsOverlay);
		overlayManager.remove(bankItemsOverlay);
		eventBus.unregister(guidance);
		guidance.stop();
		eventBus.unregister(progressWatcher);
		progressWatcher.stop();
		eventBus.unregister(factsWatcher);
		eventBus.unregister(bankFilter);
		bankFilter.stop();
		eventBus.unregister(bankHelper);
		bankHelper.stop();
		eventBus.unregister(stockWatcher);
		stockWatcher.stop();
		eventBus.unregister(exchangeHelper);
		exchangeHelper.stop();
		eventBus.unregister(patchObjects);
		patchObjects.clear();
		eventBus.unregister(gardeners);
		gardeners.clear();
		SwingUtilities.invokeLater(() ->
		{
			if (panel != null)
			{
				panel.stop();
			}
			if (navigationButton != null)
			{
				clientToolbar.removeNavigation(navigationButton);
			}
			navigationButton = null;
			panel = null;
		});
		log.debug("Patch Pilot stopped");
	}

	private void saveProgress(@Nullable RunProgress progress)
	{
		if (setupStore.hasCharacter())
		{
			setupStore.saveProgress(progress);
			progressUnsaved = false;
		}
		else
		{
			progressUnsaved = true;
		}
	}

	@Subscribe
	public void onRuneScapeProfileChanged(RuneScapeProfileChanged event)
	{
		RunProgress saved = setupStore.loadProgress();
		if (saved == null && progressUnsaved)
		{
			setupStore.saveProgress(guide.progress());
		}
		else
		{
			guide.restore(saved);
		}
		progressUnsaved = false;
		characterChanged();
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (TimeTrackingStatus.GROUP.equals(event.getGroup()))
		{
			SwingUtilities.invokeLater(() ->
			{
				if (panel != null)
				{
					panel.patchesSeen();
				}
			});
		}
		else if (PatchPilotConfig.GROUP.equals(event.getGroup()) && SetupStore.FACTS_KEY.equals(event.getKey()))
		{
			characterChanged();
		}
	}

	private void characterChanged()
	{
		SwingUtilities.invokeLater(() ->
		{
			if (panel != null)
			{
				panel.characterChanged();
			}
		});
	}

	@Subscribe
	public void onProfileChanged(ProfileChanged event)
	{
		guide.restore(setupStore.loadProgress());
		SwingUtilities.invokeLater(() ->
		{
			if (panel != null)
			{
				panel.reload();
			}
		});
	}

	@Provides
	PatchPilotConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(PatchPilotConfig.class);
	}
}
