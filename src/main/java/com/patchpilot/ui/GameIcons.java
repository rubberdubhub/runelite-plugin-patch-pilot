package com.patchpilot.ui;

import java.awt.Component;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntToLongFunction;
import javax.swing.ImageIcon;
import javax.swing.SwingUtilities;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.util.AsyncBufferedImage;
import net.runelite.client.util.ImageUtil;

final class GameIcons implements IconSource
{
	private static final int FULL_WIDTH = 36;
	private static final int FULL_HEIGHT = 32;

	private final ItemManager itemManager;
	private final SpriteManager spriteManager;
	private final ClientThread clientThread;
	private final Component repaintTarget;
	private final Map<String, ImageIcon> cache = new HashMap<>();

	GameIcons(ItemManager itemManager, SpriteManager spriteManager, ClientThread clientThread,
		Component repaintTarget)
	{
		this.itemManager = itemManager;
		this.spriteManager = spriteManager;
		this.clientThread = clientThread;
		this.repaintTarget = repaintTarget;
	}

	@Override
	public ImageIcon get(int itemId, int width, int height)
	{
		return cache.computeIfAbsent("item:" + itemId + ":" + width + "x" + height, k ->
		{
			ImageIcon icon = blank(width, height);
			AsyncBufferedImage image = itemManager.getImage(itemId);
			image.onLoaded(() -> fill(icon, image, width, height,
				width == FULL_WIDTH && height == FULL_HEIGHT));
			return icon;
		});
	}

	@Override
	public <T> void withPrices(Function<IntToLongFunction, T> work, Consumer<T> then)
	{
		clientThread.invoke(() ->
		{
			T result = work.apply(itemManager::getItemPrice);
			SwingUtilities.invokeLater(() -> then.accept(result));
		});
	}

	@Override
	public ImageIcon sprite(int spriteId, int width, int height)
	{
		return cache.computeIfAbsent("sprite:" + spriteId + ":" + width + "x" + height, k ->
		{
			ImageIcon icon = blank(width, height);
			spriteManager.getSpriteAsync(spriteId, 0, image -> fill(icon, image, width, height, false));
			return icon;
		});
	}

	private static ImageIcon blank(int width, int height)
	{
		return new ImageIcon(new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB));
	}

	private void fill(ImageIcon icon, BufferedImage image, int width, int height, boolean asIs)
	{
		if (image == null)
		{
			return;
		}
		BufferedImage picture = asIs
			? image
			: ImageUtil.resizeCanvas(ImageUtil.resizeImage(image, width, height, true), width, height);
		SwingUtilities.invokeLater(() ->
		{
			icon.setImage(picture);
			repaintTarget.repaint();
		});
	}
}
