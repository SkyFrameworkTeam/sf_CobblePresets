package com.javi.cobblepresets.neoforge;

import com.javi.cobblepresets.CobblePresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

@Mod(value = CobblePresets.MOD_ID, dist = Dist.CLIENT)
public class CobblePresetsNeoForge {
	public CobblePresetsNeoForge() {
		CobblePresets.init(FMLPaths.CONFIGDIR.get());
	}
}
