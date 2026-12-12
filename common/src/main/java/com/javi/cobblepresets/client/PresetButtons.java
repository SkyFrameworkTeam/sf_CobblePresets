package com.javi.cobblepresets.client;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.moves.Moves;
import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.client.gui.summary.Summary;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.javi.cobblepresets.CobblePresets;
import com.javi.cobblepresets.mixin.SummaryAccessor;
import com.javi.cobblepresets.preset.MovePreset;
import com.javi.cobblepresets.preset.PresetActions;
import com.javi.cobblepresets.preset.PresetStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Fila de botones "Preset N" (aplicar) + "Guardar" debajo del panel de resumen, uno por preset. */
public final class PresetButtons {
	private static final int MOVES_TAB = 1;
	/**
	 * Tamano de los botones respecto al original (64x20 "Preset N", 46x20 "Guardar"). 0.8 = un 20 % mas pequenos.
	 * El ancho nunca baja del texto + margen, para que no se corte en ningun idioma.
	 */
	public static final float BUTTON_SCALE = 0.8F;
	private static final int BASE_APPLY_WIDTH = 64;
	private static final int BASE_SAVE_WIDTH = 46;
	private static final int BASE_HEIGHT = 20;
	private static final int TEXT_MARGIN = 8;
	private static final int HEIGHT = Math.max(12, Math.round(BASE_HEIGHT * BUTTON_SCALE));
	private static final int GAP = Math.max(2, Math.round(4 * BUTTON_SCALE));
	/**
	 * Z de los tooltips. Cobblemon dibuja los widgets de la pantalla de resumen dentro de translate(0, 0, 1000); el
	 * tooltip normal de un boton se dibuja despues pero a Z ~400, por DEBAJO del menu. Por eso los dibujamos nosotros,
	 * al final del render de la pantalla y por encima de todo.
	 */
	private static final float TOOLTIP_Z = 2000.0F;

	private final Summary summary;
	private final List<AbstractWidget> widgets = new ArrayList<>();
	private final List<Button> applyButtons = new ArrayList<>();
	/** Tooltip de cada widget (mismo orden que {@link #widgets}), ya partido en lineas como el de vanilla. */
	private final List<List<FormattedCharSequence>> tooltips = new ArrayList<>();
	/** Para no recalcular los tooltips en cada frame: Pokemon y version del almacen para los que se generaron. */
	private UUID tooltipsFor;
	private int tooltipsVersion = -1;

	public PresetButtons(Summary summary, int screenWidth, int screenHeight) {
		this.summary = summary;
		Font font = Minecraft.getInstance().font;
		int left = (screenWidth - Summary.BASE_WIDTH) / 2;
		int top = (screenHeight - Summary.BASE_HEIGHT) / 2;
		int count = PresetStore.PRESET_COUNT;
		int applyWidth = Math.round(BASE_APPLY_WIDTH * BUTTON_SCALE);
		for (int i = 0; i < count; i++) {
			applyWidth = Math.max(applyWidth, font.width(Component.translatable("sf_cobblepresets.button.preset", i + 1)) + TEXT_MARGIN);
		}
		int saveWidth = Math.max(Math.round(BASE_SAVE_WIDTH * BUTTON_SCALE),
				font.width(Component.translatable("sf_cobblepresets.button.save")) + TEXT_MARGIN);
		int rowWidth = count * (applyWidth + GAP + saveWidth) + (count - 1) * GAP * 3;
		int x = left + (Summary.BASE_WIDTH - rowWidth) / 2;
		// Debajo del panel; si no cabe en pantalla, encima.
		int y = top + Summary.BASE_HEIGHT + 4;
		if (y + HEIGHT > screenHeight) {
			y = Math.max(0, top - HEIGHT - 4);
		}
		for (int i = 0; i < count; i++) {
			final int index = i;
			Button apply = Button.builder(Component.translatable("sf_cobblepresets.button.preset", i + 1), b -> onApply(index))
					.bounds(x, y, applyWidth, HEIGHT).build();
			applyButtons.add(apply);
			widgets.add(apply);
			tooltips.add(List.of());
			x += applyWidth + GAP;
			widgets.add(Button.builder(Component.translatable("sf_cobblepresets.button.save"), b -> onSave(index))
					.bounds(x, y, saveWidth, HEIGHT).build());
			tooltips.add(lines(Component.translatable("sf_cobblepresets.button.save.tooltip", i + 1)));
			x += saveWidth + GAP * 3;
		}
		update();
	}

	public List<AbstractWidget> widgets() {
		return widgets;
	}

	/** Se llama en cada frame: visibilidad segun pestana/Pokemon y tooltips con el contenido de cada preset. */
	public void update() {
		Pokemon pokemon = shownPokemon();
		boolean show = pokemon != null;
		for (AbstractWidget widget : widgets) {
			widget.visible = show;
		}
		if (show && (!pokemon.getUuid().equals(tooltipsFor) || tooltipsVersion != PresetStore.version())) {
			tooltipsFor = pokemon.getUuid();
			tooltipsVersion = PresetStore.version();
			for (int i = 0; i < applyButtons.size(); i++) {
				tooltips.set(widgets.indexOf(applyButtons.get(i)), describe(PresetStore.get(tooltipsFor, i), i));
			}
		}
	}

	/** Al final del render de la pantalla de resumen: tooltip del boton bajo el raton, encima de todo el menu. */
	public void renderTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
		for (int i = 0; i < widgets.size(); i++) {
			AbstractWidget widget = widgets.get(i);
			List<FormattedCharSequence> lines = tooltips.get(i);
			if (widget.visible && widget.isHovered() && !lines.isEmpty()) {
				graphics.pose().pushPose();
				graphics.pose().translate(0.0F, 0.0F, TOOLTIP_Z);
				// El posicionador de vanilla lo coloca junto al raton y lo mete dentro de la pantalla.
				graphics.renderTooltip(Minecraft.getInstance().font, lines, mouseX, mouseY);
				graphics.pose().popPose();
				return;
			}
		}
	}

	/** El Pokemon si hay que mostrar los botones: pestana de movimientos, pantalla editable y Pokemon del equipo. */
	private Pokemon shownPokemon() {
		SummaryAccessor accessor = (SummaryAccessor) (Object) summary;
		Pokemon pokemon = accessor.sf_cobblepresets$getSelectedPokemon();
		boolean show = accessor.sf_cobblepresets$getMainScreenIndex() == MOVES_TAB
				&& accessor.sf_cobblepresets$isEditable()
				&& pokemon != null
				&& CobblemonClient.INSTANCE.getStorage().getParty().getPosition(pokemon.getUuid()) >= 0;
		return show ? pokemon : null;
	}

	private void onSave(int index) {
		Pokemon pokemon = shownPokemon();
		if (pokemon == null) {
			return;
		}
		MovePreset preset = PresetActions.capture(pokemon);
		PresetStore.set(pokemon.getUuid(), index, preset);
		toast(Component.translatable("sf_cobblepresets.toast.saved.title", index + 1), movesLine(preset));
	}

	private void onApply(int index) {
		Pokemon pokemon = shownPokemon();
		if (pokemon == null) {
			return;
		}
		MovePreset preset = PresetStore.get(pokemon.getUuid(), index);
		if (preset.isEmpty()) {
			toast(Component.translatable("sf_cobblepresets.toast.empty.title", index + 1),
					Component.translatable("sf_cobblepresets.toast.empty.body"));
			return;
		}
		PresetActions.ApplyResult result;
		try {
			result = PresetActions.apply(pokemon, preset);
		} catch (RuntimeException e) {
			CobblePresets.LOGGER.error("No se pudo aplicar el preset {} a {}", index + 1, pokemon.getUuid(), e);
			toast(Component.translatable("sf_cobblepresets.toast.error.title"), Component.translatable("sf_cobblepresets.toast.error.body"));
			return;
		}
		if (!result.unavailable().isEmpty()) {
			toast(Component.translatable("sf_cobblepresets.toast.unavailable.title", index + 1),
					Component.literal(String.join(", ", result.unavailable())));
		} else if (result.changes() == 0) {
			toast(Component.translatable("sf_cobblepresets.toast.unchanged.title", index + 1), movesLine(preset));
		} else {
			toast(Component.translatable("sf_cobblepresets.toast.applied.title", index + 1), movesLine(preset));
		}
	}

	private static List<FormattedCharSequence> describe(MovePreset preset, int index) {
		if (preset.isEmpty()) {
			return lines(Component.translatable("sf_cobblepresets.button.preset.tooltip.empty", index + 1));
		}
		List<FormattedCharSequence> lines = new ArrayList<>(lines(Component.translatable("sf_cobblepresets.button.preset.tooltip", index + 1)));
		for (String move : preset.moves()) {
			lines.addAll(lines(Component.literal("- ").append(moveName(move))));
		}
		return lines;
	}

	/** Parte el texto en lineas con el mismo ancho maximo que los tooltips de vanilla. */
	private static List<FormattedCharSequence> lines(Component text) {
		return Tooltip.splitTooltip(Minecraft.getInstance(), text);
	}

	private static Component movesLine(MovePreset preset) {
		MutableComponent line = Component.empty();
		List<String> moves = preset.moves();
		for (int i = 0; i < moves.size(); i++) {
			if (i > 0) {
				line.append(", ");
			}
			line.append(moveName(moves.get(i)));
		}
		return line;
	}

	private static Component moveName(String move) {
		if (move == null || move.isBlank()) {
			return Component.literal("-");
		}
		MoveTemplate template = Moves.getByName(move);
		return template == null ? Component.literal(move) : template.getDisplayName();
	}

	private static void toast(Component title, Component body) {
		Minecraft minecraft = Minecraft.getInstance();
		SystemToast.addOrUpdate(minecraft.getToasts(), SystemToast.SystemToastId.PERIODIC_NOTIFICATION, title, body);
	}
}
