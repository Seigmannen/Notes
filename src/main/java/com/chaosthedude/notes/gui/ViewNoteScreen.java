package com.chaosthedude.notes.gui;

import java.util.ArrayList;
import java.util.List;

import com.chaosthedude.notes.Notes;
import com.chaosthedude.notes.config.NotesConfig;
import com.chaosthedude.notes.note.Note;
import com.chaosthedude.notes.util.NoteLine;
import com.chaosthedude.notes.util.RenderUtils;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

public class ViewNoteScreen extends Screen {

	private static final int TEXT_X = 160;
	private static final int TEXT_Y = 40;
	private static final int LINES_PER_PAGE = 16;

	private final Screen parentScreen;
	private NotesButton doneButton;
	private NotesButton pinButton;
	private NotesButton editButton;
	private NotesButton deleteButton;
	private NotesButton prevButton;
	private NotesButton nextButton;
	private Note note;
	private int page;
	private List<List<NoteLine>> pages;

	public ViewNoteScreen(Screen parentScreen, Note note) {
		super(Component.literal(note.getTitle()));
		this.parentScreen = parentScreen;
		this.note = note;

		page = 0;
		pages = new ArrayList<List<NoteLine>>();
		pages.add(List.of());
	}

	@Override
	public void init() {
		setupButtons();
		setupPages();
	}

	@Override
	public void tick() {
		prevButton.active = page > 0;
		nextButton.active = page < pages.size() - 1;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
		super.extractRenderState(guiGraphics);
		guiGraphics.centeredText(font, title.getString(), width / 2 + 60, 15, -1);
		displayNote(guiGraphics);
	}

	public void displayNote(GuiGraphicsExtractor guiGraphics) {
		RenderUtils.renderLines(guiGraphics, pages.get(page), TEXT_X, TEXT_Y, 0xffffffff);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		return super.mouseClicked(event, doubleClick) || (event.isLeftMouse() && toggleCheckboxAt(event.x(), event.y()));
	}

	private boolean toggleCheckboxAt(double mouseX, double mouseY) {
		final List<NoteLine> lines = pages.get(page);
		final int index = RenderUtils.getCheckboxAt(lines, TEXT_X, TEXT_Y, mouseX, mouseY);
		if (index < 0) {
			return false;
		}

		note.toggleCheckbox(lines.get(index).checkboxLine());
		if (isPinned()) {
			// The pinned note may be a different instance of the same note
			Notes.pinnedNote = note;
		}
		setupPages();
		minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
		return true;
	}

	private void setupButtons() {
		editButton = addRenderableWidget(new NotesButton(10, 40, 110, 20, Component.translatable("notes.edit"), (onPress) -> {
			minecraft.gui.setScreen(new EditNoteScreen(ViewNoteScreen.this.parentScreen, note));
		}));
		deleteButton = addRenderableWidget(new NotesButton(10, 65, 110, 20, Component.translatable("notes.delete"), (onPress) -> {
			deleteNote();
		}));
		pinButton = addRenderableWidget(new NotesButton(10, 90, 110, 20, isPinned() ? Component.translatable("notes.unpin") : Component.translatable("notes.pin"), (onPress) -> {
			togglePin();
			if (isPinned()) {
				minecraft.gui.setScreen(null);
			}
		}));
		doneButton = addRenderableWidget(new NotesButton(10, height - 30, 110, 20, Component.translatable("gui.done"), (onPress) -> {
			minecraft.gui.setScreen(parentScreen);
		}));

		prevButton = addRenderableWidget(new NotesButton(130, height - 30, 20, 20, Component.translatable("<"), (onPress) -> {
			if (page > 0) {
				page--;
			}
		}));
		nextButton = addRenderableWidget(new NotesButton(width - 30, height - 30, 20, 20, Component.translatable(">"), (onPress) -> {
			if (page < pages.size() - 1) {
				page++;
			}
		}));
	}

	private void setupPages() {
		if (note != null) {
			final List<NoteLine> lines = NoteLine.split(note.getFilteredText(), width - 200, NotesConfig.wrapNote);
			pages = new ArrayList<List<NoteLine>>();
			for (int i = 0; i < lines.size(); i += LINES_PER_PAGE) {
				pages.add(lines.subList(i, Math.min(i + LINES_PER_PAGE, lines.size())));
			}
		}

		if (pages.isEmpty()) {
			pages.add(List.of());
		}
	}

	private boolean isPinned() {
		return note.equals(Notes.pinnedNote);
	}

	private void togglePin() {
		if (isPinned()) {
			Notes.pinnedNote = null;
			pinButton.setMessage(Component.translatable("notes.pin"));
		} else {
			Notes.pinnedNote = note;
			pinButton.setMessage(Component.translatable("notes.unpin"));
		}
	}

	private void deleteNote() {
		minecraft.gui.setScreen(new NotesConfirmScreen((result) -> {
			if (result) {
				note.delete();
			}

			ViewNoteScreen.this.minecraft.gui.setScreen(parentScreen);
		}, Component.translatable("notes.confirmDelete"), Component.literal(note.getTitle())));
	}

}
