package com.chaosthedude.notes.util;

import java.util.ArrayList;
import java.util.List;

/**
 * A single displayed line of a note.
 *
 * @param text         The text to display, without any checkbox marker
 * @param checkboxLine The index of the line in the note's text whose checkbox is displayed on this line, or -1 if there is none
 * @param indented     Whether this line belongs to a checkbox, including lines that were wrapped
 * @param checked      Whether the checkbox this line belongs to is checked
 */
public record NoteLine(String text, int checkboxLine, boolean indented, boolean checked) {

	public boolean hasCheckbox() {
		return checkboxLine >= 0;
	}

	public int getIndent() {
		return indented ? RenderUtils.CHECKBOX_INDENT : 0;
	}

	public NoteLine withText(String newText) {
		return new NoteLine(newText, checkboxLine, indented, checked);
	}

	public static List<NoteLine> split(String text, int maxWidth, boolean wrapWords) {
		final List<NoteLine> lines = new ArrayList<NoteLine>();
		int plainStart = 0;
		int lineStart = 0;
		int lineIndex = 0;
		while (lineStart < text.length()) {
			final int newline = text.indexOf('\n', lineStart);
			final int lineEnd = newline < 0 ? text.length() : newline;
			final int nextStart = newline < 0 ? text.length() : newline + 1;
			if (CheckboxUtils.isCheckbox(text, lineStart)) {
				if (plainStart < lineStart) {
					// Character wrapping adds an empty line after a trailing newline, but the checkbox is already on that line
					addPlain(lines, text.substring(plainStart, wrapWords ? lineStart : lineStart - 1), maxWidth, wrapWords);
				}

				final boolean checked = CheckboxUtils.isChecked(text, lineStart);
				final List<String> wrapped = wrap(text.substring(lineStart + CheckboxUtils.LENGTH, lineEnd), maxWidth - RenderUtils.CHECKBOX_INDENT, wrapWords);
				if (wrapped.isEmpty()) {
					wrapped.add("");
				}
				for (int i = 0; i < wrapped.size(); i++) {
					lines.add(new NoteLine(wrapped.get(i), i == 0 ? lineIndex : -1, true, checked));
				}
				plainStart = nextStart;
			}

			lineStart = nextStart;
			lineIndex++;
		}

		if (plainStart < text.length() || lines.isEmpty()) {
			addPlain(lines, text.substring(plainStart), maxWidth, wrapWords);
		}

		return lines;
	}

	private static void addPlain(List<NoteLine> lines, String text, int maxWidth, boolean wrapWords) {
		for (String line : wrap(text, maxWidth, wrapWords)) {
			lines.add(new NoteLine(line, -1, false, false));
		}
	}

	private static List<String> wrap(String text, int maxWidth, boolean wrapWords) {
		return wrapWords ? RenderUtils.splitStringToWidth(text, maxWidth) : StringUtils.wrapToWidth(text, maxWidth);
	}

}
