package com.javi.cobblepresets.preset;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Un preset: los 4 movimientos activos por posicion, guardados por nombre interno de Cobblemon
 * ({@code MoveTemplate#getName()}, p. ej. "flamethrower"). Un hueco vacio es {@code null}.
 */
public final class MovePreset {
	public static final int MOVE_SLOTS = 4;

	private List<String> moves = new ArrayList<>(Arrays.asList(new String[MOVE_SLOTS]));

	public MovePreset() {
	}

	public MovePreset(List<String> moves) {
		setMoves(moves);
	}

	public List<String> moves() {
		normalize();
		return moves;
	}

	public void setMoves(List<String> newMoves) {
		moves = new ArrayList<>(newMoves);
		normalize();
	}

	public boolean isEmpty() {
		return moves().stream().allMatch(m -> m == null || m.isBlank());
	}

	/** Siempre exactamente 4 posiciones (los JSON editados a mano pueden traer menos o mas). */
	private void normalize() {
		if (moves == null) {
			moves = new ArrayList<>();
		}
		while (moves.size() < MOVE_SLOTS) {
			moves.add(null);
		}
		while (moves.size() > MOVE_SLOTS) {
			moves.remove(moves.size() - 1);
		}
	}
}
