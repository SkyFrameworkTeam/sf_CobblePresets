package com.javi.cobblepresets.fabric;

import com.javi.cobblepresets.CobblePresets;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class CobblePresetsFabric implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		CobblePresets.init(FabricLoader.getInstance().getConfigDir());
	}
}
