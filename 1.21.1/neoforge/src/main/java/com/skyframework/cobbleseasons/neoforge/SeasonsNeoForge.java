package com.skyframework.cobbleseasons.neoforge;

import com.skyframework.cobbleseasons.CobbleSeasons;
import com.skyframework.cobbleseasons.SeasonsCommand;

import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod(CobbleSeasons.MOD_ID)
public final class SeasonsNeoForge {
	public SeasonsNeoForge() {
		CobbleSeasons.init(FMLPaths.CONFIGDIR.get(), id -> ModList.get().isLoaded(id));
		NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> SeasonsCommand.register(event.getDispatcher()));
		NeoForge.EVENT_BUS.addListener((ServerStartingEvent event) -> CobbleSeasons.onServerStarting());
	}
}
