package com.skyframework.cobbleseasons;

import com.skyframework.cobbleseasons.core.Season;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;

import sereneseasons.api.season.SeasonHelper;

import java.lang.reflect.Method;

/** Solo se carga si Serene Seasons está instalado (API pública sereneseasons.api.season). */
final class SereneSeasonsSource implements SeasonSource {
	private boolean whitelistUnavailable;
	private Object whitelistTarget;
	private Method whitelistCheck;

	@Override
	public String id() {
		return "serene_seasons";
	}

	@Override
	public String displayName() {
		return "Serene Seasons";
	}

	@Override
	public Season current(ServerLevel level, BlockPos pos) {
		if (!isWhitelisted(level)) {
			return null;
		}
		if (SeasonHelper.usesTropicalSeasons(level.getBiome(pos))) {
			return null; // estaciones tropicales (seca/húmeda): no se tocan
		}
		return switch (SeasonHelper.getSeasonState(level).getSeason()) {
			case SPRING -> Season.SPRING;
			case SUMMER -> Season.SUMMER;
			case AUTUMN -> Season.AUTUMN;
			case WINTER -> Season.WINTER;
		};
	}

	/**
	 * Dimensiones con estaciones según la config de Serene Seasons. Es una clase interna (sereneseasons.init.ModConfig):
	 * se lee por reflexión y, si cambia o falla, se asume que hay estaciones.
	 */
	private boolean isWhitelisted(ServerLevel level) {
		if (whitelistUnavailable) {
			return true;
		}
		try {
			if (whitelistCheck == null) {
				Object seasonsConfig = Class.forName("sereneseasons.init.ModConfig").getField("seasons").get(null);
				whitelistTarget = seasonsConfig;
				whitelistCheck = seasonsConfig.getClass().getMethod("isDimensionWhitelisted", ResourceKey.class);
			}
			return (Boolean) whitelistCheck.invoke(whitelistTarget, level.dimension());
		} catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
			whitelistUnavailable = true;
			CobbleSeasons.LOGGER.warn("No se pudo leer la lista de dimensiones de Serene Seasons ({}); se usan las estaciones en todas", e.toString());
			return true;
		}
	}
}
