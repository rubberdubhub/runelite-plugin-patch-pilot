package com.patchpilot.setup;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.patchpilot.PatchPilotConfig;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.config.ConfigManager;

@Slf4j
@Singleton
public class SetupStore
{
	static final String CROP_SETUP_KEY = "cropSetup";
	static final String RUNS_KEY = "runs";
	static final String PROGRESS_KEY = "progress";
	public static final String FACTS_KEY = "facts";
	static final String CLOSED_STATUS_KEY = "statusClosed";
	static final String FOLDED_SHOPPING_KEY = "shoppingFolded";
	static final String UNREADABLE_SUFFIX = "Unreadable";

	private final ConfigManager configManager;
	private final Gson gson;

	@Inject
	SetupStore(ConfigManager configManager, Gson gson)
	{
		this.configManager = configManager;
		this.gson = gson;
	}

	public CropSetup loadCropSetup()
	{
		CropSetup setup = load(CROP_SETUP_KEY, CropSetup.class, CropSetup::new);
		setup.setFacts(loadFacts());
		return setup;
	}

	public void saveCropSetup(CropSetup setup)
	{
		save(CROP_SETUP_KEY, setup);
	}

	public SavedRuns loadRuns()
	{
		return load(RUNS_KEY, SavedRuns.class, SavedRuns::new);
	}

	public void saveRuns(SavedRuns runs)
	{
		save(RUNS_KEY, runs);
	}

	public boolean hasCharacter()
	{
		return configManager.getRSProfileKey() != null;
	}

	@Nullable
	public RunProgress loadProgress()
	{
		if (!hasCharacter())
		{
			return null;
		}
		String json = configManager.getRSProfileConfiguration(PatchPilotConfig.GROUP, PROGRESS_KEY);
		if (json == null || json.isEmpty())
		{
			return null;
		}
		try
		{
			RunProgress progress = gson.fromJson(json, RunProgress.class);
			return progress != null && progress.getRunId() != null ? progress : null;
		}
		catch (JsonParseException e)
		{
			log.warn("Couldn't read the saved run progress; starting without it", e);
			return null;
		}
	}

	public Set<String> loadClosedStatus()
	{
		return loadNames(CLOSED_STATUS_KEY);
	}

	public void saveClosedStatus(Set<String> closed)
	{
		saveNames(CLOSED_STATUS_KEY, closed);
	}

	public Set<String> loadFoldedShopping()
	{
		return loadNames(FOLDED_SHOPPING_KEY);
	}

	public void saveFoldedShopping(Set<String> folded)
	{
		saveNames(FOLDED_SHOPPING_KEY, folded);
	}

	private Set<String> loadNames(String key)
	{
		String saved = configManager.getConfiguration(PatchPilotConfig.GROUP, key);
		Set<String> names = new HashSet<>();
		if (saved != null && !saved.isEmpty())
		{
			names.addAll(Arrays.asList(saved.split(",")));
		}
		return names;
	}

	private void saveNames(String key, Set<String> names)
	{
		configManager.setConfiguration(PatchPilotConfig.GROUP, key, String.join(",", names));
	}

	public PlayerFacts loadFacts()
	{
		String json = hasCharacter() ? configManager.getRSProfileConfiguration(PatchPilotConfig.GROUP, FACTS_KEY) : null;
		if (json == null || json.isEmpty())
		{
			return new PlayerFacts();
		}
		try
		{
			PlayerFacts facts = gson.fromJson(json, PlayerFacts.class);
			return facts != null ? facts : new PlayerFacts();
		}
		catch (JsonParseException e)
		{
			log.warn("Couldn't read what's known about the character; starting afresh", e);
			return new PlayerFacts();
		}
	}

	public void saveFacts(PlayerFacts facts)
	{
		if (hasCharacter())
		{
			configManager.setRSProfileConfiguration(PatchPilotConfig.GROUP, FACTS_KEY, gson.toJson(facts));
		}
	}

	public void saveProgress(@Nullable RunProgress progress)
	{
		if (!hasCharacter())
		{
			return;
		}
		if (progress == null)
		{
			configManager.unsetRSProfileConfiguration(PatchPilotConfig.GROUP, PROGRESS_KEY);
		}
		else
		{
			configManager.setRSProfileConfiguration(PatchPilotConfig.GROUP, PROGRESS_KEY, gson.toJson(progress));
		}
	}

	private <T> T load(String key, Class<T> type, Supplier<T> fresh)
	{
		String json = configManager.getConfiguration(PatchPilotConfig.GROUP, key);
		if (json == null || json.isEmpty())
		{
			return fresh.get();
		}
		try
		{
			T value = gson.fromJson(json, type);
			return value != null ? value : fresh.get();
		}
		catch (JsonParseException e)
		{
			configManager.setConfiguration(PatchPilotConfig.GROUP, key + UNREADABLE_SUFFIX, json);
			log.warn("Couldn't read the saved {}; kept it as {}{} and started afresh",
				key, key, UNREADABLE_SUFFIX, e);
			return fresh.get();
		}
	}

	private void save(String key, Object value)
	{
		configManager.setConfiguration(PatchPilotConfig.GROUP, key, gson.toJson(value));
	}
}
