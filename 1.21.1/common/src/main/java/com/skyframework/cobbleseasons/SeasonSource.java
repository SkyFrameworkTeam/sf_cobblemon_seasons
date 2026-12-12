package com.skyframework.cobbleseasons;

import com.skyframework.cobbleseasons.core.Season;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** De dónde sale la estación (Serene Seasons o Fabric Seasons). Cada implementación solo se carga si su mod está. */
public interface SeasonSource {
	/** Id para config y mensajes: serene_seasons o fabric_seasons. */
	String id();

	/** Nombre para mostrar. */
	String displayName();

	/** Estación en esa posición, o null si allí no hay estaciones (dimensión sin estaciones, bioma tropical…). */
	Season current(ServerLevel level, BlockPos pos);
}
