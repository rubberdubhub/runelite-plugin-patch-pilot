package com.patchpilot.ui;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntToLongFunction;
import javax.swing.ImageIcon;

interface IconSource
{
	default <T> void withPrices(Function<IntToLongFunction, T> work, Consumer<T> then)
	{
		then.accept(work.apply(itemId -> 0));
	}

	ImageIcon get(int itemId, int width, int height);

	ImageIcon sprite(int spriteId, int width, int height);
}
