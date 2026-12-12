package com.skyframework.cobbleseasons;

import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.spawning.detail.PokemonHerdSpawnDetail;
import com.cobblemon.mod.common.api.spawning.detail.PokemonSpawnDetail;
import com.cobblemon.mod.common.api.spawning.detail.SpawnDetail;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.pokemon.FormData;
import com.cobblemon.mod.common.pokemon.Species;
import com.skyframework.cobbleseasons.core.SeasonsConfig;

import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/** Especie, forma y tipos de un spawn de Cobblemon (1.8.x), con caché por detalle de spawn. */
public final class SpawnSpecies {
	public record Info(List<String> types, List<String> keys) {
	}

	private static final Info NONE = new Info(List.of(), List.of());
	private static final Map<SpawnDetail, Info> CACHE = new WeakHashMap<>();

	private SpawnSpecies() {
	}

	/** null si el spawn no es de un Pokémon (NPC, vacío) o la especie no existe. */
	public static Info of(SpawnDetail detail) {
		Info info;
		synchronized (CACHE) {
			info = CACHE.get(detail);
		}
		if (info == null) {
			info = resolve(detail);
			synchronized (CACHE) {
				CACHE.put(detail, info);
			}
		}
		return info == NONE ? null : info;
	}

	public static void clearCache() {
		synchronized (CACHE) {
			CACHE.clear();
		}
	}

	private static Info resolve(SpawnDetail detail) {
		PokemonProperties properties = null;
		if (detail instanceof PokemonSpawnDetail pokemon) {
			properties = pokemon.getPokemon();
		} else if (detail instanceof PokemonHerdSpawnDetail herd && !herd.getHerdablePokemon().isEmpty()) {
			PokemonHerdSpawnDetail.Herdable chosen = herd.getHerdablePokemon().get(0);
			for (PokemonHerdSpawnDetail.Herdable herdable : herd.getHerdablePokemon()) {
				if (herdable.isLeader()) {
					chosen = herdable;
					break;
				}
			}
			properties = chosen.getPokemon();
		}
		Info info = properties == null ? null : fromProperties(properties);
		return info == null ? NONE : info;
	}

	public static Info fromProperties(PokemonProperties properties) {
		String speciesName = properties.getSpecies();
		if (speciesName == null || speciesName.isBlank() || speciesName.equalsIgnoreCase("random")) {
			return null;
		}
		Species species = speciesName.contains(":")
				? PokemonSpecies.INSTANCE.getByIdentifier(ResourceLocation.parse(speciesName.toLowerCase(Locale.ROOT)))
				: PokemonSpecies.INSTANCE.getByName(speciesName.toLowerCase(Locale.ROOT));
		if (species == null) {
			return null;
		}
		FormData form = null;
		if (properties.getForm() != null) {
			for (FormData candidate : species.getForms()) {
				if (candidate.getName().equalsIgnoreCase(properties.getForm())
						|| SeasonsConfig.normalizeKey(candidate.getName()).equals(SeasonsConfig.normalizeKey(properties.getForm()))) {
					form = candidate;
					break;
				}
			}
		}
		if (form == null) {
			form = species.getForm(properties.getAspects());
		}
		List<String> types = new ArrayList<>(2);
		for (ElementalType type : form.getTypes()) {
			types.add(type.getName().toLowerCase(Locale.ROOT));
		}
		String speciesKey = SeasonsConfig.normalizeKey(species.getResourceIdentifier().getPath());
		List<String> keys = new ArrayList<>(2);
		if (form != species.getStandardForm()) {
			keys.add(speciesKey + "_" + SeasonsConfig.normalizeKey(form.getName()));
		}
		keys.add(speciesKey);
		return new Info(List.copyOf(types), List.copyOf(keys));
	}
}
