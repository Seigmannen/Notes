package com.chaosthedude.notes.gui;

import java.util.List;

import com.chaosthedude.notes.Notes;
import com.chaosthedude.notes.config.NotesConfig;
import com.chaosthedude.notes.util.NoteLine;
import com.chaosthedude.notes.util.RenderUtils;
import com.mojang.blaze3d.platform.cursor.CursorTypes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/**
 * Renders the pinned note on the HUD, and handles clicks on its checkboxes while a screen that frees the mouse is open.
 */
public final class PinnedNoteHud {

	private static final int HOVER_COLOR = 0xffffff55;
	private static final Minecraft CLIENT = Minecraft.getInstance();

	private record Layout(List<NoteLine> lines, int x, int y, int width, int height) {
	}

	public static boolean isVisible() {
		final Screen screen = CLIENT.gui.screen();
		return !CLIENT.gui.hud.isHidden() && (screen == null || isClickable(screen)) && Notes.pinnedNote != null && Notes.pinnedNote.isValidScope();
	}

	// Returns whether checkboxes on the HUD can be clicked while the given screen is open
	public static boolean isClickable(Screen screen) {
		return screen instanceof ChatScreen || screen instanceof PinnedNoteScreen;
	}

	public static void extractRenderState(GuiGraphicsExtractor guiGraphics) {
		if (!isVisible()) {
			return;
		}

		final Layout layout = createLayout();
		final int opacity = (int) (255.0F * CLIENT.options.textBackgroundOpacity().get());

		// Render opaque background with padding of 5 on each side
		guiGraphics.fill(layout.x - 5, layout.y - 5, layout.x + layout.width + 5, layout.y + layout.height + 5, opacity << 24);

		// Render note
		RenderUtils.renderLines(guiGraphics, layout.lines, layout.x, layout.y, 0xffffffff);

		if (isClickable(CLIENT.gui.screen())) {
			final int hovered = RenderUtils.getCheckboxAt(layout.lines, layout.x, layout.y, guiGraphics.mouseX(), guiGraphics.mouseY());
			if (hovered >= 0) {
				final int boxY = layout.y + hovered * CLIENT.font.lineHeight;
				guiGraphics.outline(layout.x - 1, boxY - 1, RenderUtils.CHECKBOX_SIZE + 2, RenderUtils.CHECKBOX_SIZE + 2, HOVER_COLOR);
				guiGraphics.requestCursor(CursorTypes.POINTING_HAND);
			}
		}
	}

	// Toggles the checkbox at the position of the click, and returns whether there was one
	public static boolean mouseClicked(MouseButtonEvent event) {
		if (!event.isLeftMouse() || !isVisible()) {
			return false;
		}

		final Layout layout = createLayout();
		final int clicked = RenderUtils.getCheckboxAt(layout.lines, layout.x, layout.y, event.x(), event.y());
		if (clicked < 0) {
			return false;
		}

		Notes.pinnedNote.toggleCheckbox(layout.lines.get(clicked).checkboxLine());
		CLIENT.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
		return true;
	}

	private static Layout createLayout() {
		final int maxWidth = Mth.floor(CLIENT.getWindow().getGuiScaledWidth() * NotesConfig.pinnedWidthScale);
		final int maxHeight = Mth.floor(CLIENT.getWindow().getGuiScaledHeight() * NotesConfig.pinnedHeightScale);

		final List<NoteLine> widthSplitLines = NoteLine.split(Notes.pinnedNote.getFilteredText(), maxWidth, true);
		final List<NoteLine> lines = RenderUtils.splitLinesToHeight(widthSplitLines, maxHeight);

		// If any lines were removed, add ellipses
		if (widthSplitLines.size() > lines.size()) {
			final NoteLine lastLine = lines.get(lines.size() - 1);
			lines.set(lines.size() - 1, lastLine.withText(RenderUtils.addEllipses(lastLine.text(), maxWidth - lastLine.getIndent())));
		}

		final int width = RenderUtils.getLinesWidth(lines);
		final int height = RenderUtils.getLinesHeight(lines);
		final int x = RenderUtils.getPinnedNoteX(NotesConfig.pinnedNotePosition, width);
		final int y = RenderUtils.getPinnedNoteY(NotesConfig.pinnedNotePosition, height);
		return new Layout(lines, x, y, width, height);
	}

}
