package com.skyframework.cobbleseasons.gametest;

import com.cobblemon.mod.common.api.spawning.BestSpawner;
import com.cobblemon.mod.common.api.spawning.CobblemonSpawnPools;
import com.cobblemon.mod.common.api.spawning.CobblemonWorldSpawnerManager;
import com.cobblemon.mod.common.api.spawning.SpawnCause;
import com.cobblemon.mod.common.api.spawning.context.SpawningContext;
import com.cobblemon.mod.common.api.spawning.detail.SpawnDetail;
import com.cobblemon.mod.common.api.spawning.influence.SpawningInfluence;
import com.cobblemon.mod.common.api.spawning.spawner.PlayerSpawner;
import com.cobblemon.mod.common.api.spawning.spawner.PlayerSpawnerFactory;
import com.mojang.authlib.GameProfile;
import com.skyframework.cobbleseasons.CobbleSeasons;
import com.skyframework.cobbleseasons.SpawnSpecies;
import com.skyframework.cobbleseasons.core.Season;
import com.skyframework.cobbleseasons.core.SeasonRules;
import com.skyframework.cobbleseasons.core.SeasonsConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

/** Lógica de las GameTests (1.20.1, Cobblemon 1.5.x), común a Fabric y Forge. Solo se compila con -Pgametest. */
public final class SeasonsGameTestLogic {
	private SeasonsGameTestLogic() {
	}

	/** Punto de spawn de prueba: en Cobblemon 1.5 el peso lo calcula SpawningContext.getWeight con sus influencias. */
	private static final class TestContext extends SpawningContext {
		private final SpawnCause cause;
		private final ServerLevel level;
		private final BlockPos pos;
		private final List<SpawningInfluence> influences;
		private final StructureChunkCache cache = new StructureChunkCache();

		TestContext(SpawnCause cause, ServerLevel level, BlockPos pos, List<SpawningInfluence> influences) {
			this.cause = cause;
			this.level = level;
			this.pos = pos;
			this.influences = influences;
		}

		@Override
		public SpawnCause getCause() {
			return cause;
		}

		@Override
		public ServerLevel getWorld() {
			return level;
		}

		@Override
		public BlockPos getPosition() {
			return pos;
		}

		@Override
		public int getLight() {
			return 15;
		}

		@Override
		public int getSkyLight() {
			return 15;
		}

		@Override
		public boolean getCanSeeSky() {
			return true;
		}

		@Override
		public List<SpawningInfluence> getInfluences() {
			return influences;
		}

		@Override
		public StructureChunkCache getStructureCache(BlockPos pos) {
			return cache;
		}
	}

	/** La influencia está en los spawners de jugador de Cobblemon. */
	public static void influenceRegistered(GameTestHelper helper) {
		helper.assertTrue(PlayerSpawnerFactory.INSTANCE.getInfluenceBuilders().contains(CobbleSeasons.PLAYER_INFLUENCE),
				"la influencia no está en PlayerSpawnerFactory");
		helper.succeed();
	}

	/**
	 * Con la estación forzada a invierno, un Pokémon de hielo pesa más que en verano (peso calculado por Cobblemon con
	 * todas las influencias del spawner de un jugador). Un Pokémon sin tipos de temporada no cambia. Modo block: fuera de
	 * temporada no aparece. Sin mod de estaciones: nada cambia.
	 */
	public static void iceWeighsMoreInWinter(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		MinecraftServer server = level.getServer();
		SeasonsConfig original = CobbleSeasons.config();
		SeasonsConfig defaults = SeasonsConfig.defaults();
		SpawnDetail ice = find(defaults, types -> types.contains("ice") && types.stream().allMatch(t -> t.equals("ice") || !SeasonRules.isSeasonalType(defaults, t)));
		SpawnDetail neutral = find(defaults, types -> types.stream().noneMatch(t -> SeasonRules.isSeasonalType(defaults, t)));
		helper.assertTrue(ice != null, "no hay ningún spawn de tipo hielo en el pool de Cobblemon");
		helper.assertTrue(neutral != null, "no hay ningún spawn sin tipos de temporada");

		ServerPlayer player = new ServerPlayer(server, level, new GameProfile(UUID.randomUUID(), "seasons_gametest"));
		PlayerSpawner spawner = PlayerSpawnerFactory.INSTANCE.create(CobblemonWorldSpawnerManager.INSTANCE, player);
		BlockPos pos = helper.absolutePos(new BlockPos(0, 1, 0));
		SpawnCause cause = new SpawnCause(spawner, BestSpawner.INSTANCE.getConfig().getBuckets().get(0), player);
		SpawningContext position = new TestContext(cause, level, pos, new ArrayList<>(spawner.getInfluences()));
		try {
			CobbleSeasons.setConfigForTests(defaults);
			if (CobbleSeasons.source() == null) {
				SeasonRules.Result result = CobbleSeasons.evaluate(ice, level, pos);
				helper.assertTrue(result.equals(SeasonRules.Result.UNCHANGED), "sin mod de estaciones no debe cambiar nada: " + result);
				helper.assertTrue(position.preFilter(ice), "sin mod de estaciones no debe bloquear");
				CobbleSeasons.LOGGER.info("GAMETEST sin mod de estaciones: {} peso {} (sin cambios)", SpawnSpecies.of(ice).keys(), position.getWeight(ice));
				helper.succeed();
				return;
			}
			setSeason(helper, server, level, pos, Season.WINTER);
			float iceWinter = position.getWeight(ice);
			float neutralWinter = position.getWeight(neutral);
			setSeason(helper, server, level, pos, Season.SUMMER);
			float iceSummer = position.getWeight(ice);
			float neutralSummer = position.getWeight(neutral);
			CobbleSeasons.LOGGER.info("GAMETEST {} ({}): peso hielo {} invierno / {} verano; {} sin temporada {} / {}",
					SpawnSpecies.of(ice).keys(), CobbleSeasons.source().displayName(), iceWinter, iceSummer,
					SpawnSpecies.of(neutral).keys(), neutralWinter, neutralSummer);
			helper.assertTrue(iceWinter > iceSummer, "hielo: invierno " + iceWinter + " debe ser mayor que verano " + iceSummer);
			helper.assertTrue(Math.abs(iceWinter / iceSummer - 5F) < 0.01F, "hielo: invierno/verano debe ser 2.5/0.5 = 5, es " + iceWinter / iceSummer);
			helper.assertTrue(neutralWinter == neutralSummer, "sin temporada no debe cambiar: " + neutralWinter + " / " + neutralSummer);

			SeasonsConfig block = SeasonsConfig.defaults();
			block.offSeasonMode = SeasonsConfig.OffSeasonMode.BLOCK;
			CobbleSeasons.setConfigForTests(block);
			helper.assertTrue(!position.preFilter(ice), "modo block: el hielo no debe aparecer en verano");
			setSeason(helper, server, level, pos, Season.WINTER);
			helper.assertTrue(position.preFilter(ice), "modo block: el hielo sí aparece en invierno");
		} finally {
			CobbleSeasons.setConfigForTests(original);
		}
		helper.succeed();
	}

	private static SpawnDetail find(SeasonsConfig config, Predicate<List<String>> types) {
		for (SpawnDetail detail : CobblemonSpawnPools.WORLD_SPAWN_POOL.getDetails()) {
			SpawnSpecies.Info info = SpawnSpecies.of(detail);
			if (info != null && detail.getWeight() > 0F && types.test(info.types())
					&& info.keys().stream().noneMatch(config.speciesSeasons::containsKey)) {
				return detail;
			}
		}
		return null;
	}

	private static void setSeason(GameTestHelper helper, MinecraftServer server, ServerLevel level, BlockPos pos, Season season) {
		// Serene Seasons pide una subestación (mid_winter); Fabric Seasons la estación (winter, fall).
		String name = "fabric_seasons".equals(CobbleSeasons.source().id())
				? (season == Season.AUTUMN ? "fall" : season.id())
				: "mid_" + season.id();
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "season set " + name);
		Season now = CobbleSeasons.seasonAt(level, pos);
		helper.assertTrue(now == season, "/season set " + name + " no ha cambiado la estación (ahora " + now + ")");
	}
}
