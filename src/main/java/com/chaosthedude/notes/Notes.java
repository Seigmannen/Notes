package com.chaosthedude.notes;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.chaosthedude.notes.config.NotesConfig;
import com.chaosthedude.notes.gui.PinnedNoteHud;
import com.chaosthedude.notes.gui.PinnedNoteScreen;
import com.chaosthedude.notes.gui.SelectNoteScreen;
import com.chaosthedude.notes.note.Note;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.resources.Identifier;

public class Notes implements ClientModInitializer {

	public static final String MODID = "notes";

	public static final Logger LOGGER = LogManager.getLogger(MODID);

	public static Note pinnedNote;

	private static KeyMapping openNotes;
	private static KeyMapping usePinnedNote;

	@Override
	public void onInitializeClient() {
		NotesConfig.load();
		
		final KeyMapping.Category category = new KeyMapping.Category(Identifier.fromNamespaceAndPath(MODID, "keys"));
		openNotes = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.openNotes", InputConstants.KEY_N, category));
		usePinnedNote = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.usePinnedNote", InputConstants.UNKNOWN.getValue(), category));
		
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
		    while (openNotes.isDown()) {
		    	client.gui.setScreen(new SelectNoteScreen(client.gui.screen()));
		    }
		    while (usePinnedNote.consumeClick()) {
		    	if (client.gui.screen() == null && PinnedNoteHud.isVisible()) {
		    		client.gui.setScreen(new PinnedNoteScreen(usePinnedNote));
		    	}
		    }
		});

		// Let checkboxes on the HUD handle clicks before the chat does
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof ChatScreen) {
				ScreenMouseEvents.allowMouseClick(screen).register((chatScreen, event) -> !PinnedNoteHud.mouseClicked(event));
			}
		});
	}

}
