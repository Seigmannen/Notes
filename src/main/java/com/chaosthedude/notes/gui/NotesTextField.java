package com.chaosthedude.notes.gui;

import com.chaosthedude.notes.util.CheckboxUtils;
import com.chaosthedude.notes.util.RenderUtils;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.Whence;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class NotesTextField extends MultiLineEditBox {

	private final Font font;
	private boolean clickedCheckbox;

	NotesTextField(Font font, int x, int y, int width, int height) {
		super(font, x, y, width, height, Component.empty(), Component.empty(), 0xffffffff, true, 0xffffffff, true, true);
		this.font = font;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		final boolean backspace = event.shortcutKey() == InputConstants.KEYCODE_BACKSPACE;
		if ((backspace || event.shortcutKey() == InputConstants.KEYCODE_DELETE) && !textField.hasSelection()) {
			final int checkbox = CheckboxUtils.getCheckboxToDelete(getValue(), textField.cursor(), backspace);
			if (checkbox >= 0) {
				replaceText(checkbox, checkbox + CheckboxUtils.LENGTH, "");
				return true;
			}
		}
		final boolean enter = event.shortcutKey() == InputConstants.KEYCODE_RETURN || event.shortcutKey() == InputConstants.KEYCODE_NUMPADENTER;
		return (enter && continueCheckboxes()) || super.keyPressed(event);
	}

	// Adds a line with a new checkbox if the cursor is on a checkbox line, or ends the list if the line has no text
	private boolean continueCheckboxes() {
		final boolean replacingSelection = textField.hasSelection();
		if (replacingSelection) {
			textField.insertText("");
		}

		final int cursor = textField.cursor();
		final int lineStart = CheckboxUtils.getLineStart(getValue(), cursor);
		if (!CheckboxUtils.isCheckbox(getValue(), lineStart)) {
			return false;
		}

		final int textStart = lineStart + CheckboxUtils.LENGTH;
		final int lineEnd = CheckboxUtils.getLineEnd(getValue(), lineStart);
		if (!replacingSelection && getValue().substring(textStart, lineEnd).isBlank()) {
			replaceText(lineStart, lineEnd, "");
			return true;
		}

		if (cursor == lineStart) {
			// Move the whole line down, including its checkbox
			return false;
		}

		// Never split the checkbox itself
		final int splitAt = Math.max(cursor, textStart);
		replaceText(splitAt, splitAt, "\n" + CheckboxUtils.UNCHECKED);
		return true;
	}

	@Override
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		clickedCheckbox = false;
		if (!event.hasShiftDown() && isOverText(event.x(), event.y())) {
			// Move the cursor to the clicked position to find out which line was clicked
			super.onClick(event, false);
			final int lineStart = CheckboxUtils.getLineStart(getValue(), textField.cursor());
			final boolean checkboxLine = CheckboxUtils.isCheckbox(getValue(), lineStart) && textField.cursor() < lineStart + CheckboxUtils.LENGTH;
			if (checkboxLine && event.x() < getInnerLeft() + font.width(getValue().substring(lineStart, lineStart + CheckboxUtils.LENGTH - 1))) {
				final String toggled = CheckboxUtils.isChecked(getValue(), lineStart) ? CheckboxUtils.UNCHECKED : CheckboxUtils.CHECKED;
				replaceText(lineStart, lineStart + CheckboxUtils.LENGTH, toggled);
				clickedCheckbox = true;
				return;
			}
		}
		super.onClick(event, doubleClick);
	}

	@Override
	protected void onDrag(MouseButtonEvent event, double dx, double dy) {
		// Don't select text if the mouse moves slightly while clicking a checkbox
		if (!clickedCheckbox) {
			super.onDrag(event, dx, dy);
		}
	}

	private boolean isOverText(double mouseX, double mouseY) {
		final double textY = mouseY - getInnerTop() + scrollAmount();
		return mouseX >= getInnerLeft() && textY >= 0 && textY < getInnerHeight();
	}

	@Override
	protected void extractBackground(GuiGraphicsExtractor guiGraphics) {
		int fillColor = RenderUtils.getBackgroundColor(isActive(), false);
		guiGraphics.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), fillColor);
	}

	@Override
	protected void extractScrollbar(GuiGraphicsExtractor guiGraphics) {
        if (scrollable()) {
        	int backgroundFillColor = RenderUtils.getBackgroundColor(false, false);
			int scrollbarFillColor = RenderUtils.getBackgroundColor(true, true);
			guiGraphics.fill(scrollBarX(), getY(), scrollBarX() + 6, getBottom(), backgroundFillColor);
            guiGraphics.fill(scrollBarX(), scrollBarY(), scrollBarX() + 6, scrollBarY() + scrollerHeight(), scrollbarFillColor);
        }
    }

	public void insertText(String text) {
		textField.insertText(text);
	}

	// Adds a checkbox to the start of the line the cursor is on, keeping the cursor's position in the text
	public void insertCheckbox() {
		final int cursor = textField.cursor();
		final int lineStart = CheckboxUtils.getLineStart(getValue(), cursor);
		if (!CheckboxUtils.isCheckbox(getValue(), lineStart)) {
			replaceText(lineStart, lineStart, CheckboxUtils.UNCHECKED);
			textField.seekCursor(Whence.ABSOLUTE, cursor + CheckboxUtils.LENGTH);
		}
	}

	private void replaceText(int start, int end, String text) {
		textField.setSelecting(false);
		textField.seekCursor(Whence.ABSOLUTE, start);
		textField.setSelecting(true);
		textField.seekCursor(Whence.ABSOLUTE, end);
		textField.setSelecting(false);
		textField.insertText(text);
	}

}
