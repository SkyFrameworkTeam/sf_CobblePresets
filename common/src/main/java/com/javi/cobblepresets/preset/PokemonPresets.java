package com.javi.cobblepresets.preset;

import java.util.ArrayList;
import java.util.List;

/** Presets de un Pokemon. Es una lista: para pasar de 2 a mas presets basta con subir PresetStore.PRESET_COUNT. */
public final class PokemonPresets {
	private List<MovePreset> presets = new ArrayList<>();

	public MovePreset get(int index) {
		ensureSize(index + 1);
		return presets.get(index);
	}

	public void set(int index, MovePreset preset) {
		ensureSize(index + 1);
		presets.set(index, preset);
	}

	public boolean isEmpty() {
		return presets == null || presets.stream().allMatch(p -> p == null || p.isEmpty());
	}

	private void ensureSize(int size) {
		if (presets == null) {
			presets = new ArrayList<>();
		}
		while (presets.size() < size) {
			presets.add(new MovePreset());
		}
		for (int i = 0; i < presets.size(); i++) {
			if (presets.get(i) == null) {
				presets.set(i, new MovePreset());
			}
		}
	}
}
