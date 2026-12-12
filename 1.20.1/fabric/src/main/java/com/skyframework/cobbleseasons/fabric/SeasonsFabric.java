package com.skyframework.cobbleseasons.fabric;

import com.skyframework.cobbleseasons.CobbleSeasons;
import com.skyframework.cobbleseasons.SeasonsCommand;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;

public final class SeasonsFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		FabricLoader loader = FabricLoader.getInstance();
		// Fabric Seasons solo existe en Fabric; la clase solo se carga si el mod "seasons" está.
		CobbleSeasons.registerSource("fabric_seasons", "seasons", FabricSeasonsSource::new);
		CobbleSeasons.init(loader.getConfigDir(), loader::isModLoaded);
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> SeasonsCommand.register(dispatcher));
		ServerLifecycleEvents.SERVER_STARTING.register(server -> CobbleSeasons.onServerStarting());
	}
}
