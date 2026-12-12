# CobblePresets

Presets de movimientos para los Pokémon de **Cobblemon 1.7.3**, en Minecraft 1.21.1, para **Fabric** y **NeoForge**.

En la pestaña de movimientos de la pantalla de resumen del Pokémon aparecen dos presets:

- **Preset N**: aplica los 4 movimientos guardados. El tooltip muestra cuáles son.
- **Guardar**: guarda los 4 movimientos activos actuales en ese preset.

Los presets se guardan por Pokémon (por su UUID) en `config/sf_cobblepresets.json`. El mod es **solo de cliente**:
no hace falta instalarlo en el servidor.

## Compilar y probar

```
./gradlew build                 # jars en fabric/build/libs y neoforge/build/libs
./gradlew :fabric:runClient
./gradlew :neoforge:runClient
```

| | Versión |
|---|---|
| Minecraft / Java | 1.21.1 / 21 |
| Fabric Loader / Fabric API | 0.19.3 / 0.116.17+1.21.1 |
| NeoForge | 21.1.265 (la última para 1.21.1 a 2026-10-28) |
| Cobblemon | 1.7.3+1.21.1 (dependencia, no va incluido) |
| Gradle / Architectury Loom | 8.14.3 / 1.11 |

## Estructura

- `common/`: todo el mod. Incluye la lógica de presets (`preset/`), el almacenamiento JSON (`PresetStore`), los
  botones (`client/PresetButtons`), el Mixin (`mixin/`) y las traducciones (`assets/sf_cobblepresets/lang`).
- `fabric/`: el punto de entrada (`ClientModInitializer`) y `fabric.mod.json`.
- `neoforge/`: el punto de entrada (`@Mod(dist = Dist.CLIENT)`) y `META-INF/neoforge.mods.toml`.

### Por qué Architectury Loom y no la plantilla MultiLoader

Cobblemon se construye con Architectury y publica su código común como `com.cobblemon:mod`, un artefacto
*common* de Architectury. Con Architectury Loom el módulo `common` compila directamente contra ese jar. La
plantilla MultiLoader compila `common` con NeoForm y Mojmap puro, y no puede consumir ese artefacto sin trucos,
como compilar contra el jar de NeoForge.

En `fabric/` se aplica el plugin de Kotlin aunque no haya código Kotlin. Así Loom remapea los metadatos Kotlin de
Cobblemon y `runClient` funciona; sin él, Cobblemon falla en desarrollo con `ClassNotFoundException: net.minecraft.class_2960`.

## API de Cobblemon usada (comprobada en el jar 1.7.3)

1. **Pantalla:** `com.cobblemon.mod.common.client.gui.summary.Summary` (331×161, centrada). La pestaña de
   movimientos es `mainScreenIndex == 1`. Los botones se añaden con un Mixin en `common`:
   - `SummaryMixin` inyecta al final de `init()` y llama a `addRenderableWidget`.
   - En cada `render` actualiza qué botones se ven.
   - `SummaryAccessor` lee los campos privados `selectedPokemon`, `mainScreenIndex` y `editable`.
2. **Movimientos:** se usan los mismos paquetes que la pantalla de Cobblemon, así que el servidor valida cada cambio:
   - `BenchMovePacket(isParty, uuid, viejo, nuevo)` cambia un movimiento activo por uno del banquillo o
     reaprendible. El servidor comprueba `Pokemon.getAllAccessibleMoves()` y llama a `Pokemon.exchangeMove`, que deja
     el nuevo **en la misma posición**. Con `viejo = null` rellena un hueco vacío.
   - `RequestMoveSwapPacket(a, b, posiciónEnElEquipo)` intercambia dos huecos ocupados.
   - En el cliente, los movimientos disponibles son `getRelearnableMoves()` más `getBenchedMoves()`, lo mismo que
     lista la pantalla de cambio de movimientos de Cobblemon.
3. **Maven:** `https://maven.impactdev.net/repository/development/` publica `com.cobblemon:mod`
   (common), `com.cobblemon:fabric` y `com.cobblemon:neoforge`.

## Cómo se aplica un preset

Se simula en el cliente la lista de 4 movimientos y se envían los paquetes en orden. El servidor los procesa en ese
mismo orden. Para cada posición:

- Si el preset tiene el hueco vacío, o ya está ese movimiento, no se hace nada.
- Si el movimiento está activo en otro hueco, se intercambian los dos huecos (`RequestMoveSwapPacket`).
- Si está en el banquillo o es reaprendible, se cambia por el actual (`BenchMovePacket`). El que sale va al
  banquillo, así que sigue disponible.
- Si **no está disponible**, el hueco se deja como está y se avisa con un aviso en pantalla que dice qué
  movimientos faltan.

## Limitaciones

- Solo para Pokémon del **equipo**. El intercambio de huecos de Cobblemon usa la posición en el equipo, así que en el
  PC no se muestran los botones.
- No se puede reordenar hacia un hueco **vacío**: Cobblemon solo intercambia dos huecos ocupados. Solo afecta a
  Pokémon con menos de 4 movimientos.
- Los presets se guardan en el ordenador del jugador, no en el servidor.

## Más presets

`PresetStore.PRESET_COUNT` controla cuántos se muestran. El JSON guarda una lista por Pokémon, así que subirlo no
requiere cambiar el formato:

```json
{
  "formatVersion": 1,
  "pokemon": {
    "<uuid del Pokémon>": {
      "presets": [ { "moves": ["flamethrower", "dragonclaw", null, "roost"] }, { "moves": [...] } ]
    }
  }
}
```

Si el archivo está corrupto, se aparta como `sf_cobblepresets.json.broken-<fecha>` y se empieza de cero.

## Links

- Issues and suggestions: https://github.com/SkyFrameworkTeam/SkyFrameworkMods-Issues/issues
- Discord: TODO(Javi): add the SkyFramework Discord invite.
- How this mod was made (AI assistance): [AI_DISCLOSURE.md](AI_DISCLOSURE.md)
- Design notes: [DESIGN.md](DESIGN.md)
