package com.skyframework.cobbleseasons.fabric;

import com.skyframework.cobbleseasons.SeasonSource;
import com.skyframework.cobbleseasons.core.Season;

import io.github.lucaargolo.seasons.FabricSeasons;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** Solo se carga si Fabric Seasons (mod id "seasons") está instalado. */
final class FabricSeasonsSource implements SeasonSource {
	@Override
	public String id() {
		return "fabric_seasons";
	}

	@Override
	public String displayName() {
		return "Fabric Seasons";
	}

	@Override
	public Season current(ServerLevel level, BlockPos pos) {
		// Fabric Seasons no tiene lista de dimensiones: solo se aplica en dimensiones con cielo (como el Overworld).
		if (!level.dimensionType().hasSkyLight()) {
			return null;
		}
		return switch (FabricSeasons.getCurrentSeason(level)) {
			case SPRING -> Season.SPRING;
			case SUMMER -> Season.SUMMER;
			case FALL -> Season.AUTUMN;
			case WINTER -> Season.WINTER;
		};
	}
}
