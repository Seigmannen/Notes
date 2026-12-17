package com.chaosthedude.notes.util;

/**
 * Checkboxes are stored as plain text: a line starting with "[ ] " is unchecked, and a line starting with "[x] " is checked.
 */
public final class CheckboxUtils {

	public static final String UNCHECKED = "[ ] ";
	public static final String CHECKED = "[x] ";
	public static final int LENGTH = UNCHECKED.length();

	// Returns whether there is a checkbox at the given index, which must be the start of a line
	public static boolean isCheckbox(String text, int lineStart) {
		return text.startsWith(UNCHECKED, lineStart) || isChecked(text, lineStart);
	}

	public static boolean isChecked(String text, int lineStart) {
		return text.regionMatches(true, lineStart, CHECKED, 0, LENGTH);
	}

	// Returns the index at which the line containing the given index starts
	public static int getLineStart(String text, int index) {
		return index <= 0 ? 0 : text.lastIndexOf('\n', index - 1) + 1;
	}

	// Returns the index at which the line containing the given index ends, not including the newline
	public static int getLineEnd(String text, int index) {
		final int newline = text.indexOf('\n', index);
		return newline < 0 ? text.length() : newline;
	}

	// Returns the index at which the given line starts, or -1 if there is no such line
	private static int getStartOfLine(String text, int line) {
		int lineStart = 0;
		for (int i = 0; i < line; i++) {
			lineStart = text.indexOf('\n', lineStart) + 1;
			if (lineStart == 0) {
				return -1;
			}
		}
		return lineStart;
	}

	// Returns the text of the given line, where lines are separated by newlines only and not by wrapping
	public static String getLine(String text, int line) {
		final int lineStart = getStartOfLine(text, line);
		return lineStart < 0 ? "" : text.substring(lineStart, getLineEnd(text, lineStart)).replace("\r", "");
	}

	// Toggles the checkbox on the given line, where lines are separated by newlines only and not by wrapping
	public static String toggle(String text, int line) {
		final int lineStart = getStartOfLine(text, line);
		if (lineStart < 0 || !isCheckbox(text, lineStart)) {
			return text;
		}

		return text.substring(0, lineStart) + (isChecked(text, lineStart) ? UNCHECKED : CHECKED) + text.substring(lineStart + LENGTH);
	}

	// Returns the start of the checkbox that should be deleted as a whole when pressing backspace or delete, or -1 if there is none
	public static int getCheckboxToDelete(String text, int cursor, boolean backspace) {
		final int lineStart = getLineStart(text, cursor);
		if (!isCheckbox(text, lineStart)) {
			return -1;
		}

		final int column = cursor - lineStart;
		// The trailing space is part of the checkbox, so the cursor is considered to be after the box on either side of it
		final boolean delete = backspace ? column == LENGTH || column == LENGTH - 1 : column == 0;
		return delete ? lineStart : -1;
	}

}
