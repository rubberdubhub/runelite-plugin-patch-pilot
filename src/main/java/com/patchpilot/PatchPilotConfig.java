package com.patchpilot;

import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(PatchPilotConfig.GROUP)
public interface PatchPilotConfig extends Config
{
	String GROUP = "patchpilot";

	@ConfigItem(
		keyName = "useShortestPath",
		name = "Use Shortest Path",
		description = "When installed Shortest Path is used to navigate you to your next patch.",
		position = 1
	)
	default boolean useShortestPath()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showPatchStatus",
		name = "Show patch status",
		description = "Show what's growing in each patch and when it will be ready. Requires Time Tracking plugin"
			+ " to be enabled.",
		position = 2
	)
	default boolean showPatchStatus()
	{
		return true;
	}

	@ConfigItem(
		keyName = "filterBank",
		name = "Filter bank during run",
		description = "Opening a bank during a bank stop during a run automatically filters the bank. You can"
			+ " manually toggle with the icon in the top right of the bank interface. Requires 'Bank Tags' plugin"
			+ " to be enabled.",
		position = 4
	)
	default boolean filterBank()
	{
		return false;
	}

	@ConfigItem(
		keyName = "highlightBankItems",
		name = "Highlight bank items",
		description = "At a bank during a run, outline what's left to withdraw and what to deposit.",
		position = 5
	)
	default boolean highlightBankItems()
	{
		return true;
	}

	@ConfigItem(
		keyName = "withdrawColour",
		name = "Withdraw colour",
		description = "The colour of the outline around items in the bank that are left to withdraw.",
		position = 6
	)
	default Color withdrawColour()
	{
		return new Color(0x6EE16E);
	}

	@ConfigItem(
		keyName = "depositColour",
		name = "Deposit colour",
		description = "The colour of the outline around items in your inventory to deposit.",
		position = 7
	)
	default Color depositColour()
	{
		return new Color(0xE61E1E);
	}

	@ConfigItem(
		keyName = "guideColour",
		name = "Guide colour",
		description = "The colour of the arrow on the mini map and the outline around your next patch.",
		position = 3
	)
	default Color guideColour()
	{
		return new Color(0x6EE16E);
	}
}
