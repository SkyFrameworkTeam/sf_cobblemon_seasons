package com.skyframework.cobbleseasons;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.skyframework.cobbleseasons.core.Season;
import com.skyframework.cobbleseasons.core.SeasonsConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;

import java.util.Locale;
import java.util.Map;

/**
 * /cobbleseasons info  — estación actual y multiplicadores activos (cualquiera).
 * /cobbleseasons reload — relee config/sf_cobblemon_seasons.json (permiso 2).
 * Textos traducibles con texto de respaldo en inglés (clientes sin el mod).
 */
public final class SeasonsCommand {
	private SeasonsCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("cobbleseasons")
				.then(Commands.literal("info").executes(SeasonsCommand::info))
				.then(Commands.literal("reload").requires(source -> source.hasPermission(2)).executes(context -> {
					CobbleSeasons.reload();
					context.getSource().sendSuccess(() -> tr("sf_cobblemon_seasons.command.reloaded", "Cobblemon Seasons config reloaded"), true);
					return 1;
				})));
	}

	private static int info(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		SeasonSource seasonSource = CobbleSeasons.source();
		SeasonsConfig config = CobbleSeasons.config();
		if (seasonSource == null) {
			source.sendSuccess(() -> tr("sf_cobblemon_seasons.command.no_source",
					"No season mod (Serene Seasons / Fabric Seasons): spawns are not changed").withStyle(ChatFormatting.YELLOW), false);
			return 0;
		}
		ServerLevel level = source.getLevel();
		BlockPos pos = BlockPos.containing(source.getPosition());
		Season season = CobbleSeasons.seasonAt(level, pos);
		if (!config.enabled) {
			source.sendSuccess(() -> tr("sf_cobblemon_seasons.command.disabled", "Disabled in the config").withStyle(ChatFormatting.YELLOW), false);
			return 0;
		}
		if (season == null) {
			source.sendSuccess(() -> tr("sf_cobblemon_seasons.command.no_season_here",
					"There are no seasons here (tropical biome or dimension without seasons, %s): spawns are not changed", seasonSource.displayName()).withStyle(ChatFormatting.YELLOW), false);
			return 0;
		}
		source.sendSuccess(() -> tr("sf_cobblemon_seasons.command.season", "Season: %s (%s)",
				seasonName(season).withStyle(ChatFormatting.AQUA), seasonSource.displayName()), false);
		String mode = config.offSeasonMode.name().toLowerCase(Locale.ROOT);
		source.sendSuccess(() -> tr("sf_cobblemon_seasons.command.mode", "Out of season: %s (×%s)",
				tr("sf_cobblemon_seasons.mode." + mode, mode), format(config.offSeasonMultiplier)), false);
		source.sendSuccess(() -> tr("sf_cobblemon_seasons.command.types", "Types: %s",
				list(config.typeMultipliers.getOrDefault(season, Map.of()), true)), false);
		source.sendSuccess(() -> tr("sf_cobblemon_seasons.command.species", "Species: %s",
				list(config.speciesMultipliers.getOrDefault(season, Map.of()), false)), false);
		if (!config.speciesSeasons.isEmpty()) {
			StringBuilder only = new StringBuilder();
			config.speciesSeasons.forEach((key, rule) -> {
				if (only.length() > 0) {
					only.append(", ");
				}
				boolean inSeason = rule.seasons.isEmpty() || rule.seasons.contains(season);
				only.append(key).append(inSeason ? " ✔" : " ✘ (" + rule.offSeason.name().toLowerCase(Locale.ROOT) + ")");
			});
			source.sendSuccess(() -> tr("sf_cobblemon_seasons.command.species_seasons", "Species with their own season: %s", only.toString()), false);
		}
		return 1;
	}

	private static MutableComponent list(Map<String, Float> values, boolean types) {
		if (values.isEmpty()) {
			return tr("sf_cobblemon_seasons.command.none", "none");
		}
		MutableComponent out = Component.empty();
		boolean first = true;
		for (Map.Entry<String, Float> entry : values.entrySet()) {
			if (!first) {
				out.append(", ");
			}
			first = false;
			Component name = types ? tr("cobblemon.type." + entry.getKey(), entry.getKey()) : Component.literal(entry.getKey());
			out.append(Component.empty().append(name).append(" ×" + format(entry.getValue())).withStyle(ChatFormatting.GREEN));
		}
		return out;
	}

	private static MutableComponent seasonName(Season season) {
		String fallback = season.id().substring(0, 1).toUpperCase(Locale.ROOT) + season.id().substring(1);
		return tr("sf_cobblemon_seasons.season." + season.id(), fallback);
	}

	private static String format(float value) {
		return value == Math.rint(value) ? String.valueOf((int) value) : String.valueOf(value);
	}

	private static MutableComponent tr(String key, String fallback, Object... args) {
		return Component.translatableWithFallback(key, fallback, args);
	}
}
