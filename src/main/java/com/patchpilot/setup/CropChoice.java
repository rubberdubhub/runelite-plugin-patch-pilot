package com.patchpilot.setup;

import lombok.Data;

@Data
public class CropChoice
{
	private String crop;
	private boolean protect = true;
	private boolean harvest = true;
	private boolean compost = true;
}
