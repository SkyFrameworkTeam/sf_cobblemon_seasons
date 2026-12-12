package com.skyframework.cobbleseasons;

import com.cobblemon.mod.common.api.spawning.detail.SpawnDetail;
import com.cobblemon.mod.common.api.spawning.influence.SpawningInfluence;
import com.cobblemon.mod.common.api.spawning.spawner.PlayerSpawnerFactory;
import com.cobblemon.mod.common.api.spawning.spawner.PokeSnackSpawnerFactory;
import com.skyframework.cobbleseasons.core.Season;
import com.skyframework.cobbleseasons.core.SeasonRules;
import com.skyframework.cobbleseasons.core.SeasonsConfig;

import kotlin.jvm.functions.Function1;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Común a Fabric y NeoForge (1.21.1, Cobblemon 1.8.x). */
public final class CobbleSeasons {
	public static final String MOD_ID = "sf_cobblemon_seasons";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private record Candidate(String id, String modId, Supplier<SeasonSource> factory) {
	}

	private static final List<Candidate> CANDIDATES = new ArrayList<>();
	/** El mismo objeto siempre, para poder comprobar que está registrado. */
	public static final Function1<ServerPlayer, SpawningInfluence> PLAYER_INFLUENCE = player -> SeasonalInfluence.INSTANCE;
	public static final Function1<PokeSnackSpawnerFactory.Context, SpawningInfluence> SNACK_INFLUENCE = context -> SeasonalInfluence.INSTANCE;

	private static Path configDir;
	private static Predicate<String> modLoaded = id -> false;
	private static volatile SeasonsConfig config = SeasonsConfig.defaults();
	private static volatile SeasonSource source;
	private static boolean registered;

	private CobbleSeasons() {
	}

	/** Llamado por la clase de entrada de cada loader. */
	public static void init(Path configDirectory, Predicate<String> isModLoaded) {
		configDir = configDirectory;
		modLoaded = isModLoaded;
		registerSource("serene_seasons", "sereneseasons", SereneSeasonsSource::new);
		reload();
	}

	/** Al arrancar el servidor (Cobblemon ya está iniciado): añade la influencia a los spawners de jugador y de cebos. */
	public static void onServerStarting() {
		if (registered) {
			return;
		}
		PlayerSpawnerFactory.INSTANCE.getInfluenceBuilders().add(PLAYER_INFLUENCE);
		PokeSnackSpawnerFactory.INSTANCE.getInfluenceBuilders().add(SNACK_INFLUENCE);
		registered = true;
		LOGGER.info("Influencia de estaciones añadida a los spawners de Cobblemon");
	}

	/** Fuente de estación de un loader concreto (Fabric Seasons solo existe en Fabric). Antes de {@link #init}. */
	public static void registerSource(String id, String modId, Supplier<SeasonSource> factory) {
		CANDIDATES.removeIf(candidate -> candidate.id.equals(id));
		CANDIDATES.add(new Candidate(id, modId, factory));
	}

	/** Relee la config y vuelve a elegir la fuente de estación. */
	public static void reload() {
		config = SeasonsConfig.load(configDir, LOGGER::warn);
		SpawnSpecies.clearCache();
		source = pickSource(config.seasonSource);
		if (source == null) {
			if ("auto".equals(config.seasonSource)) {
				LOGGER.warn("Ni Serene Seasons ni Fabric Seasons están instalados: sf_cobblemon_seasons no cambiará ningún spawn");
			} else {
				LOGGER.warn("seasonSource='{}' no está instalado: sf_cobblemon_seasons no cambiará ningún spawn", config.seasonSource);
			}
		} else {
			LOGGER.info("Estaciones de {}; modo fuera de temporada: {}", source.displayName(), config.offSeasonMode);
		}
	}

	private static SeasonSource pickSource(String wanted) {
		for (Candidate candidate : CANDIDATES) {
			boolean matches = wanted == null || wanted.equals("auto") || wanted.equals(candidate.id);
			if (matches && modLoaded.test(candidate.modId)) {
				try {
					return candidate.factory.get();
				} catch (LinkageError | RuntimeException e) {
					LOGGER.error("No se pudo usar {} como fuente de estaciones", candidate.id, e);
				}
			}
		}
		return null;
	}

	public static SeasonsConfig config() {
		return config;
	}

	/** Solo pruebas: cambia la config en memoria sin tocar el archivo. */
	public static void setConfigForTests(SeasonsConfig newConfig) {
		config = newConfig;
		SpawnSpecies.clearCache();
	}

	public static SeasonSource source() {
		return source;
	}

	public static Season seasonAt(ServerLevel level, BlockPos pos) {
		SeasonSource current = source;
		if (current == null) {
			return null;
		}
		try {
			return current.current(level, pos);
		} catch (LinkageError | RuntimeException e) {
			LOGGER.error("Error leyendo la estación de {}: se desactiva", current.displayName(), e);
			source = null;
			return null;
		}
	}

	public static SeasonRules.Result evaluate(SpawnDetail detail, ServerLevel level, BlockPos pos) {
		SeasonsConfig current = config;
		if (!current.enabled) {
			return SeasonRules.Result.UNCHANGED;
		}
		Season season = seasonAt(level, pos);
		if (season == null) {
			return SeasonRules.Result.UNCHANGED;
		}
		SpawnSpecies.Info info = SpawnSpecies.of(detail);
		if (info == null) {
			return SeasonRules.Result.UNCHANGED;
		}
		return SeasonRules.evaluate(current, season, info.types(), info.keys());
	}
}
