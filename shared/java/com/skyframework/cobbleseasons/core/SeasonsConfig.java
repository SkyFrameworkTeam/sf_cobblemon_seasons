package com.skyframework.cobbleseasons.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/**
 * config/sf_cobblemon_seasons.json. Las claves que empiezan por "//" son comentarios y se reescriben en cada carga.
 * Código idéntico en 1.20.1 y 1.21.1.
 */
public final class SeasonsConfig {
	public static final String FILE_NAME = "sf_cobblemon_seasons.json";
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	/** Qué hacer con un Pokémon fuera de su temporada. */
	public enum OffSeasonMode {
		/** Multiplica su peso por {@link #offSeasonMultiplier}. */
		REDUCE,
		/** No aparece. */
		BLOCK,
		/** Sin cambios fuera de temporada (solo se aplican los multiplicadores de su estación). */
		NONE;

		static OffSeasonMode parse(String value, OffSeasonMode fallback) {
			if (value == null) {
				return fallback;
			}
			try {
				return valueOf(value.trim().toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException e) {
				return fallback;
			}
		}
	}

	/** Regla de una especie concreta: solo es "de temporada" en estas estaciones. */
	public static final class SpeciesSeasons {
		public final List<Season> seasons;
		public final OffSeasonMode offSeason;

		public SpeciesSeasons(List<Season> seasons, OffSeasonMode offSeason) {
			this.seasons = List.copyOf(seasons);
			this.offSeason = offSeason;
		}
	}

	public boolean enabled = true;
	/** auto | serene_seasons | fabric_seasons */
	public String seasonSource = "auto";
	public OffSeasonMode offSeasonMode = OffSeasonMode.REDUCE;
	public float offSeasonMultiplier = 0.5F;
	/** Estación → tipo (ice, fire…) → multiplicador. */
	public final Map<Season, Map<String, Float>> typeMultipliers = new EnumMap<>(Season.class);
	/** Estación → especie o especie_forma (vulpix, vulpix_alola) → multiplicador. */
	public final Map<Season, Map<String, Float>> speciesMultipliers = new EnumMap<>(Season.class);
	/** Especie o especie_forma → estaciones en las que es de temporada. */
	public final Map<String, SpeciesSeasons> speciesSeasons = new LinkedHashMap<>();

	public static SeasonsConfig defaults() {
		SeasonsConfig config = new SeasonsConfig();
		for (Season season : Season.values()) {
			config.typeMultipliers.put(season, new LinkedHashMap<>());
			config.speciesMultipliers.put(season, new LinkedHashMap<>());
		}
		config.typeMultipliers.get(Season.WINTER).put("ice", 2.5F);
		config.typeMultipliers.get(Season.SPRING).put("bug", 2.0F);
		config.typeMultipliers.get(Season.SPRING).put("grass", 2.0F);
		config.typeMultipliers.get(Season.SUMMER).put("fire", 2.0F);
		config.typeMultipliers.get(Season.SUMMER).put("ground", 2.0F);
		config.typeMultipliers.get(Season.AUTUMN).put("ghost", 2.0F);
		config.typeMultipliers.get(Season.AUTUMN).put("dark", 2.0F);
		return config;
	}

	/** Lee el archivo (o crea uno con los valores por defecto) y lo reescribe con comentarios y claves normalizadas. */
	public static SeasonsConfig load(Path configDir, Consumer<String> warn) {
		Path file = configDir.resolve(FILE_NAME);
		SeasonsConfig config = defaults();
		if (Files.exists(file)) {
			try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
				JsonObject root = GSON.fromJson(reader, JsonObject.class);
				if (root != null) {
					config = fromJson(root, warn);
				}
			} catch (IOException | RuntimeException e) {
				warn.accept("No se pudo leer " + file + " (" + e.getMessage() + "): valores por defecto");
				config = defaults();
			}
		}
		try {
			Files.createDirectories(configDir);
			Files.writeString(file, GSON.toJson(config.toJson()), StandardCharsets.UTF_8);
		} catch (IOException e) {
			warn.accept("No se pudo escribir " + file + ": " + e.getMessage());
		}
		return config;
	}

	public static SeasonsConfig fromJson(JsonObject root, Consumer<String> warn) {
		SeasonsConfig config = new SeasonsConfig();
		for (Season season : Season.values()) {
			config.typeMultipliers.put(season, new LinkedHashMap<>());
			config.speciesMultipliers.put(season, new LinkedHashMap<>());
		}
		if (root.has("enabled")) {
			config.enabled = root.get("enabled").getAsBoolean();
		}
		if (root.has("seasonSource")) {
			config.seasonSource = root.get("seasonSource").getAsString().trim().toLowerCase(Locale.ROOT);
		}
		if (root.has("offSeasonMode")) {
			config.offSeasonMode = OffSeasonMode.parse(root.get("offSeasonMode").getAsString(), OffSeasonMode.REDUCE);
		}
		if (root.has("offSeasonMultiplier")) {
			config.offSeasonMultiplier = clamp(root.get("offSeasonMultiplier").getAsFloat());
		}
		readSeasonMap(root, "typeMultipliers", config.typeMultipliers, warn);
		readSeasonMap(root, "speciesMultipliers", config.speciesMultipliers, warn);
		if (root.has("speciesSeasons") && root.get("speciesSeasons").isJsonObject()) {
			for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("speciesSeasons").entrySet()) {
				if (entry.getKey().startsWith("//") || !entry.getValue().isJsonObject()) {
					continue;
				}
				JsonObject rule = entry.getValue().getAsJsonObject();
				List<Season> seasons = new ArrayList<>();
				if (rule.has("seasons")) {
					for (JsonElement element : rule.getAsJsonArray("seasons")) {
						Season season = Season.fromName(element.getAsString());
						if (season == null) {
							warn.accept("speciesSeasons." + entry.getKey() + ": estación desconocida '" + element.getAsString() + "'");
						} else {
							seasons.add(season);
						}
					}
				}
				OffSeasonMode mode = OffSeasonMode.parse(rule.has("offSeason") ? rule.get("offSeason").getAsString() : null, OffSeasonMode.BLOCK);
				config.speciesSeasons.put(normalizeKey(entry.getKey()), new SpeciesSeasons(seasons, mode));
			}
		}
		return config;
	}

	private static void readSeasonMap(JsonObject root, String key, Map<Season, Map<String, Float>> target, Consumer<String> warn) {
		if (!root.has(key) || !root.get(key).isJsonObject()) {
			return;
		}
		for (Map.Entry<String, JsonElement> seasonEntry : root.getAsJsonObject(key).entrySet()) {
			if (seasonEntry.getKey().startsWith("//") || !seasonEntry.getValue().isJsonObject()) {
				continue;
			}
			Season season = Season.fromName(seasonEntry.getKey());
			if (season == null) {
				warn.accept(key + ": estación desconocida '" + seasonEntry.getKey() + "'");
				continue;
			}
			for (Map.Entry<String, JsonElement> entry : seasonEntry.getValue().getAsJsonObject().entrySet()) {
				if (!entry.getKey().startsWith("//")) {
					target.get(season).put(normalizeKey(entry.getKey()), clamp(entry.getValue().getAsFloat()));
				}
			}
		}
	}

	public JsonObject toJson() {
		JsonObject out = new JsonObject();
		out.addProperty("//enabled", "false = el mod no toca ningún spawn.");
		out.addProperty("enabled", enabled);
		out.addProperty("//seasonSource", "auto (Serene Seasons y, si no está, Fabric Seasons), serene_seasons o fabric_seasons.");
		out.addProperty("seasonSource", seasonSource);
		out.addProperty("//offSeasonMode", "Pokémon fuera de temporada: reduce (peso × offSeasonMultiplier), block (no aparecen) o none.");
		out.addProperty("offSeasonMode", offSeasonMode.name().toLowerCase(Locale.ROOT));
		out.addProperty("//offSeasonMultiplier", "Solo con offSeasonMode = reduce. 0.5 = la mitad de probabilidad.");
		out.addProperty("offSeasonMultiplier", offSeasonMultiplier);
		out.addProperty("//typeMultipliers", "Estación → tipo → multiplicador del peso. Un tipo que sube en alguna estación está 'fuera de temporada' en las demás. Con dos tipos se usa el mayor.");
		out.add("typeMultipliers", seasonMapJson(typeMultipliers));
		out.addProperty("//speciesMultipliers", "Estación → especie (vulpix) o especie_forma (vulpix_alola) → multiplicador. Se multiplica por el de tipo.");
		out.add("speciesMultipliers", seasonMapJson(speciesMultipliers));
		out.addProperty("//speciesSeasons", "Especie o especie_forma → {seasons: [...], offSeason: block|reduce|none}. Ejemplo: \"vulpix_alola\": {\"seasons\": [\"winter\"], \"offSeason\": \"block\"} = solo en invierno. Manda sobre la regla de tipos.");
		JsonObject species = new JsonObject();
		for (Map.Entry<String, SpeciesSeasons> entry : speciesSeasons.entrySet()) {
			JsonObject rule = new JsonObject();
			JsonArray seasons = new JsonArray();
			entry.getValue().seasons.forEach(season -> seasons.add(new JsonPrimitive(season.id())));
			rule.add("seasons", seasons);
			rule.addProperty("offSeason", entry.getValue().offSeason.name().toLowerCase(Locale.ROOT));
			species.add(entry.getKey(), rule);
		}
		out.add("speciesSeasons", species);
		return out;
	}

	private static JsonObject seasonMapJson(Map<Season, Map<String, Float>> map) {
		JsonObject out = new JsonObject();
		for (Season season : Season.values()) {
			JsonObject inner = new JsonObject();
			map.getOrDefault(season, Map.of()).forEach(inner::addProperty);
			out.add(season.id(), inner);
		}
		return out;
	}

	/** "cobblemon:Vulpix-Alola" → "vulpix_alola". */
	public static String normalizeKey(String key) {
		String out = key.trim().toLowerCase(Locale.ROOT);
		int colon = out.indexOf(':');
		if (colon >= 0) {
			out = out.substring(colon + 1);
		}
		return out.replace('-', '_').replace(' ', '_');
	}

	private static float clamp(float value) {
		return Float.isFinite(value) ? Math.max(0F, value) : 1F;
	}
}
