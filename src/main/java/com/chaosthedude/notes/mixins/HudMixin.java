package com.chaosthedude.notes.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.chaosthedude.notes.gui.PinnedNoteHud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;

@Environment(EnvType.CLIENT)
@Mixin(Hud.class)
public class HudMixin {

	@Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At(value = "TAIL"))
	private void renderPinnedNote(GuiGraphicsExtractor guiGraphics, CallbackInfo info) {
		PinnedNoteHud.extractRenderState(guiGraphics);
	}

}
