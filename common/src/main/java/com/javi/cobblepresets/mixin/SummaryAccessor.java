package com.javi.cobblepresets.mixin;

import com.cobblemon.mod.common.client.gui.summary.Summary;
import com.cobblemon.mod.common.pokemon.Pokemon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Campos privados de la pantalla de resumen de Cobblemon (Summary.kt). */
@Mixin(value = Summary.class, remap = false)
public interface SummaryAccessor {
	@Accessor("selectedPokemon")
	Pokemon sf_cobblepresets$getSelectedPokemon();

	/** 0 = INFO, 1 = MOVES, 2 = STATS, 3 = MARKS (constantes privadas de Summary). */
	@Accessor("mainScreenIndex")
	int sf_cobblepresets$getMainScreenIndex();

	/** false cuando la pantalla se abre en modo solo lectura. */
	@Accessor("editable")
	boolean sf_cobblepresets$isEditable();
}
