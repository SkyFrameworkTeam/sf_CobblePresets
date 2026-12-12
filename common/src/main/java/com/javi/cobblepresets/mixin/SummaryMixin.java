package com.javi.cobblepresets.mixin;

import com.cobblemon.mod.common.client.gui.summary.Summary;
import com.javi.cobblepresets.client.PresetButtons;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Anade los botones de presets a la pantalla de resumen del Pokemon (pestana de movimientos). */
@Mixin(Summary.class)
public abstract class SummaryMixin extends Screen {
	@Unique
	private PresetButtons sf_cobblepresets$buttons;

	protected SummaryMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void sf_cobblepresets$addButtons(CallbackInfo ci) {
		sf_cobblepresets$buttons = new PresetButtons((Summary) (Object) this, width, height);
		sf_cobblepresets$buttons.widgets().forEach(this::addRenderableWidget);
	}

	/** Las pestanas y el Pokemon seleccionado cambian sin volver a llamar a init: se actualiza en cada frame. */
	@Inject(method = "render", at = @At("HEAD"))
	private void sf_cobblepresets$updateButtons(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		if (sf_cobblepresets$buttons != null) {
			sf_cobblepresets$buttons.update();
		}
	}

	/** Tooltips de los presets: al final, encima de todo lo que dibuja la pantalla de Cobblemon. */
	@Inject(method = "render", at = @At("TAIL"))
	private void sf_cobblepresets$renderTooltips(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		if (sf_cobblepresets$buttons != null) {
			sf_cobblepresets$buttons.renderTooltips(graphics, mouseX, mouseY);
		}
	}
}
