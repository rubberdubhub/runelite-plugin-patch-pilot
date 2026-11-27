package com.patchpilot.status;

import lombok.Value;

@Value
public class PatchReading
{
	Plant plant;
	CropState state;
	int stage;
}
