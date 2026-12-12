package com.skyframework.cobbleseasons.core;

import java.util.Collection;
import java.util.Locale;
import java.util.Map;

/**
 * Cálculo puro (sin Minecraft ni Cobblemon) del efecto de la estación en un spawn. Código idéntico en 1.20.1 y 1.21.1.
 *
 * <ul>
 *   <li>Tipo: se usa el mayor multiplicador de sus tipos en la estación actual.</li>
 *   <li>Especie: el multiplicador de especie (o especie_forma) se multiplica encima.</li>
 *   <li>Fuera de temporada: si la especie tiene regla propia, manda esa; si no, un Pokémon con algún tipo "de temporada"
 *   (que sube en alguna estación) está fuera de temporada cuando ninguno de sus tipos sube en la actual.</li>
 * </ul>
 */
public final class SeasonRules {
	private SeasonRules() {
	}

	public record Result(boolean allowed, float multiplier, boolean offSeason) {
		public static final Result UNCHANGED = new Result(true, 1F, false);
	}

	/**
	 * @param types       tipos del Pokémon en minúsculas ("ice", "water")
	 * @param speciesKeys claves de especie ya normalizadas, de la más concreta a la más general ("vulpix_alola", "vulpix")
	 */
	public static Result evaluate(SeasonsConfig config, Season season, Collection<String> types, Collection<String> speciesKeys) {
		if (config == null || !config.enabled || season == null) {
			return Result.UNCHANGED;
		}
		float multiplier = 1F;

		Map<String, Float> typeNow = config.typeMultipliers.getOrDefault(season, Map.of());
		Float bestType = null;
		boolean anySeasonalType = false;
		boolean typeInSeason = false;
		for (String rawType : types) {
			String type = rawType.toLowerCase(Locale.ROOT);
			Float value = typeNow.get(type);
			if (value != null && (bestType == null || value > bestType)) {
				bestType = value;
			}
			if (value != null && value > 1F) {
				typeInSeason = true;
			}
			if (isSeasonalType(config, type)) {
				anySeasonalType = true;
			}
		}
		if (bestType != null) {
			multiplier *= bestType;
		}

		Map<String, Float> speciesNow = config.speciesMultipliers.getOrDefault(season, Map.of());
		for (String key : speciesKeys) {
			Float value = speciesNow.get(key);
			if (value != null) {
				multiplier *= value;
				break;
			}
		}

		SeasonsConfig.SpeciesSeasons speciesRule = null;
		for (String key : speciesKeys) {
			speciesRule = config.speciesSeasons.get(key);
			if (speciesRule != null) {
				break;
			}
		}
		boolean offSeason;
		SeasonsConfig.OffSeasonMode mode;
		if (speciesRule != null) {
			offSeason = !speciesRule.seasons.isEmpty() && !speciesRule.seasons.contains(season);
			mode = speciesRule.offSeason;
		} else {
			offSeason = anySeasonalType && !typeInSeason;
			mode = config.offSeasonMode;
		}
		if (offSeason) {
			switch (mode) {
				case BLOCK -> {
					return new Result(false, 0F, true);
				}
				case REDUCE -> multiplier *= config.offSeasonMultiplier;
				case NONE -> {
				}
			}
		}
		return new Result(multiplier > 0F, multiplier, offSeason);
	}

	/** Un tipo es "de temporada" si sube (multiplicador mayor que 1) en alguna estación. */
	public static boolean isSeasonalType(SeasonsConfig config, String type) {
		for (Map<String, Float> map : config.typeMultipliers.values()) {
			Float value = map.get(type);
			if (value != null && value > 1F) {
				return true;
			}
		}
		return false;
	}
}
