package com.patchpilot.data;

import lombok.Value;

@Value
public class Payment
{
	String itemName;
	int itemId;
	int notedItemId;
	int quantity;

	@Override
	public String toString()
	{
		return quantity + " × " + itemName;
	}
}
