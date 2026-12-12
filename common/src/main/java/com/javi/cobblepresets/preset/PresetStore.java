package com.javi.cobblepresets.preset;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.javi.cobblepresets.CobblePresets;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Presets por Pokemon (clave: UUID del Pokemon), guardados en {@code config/sf_cobblepresets.json}:
 * <pre>
 * {
 *   "formatVersion": 1,
 *   "pokemon": {
 *     "&lt;uuid&gt;": { "presets": [ { "moves": ["flamethrower", "dragonclaw", null, null] }, ... ] }
 *   }
 * }
 * </pre>
 * Solo existe en el cliente. Se carga la primera vez que se usa y se guarda tras cada cambio.
 */
public final class PresetStore {
	/** Numero de presets por Pokemon que muestra la interfaz. El formato admite cualquier cantidad. */
	public static final int PRESET_COUNT = 2;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeNulls().disableHtmlEscaping().create();
	private static final String FILE_NAME = CobblePresets.MOD_ID + ".json";

	private static Data data;
	/** Sube con cada cambio, para que la interfaz sepa cuando refrescar los tooltips. */
	private static int version;

	/** Lo que se escribe en el JSON. */
	private static final class Data {
		int formatVersion = 1;
		Map<String, PokemonPresets> pokemon = new LinkedHashMap<>();
	}

	private PresetStore() {
	}

	public static int version() {
		return version;
	}

	public static synchronized MovePreset get(UUID pokemon, int index) {
		PokemonPresets presets = data().pokemon.get(pokemon.toString());
		return presets == null ? new MovePreset() : presets.get(index);
	}

	public static synchronized void set(UUID pokemon, int index, MovePreset preset) {
		data().pokemon.computeIfAbsent(pokemon.toString(), k -> new PokemonPresets()).set(index, preset);
		version++;
		save();
	}

	private static Data data() {
		if (data == null) {
			data = load();
		}
		return data;
	}

	private static Path path() {
		return CobblePresets.configDir().resolve(FILE_NAME);
	}

	private static Data load() {
		Path path = path();
		if (!Files.exists(path)) {
			return new Data();
		}
		try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
			Data loaded = GSON.fromJson(reader, Data.class);
			if (loaded == null) {
				return new Data();
			}
			if (loaded.pokemon == null) {
				loaded.pokemon = new LinkedHashMap<>();
			}
			loaded.pokemon.values().removeIf(p -> p == null);
			return loaded;
		} catch (IOException | JsonParseException e) {
			// No se pierde nada: el archivo roto se aparta y se empieza de cero.
			Path broken = path.resolveSibling(FILE_NAME + ".broken-" + System.currentTimeMillis());
			CobblePresets.LOGGER.error("{} no se pudo leer; se mueve a {} y se empieza de cero", path, broken.getFileName(), e);
			try {
				Files.move(path, broken, StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException moveError) {
				CobblePresets.LOGGER.error("No se pudo apartar {}", path, moveError);
			}
			return new Data();
		}
	}

	private static void save() {
		Path path = path();
		Path temp = path.resolveSibling(FILE_NAME + ".tmp");
		// No guardar Pokemon cuyos presets esten todos vacios.
		data.pokemon.values().removeIf(PokemonPresets::isEmpty);
		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
				GSON.toJson(data, writer);
			}
			Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (IOException e) {
			CobblePresets.LOGGER.error("No se pudo guardar {}", path, e);
		}
	}
}
