package com.chaosthedude.notes.util;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;

public class RenderUtils {

	public static final int CHECKBOX_SIZE = 7;
	public static final int CHECKBOX_INDENT = CHECKBOX_SIZE + 4;

	private static final int CHECKED_COLOR = 0xff808080;
	private static final Minecraft CLIENT = Minecraft.getInstance();

	public static List<String> splitStringToWidth(String str, int maxWidth) {
		List<String> splitStrings = new ArrayList<String>();
		for (FormattedText text : CLIENT.font.getSplitter().splitLines(str, maxWidth, Style.EMPTY)) {
			splitStrings.add(text.getString(Integer.MAX_VALUE));
		}
		return splitStrings;
	}

	// Intermediary so we can check if any lines were removed
	public static List<NoteLine> splitLinesToHeight(List<NoteLine> widthSplitLines, int maxHeight) {
		List<NoteLine> splitLines = new ArrayList<NoteLine>();
		int height = 0;
		for (NoteLine line : widthSplitLines) {
			// Check if we have room for this line before adding it
			height += CLIENT.font.lineHeight;
			if (height > maxHeight) {
				break;
			}
			splitLines.add(line);
		}
		return splitLines;
	}

	public static void renderLines(GuiGraphicsExtractor guiGraphics, List<NoteLine> lines, int x, int y, int color) {
		for (NoteLine line : lines) {
			final int textX = x + line.getIndent();
			if (line.hasCheckbox()) {
				renderCheckbox(guiGraphics, x, y, line.checked(), line.checked() ? CHECKED_COLOR : color);
			}
			if (line.checked()) {
				guiGraphics.text(CLIENT.font, Component.literal(line.text()).withStyle(Style.EMPTY.withStrikethrough(true)), textX, y, CHECKED_COLOR, true);
			} else {
				guiGraphics.text(CLIENT.font, line.text(), textX, y, color, true);
			}
			y += CLIENT.font.lineHeight;
		}
	}

	// Returns the index of the displayed line whose checkbox is at the mouse position when rendered at the given position, or -1 if there is none
	public static int getCheckboxAt(List<NoteLine> lines, int x, int y, double mouseX, double mouseY) {
		if (mouseX < x - 2 || mouseX >= x + CHECKBOX_INDENT || mouseY < y) {
			return -1;
		}

		final int index = (int) (mouseY - y) / CLIENT.font.lineHeight;
		return index < lines.size() && lines.get(index).hasCheckbox() ? index : -1;
	}

	private static void renderCheckbox(GuiGraphicsExtractor guiGraphics, int x, int y, boolean checked, int color) {
		guiGraphics.outline(x, y, CHECKBOX_SIZE, CHECKBOX_SIZE, color);
		if (checked) {
			// Check mark inside of the outline, one pixel per column
			final int[] rows = { 3, 4, 5, 3, 2 };
			for (int i = 0; i < rows.length; i++) {
				guiGraphics.fill(x + 1 + i, y + rows[i] - 1, x + 2 + i, y + rows[i] + 1, 0xff55ff55);
			}
		}
	}

	public static int getLinesWidth(List<NoteLine> lines) {
		int width = 0;
		for (NoteLine line : lines) {
			final int stringWidth = line.getIndent() + CLIENT.font.width(line.text());
			if (stringWidth > width) {
				width = stringWidth;
			}
		}

		return width;
	}

	public static int getLinesHeight(List<NoteLine> lines) {
		return CLIENT.font.lineHeight * lines.size();
	}

	// Returns the X position at which text with the given width should start rendering, assuming padding of 5 on each side
	public static int getPinnedNoteX(String position, int noteWidth) {
		final String positionLower = position.toLowerCase();
		if (positionLower.equals("top_left") || positionLower.equals("center_left")
				|| positionLower.equals("bottom_left")) {
			// Left side
			return 5;
		}

		// Right side
		return CLIENT.getWindow().getGuiScaledWidth() - noteWidth - 5;
	}

	// Returns the Y position at which text with the given height should start rendering, assuming padding of 5 on each side
	public static int getPinnedNoteY(String position, int noteHeight) {
		final String positionLower = position.toLowerCase();
		if (positionLower.equals("top_left") || positionLower.equals("top_right")) {
			// Top
			return 5;
		} else if (positionLower.equals("bottom_left") || positionLower.equals("bottom_right")) {
			// Bottom
			return CLIENT.getWindow().getGuiScaledHeight() - noteHeight - 5;
		}

		// Center
		return (CLIENT.getWindow().getGuiScaledHeight() / 2) - (noteHeight / 2);
	}

	// Chops off characters as necessary and adds ellipses (...) to the end
	public static String addEllipses(String str, int maxWidth) {
		return CLIENT.font.plainSubstrByWidth(str, Math.max(0, maxWidth - CLIENT.font.width("..."))) + "...";
	}

	public static int getBackgroundColor(boolean active, boolean hovered) {
		float state = 2;
		if (!active) {
			state = 5;
		} else if (hovered) {
			state = 3;
		}
		final float f = state / 2 * 0.9F + 0.1F;
		final int color = (int) (255.0F * f);

		return color / 2 << 24;
	}

}
