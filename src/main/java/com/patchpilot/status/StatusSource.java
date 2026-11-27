package com.patchpilot.status;

import com.patchpilot.data.PatchLocation;
import javax.annotation.Nullable;

public interface StatusSource
{
	PatchStatus status(PatchLocation patch);

	boolean hasCharacter();

	@Nullable
	String problem();
}
