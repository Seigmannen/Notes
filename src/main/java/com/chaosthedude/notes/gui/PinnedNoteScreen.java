package com.chaosthedude.notes.gui;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * An invisible screen that frees the mouse, so that the checkboxes of the pinned note on the HUD can be clicked.
 */
public class PinnedNoteScreen extends Screen {

	private final KeyMapping closeKey;

	public PinnedNoteScreen(KeyMapping closeKey) {
		super(Component.translatable(closeKey.getName()));
		this.closeKey = closeKey;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (closeKey.matches(event)) {
			// Ignore repeats, since the key may still be held from opening this screen
			if (!event.repeat()) {
				onClose();
			}
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (closeKey.matchesMouse(event)) {
			onClose();
			return true;
		}
		return PinnedNoteHud.mouseClicked(event) || super.mouseClicked(event, doubleClick);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor guiGraphics) {
		// Keep the game fully visible
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean isAllowedInPortal() {
		return true;
	}

}
