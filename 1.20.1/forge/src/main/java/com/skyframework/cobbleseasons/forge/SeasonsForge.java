package com.skyframework.cobbleseasons.forge;

import com.skyframework.cobbleseasons.CobbleSeasons;
import com.skyframework.cobbleseasons.SeasonsCommand;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod(CobbleSeasons.MOD_ID)
public final class SeasonsForge {
	public SeasonsForge() {
		CobbleSeasons.init(FMLPaths.CONFIGDIR.get(), id -> ModList.get().isLoaded(id));
		MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> SeasonsCommand.register(event.getDispatcher()));
		MinecraftForge.EVENT_BUS.addListener((ServerStartingEvent event) -> CobbleSeasons.onServerStarting());
	}
}
