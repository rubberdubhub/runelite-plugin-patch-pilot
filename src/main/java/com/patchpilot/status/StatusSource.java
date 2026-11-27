package com.patchpilot.status;

import com.patchpilot.data.PatchLocation;
import javax.annotation.Nullable;

public interface StatusSource
{
	PatchStatus status(PatchLocation patch);

	boolean isComposted(PatchLocation patch);

	boolean isProtected(PatchLocation patch);

	boolean hasCharacter();

	@Nullable
	String problem();
}
