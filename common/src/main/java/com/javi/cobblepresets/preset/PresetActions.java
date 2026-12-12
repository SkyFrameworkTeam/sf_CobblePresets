package com.javi.cobblepresets.preset;

import com.cobblemon.mod.common.api.moves.BenchedMove;
import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.moves.Moves;
import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.net.messages.server.BenchMovePacket;
import com.cobblemon.mod.common.net.messages.server.RequestMoveSwapPacket;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.javi.cobblepresets.CobblePresets;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Guardar y aplicar presets usando los paquetes que ya usa la pantalla de Cobblemon, asi el servidor valida cada
 * cambio y el mod funciona solo en el cliente:
 * <ul>
 *   <li>{@link BenchMovePacket}(isParty, uuid, viejo, nuevo): cambia el movimiento activo "viejo" por "nuevo"
 *   (banquillo o reaprendible). El servidor comprueba {@code Pokemon#getAllAccessibleMoves()} y llama a
 *   {@code Pokemon#exchangeMove}, que deja el nuevo en la misma posicion. Con viejo = null rellena un hueco vacio.</li>
 *   <li>{@link RequestMoveSwapPacket}(a, b, posicionEnEquipo): intercambia dos huecos ocupados.</li>
 * </ul>
 * Ambos solo valen para Pokemon del equipo (el de intercambio usa la posicion en el equipo).
 */
public final class PresetActions {
	private PresetActions() {
	}

	/** Resultado de aplicar: movimientos que no se pudieron poner. */
	public record ApplyResult(int changes, List<String> unavailable) {
	}

	public static MovePreset capture(Pokemon pokemon) {
		List<String> names = new ArrayList<>();
		for (Move move : pokemon.getMoveSet().getMovesWithNulls()) {
			names.add(move == null ? null : move.getTemplate().getName());
		}
		return new MovePreset(names);
	}

	public static ApplyResult apply(Pokemon pokemon, MovePreset preset) {
		int partySlot = CobblemonClient.INSTANCE.getStorage().getParty().getPosition(pokemon.getUuid());
		if (partySlot < 0) {
			throw new IllegalStateException("El Pokemon no esta en el equipo");
		}

		// Copia local del estado para planificar la secuencia de paquetes; el servidor los procesa en el mismo orden.
		List<MoveTemplate> current = new ArrayList<>();
		for (Move move : pokemon.getMoveSet().getMovesWithNulls()) {
			current.add(move == null ? null : move.getTemplate());
		}
		while (current.size() < MovePreset.MOVE_SLOTS) {
			current.add(null);
		}

		// Lo mismo que lista la pantalla de cambio de movimientos de Cobblemon: reaprendibles + banquillo.
		Set<MoveTemplate> available = new HashSet<>();
		pokemon.getRelearnableMoves().forEach(available::add);
		for (BenchedMove benched : pokemon.getBenchedMoves()) {
			available.add(benched.getMoveTemplate());
		}

		int changes = 0;
		List<String> unavailable = new ArrayList<>();
		List<String> wanted = preset.moves();
		for (int slot = 0; slot < MovePreset.MOVE_SLOTS; slot++) {
			String name = wanted.get(slot);
			if (name == null || name.isBlank()) {
				continue; // hueco vacio en el preset: no se toca
			}
			MoveTemplate target = Moves.getByName(name);
			if (target == null) {
				unavailable.add(name);
				continue;
			}
			if (target.equals(current.get(slot))) {
				continue;
			}
			int elsewhere = current.indexOf(target);
			if (elsewhere >= 0) {
				// Ya esta activo en otro hueco: se reordena (los dos huecos deben estar ocupados).
				if (current.get(slot) != null) {
					new RequestMoveSwapPacket(slot, elsewhere, partySlot).sendToServer();
					current.set(elsewhere, current.get(slot));
					current.set(slot, target);
					changes++;
				}
				continue;
			}
			if (!available.contains(target)) {
				unavailable.add(target.getDisplayName().getString());
				continue;
			}
			MoveTemplate replaced = current.get(slot);
			new BenchMovePacket(true, pokemon.getUuid(), replaced, target).sendToServer();
			if (replaced == null) {
				// exchangeMove(null, nuevo) ocupa el primer hueco vacio.
				current.set(current.indexOf(null), target);
			} else {
				current.set(slot, target);
				available.add(replaced); // el reemplazado pasa al banquillo
			}
			available.remove(target);
			changes++;
		}
		CobblePresets.LOGGER.debug("Preset aplicado a {}: {} cambios, no disponibles {}", pokemon.getUuid(), changes, unavailable);
		return new ApplyResult(changes, unavailable);
	}
}
