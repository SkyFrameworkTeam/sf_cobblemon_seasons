package com.skyframework.cobbleseasons.core;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeasonRulesTest {
	private static final SeasonsConfig DEFAULTS = SeasonsConfig.defaults();

	private static SeasonRules.Result eval(SeasonsConfig config, Season season, List<String> types, String... keys) {
		return SeasonRules.evaluate(config, season, types, List.of(keys));
	}

	@Test
	void iceIsBoostedInWinterAndReducedInSummer() {
		assertEquals(2.5F, eval(DEFAULTS, Season.WINTER, List.of("ice"), "snorunt").multiplier(), 1e-6);
		SeasonRules.Result summer = eval(DEFAULTS, Season.SUMMER, List.of("ice"), "snorunt");
		assertTrue(summer.allowed());
		assertTrue(summer.offSeason());
		assertEquals(0.5F, summer.multiplier(), 1e-6);
	}

	@Test
	void eachSeasonBoostsItsTypes() {
		assertEquals(2F, eval(DEFAULTS, Season.SPRING, List.of("bug"), "caterpie").multiplier(), 1e-6);
		assertEquals(2F, eval(DEFAULTS, Season.SPRING, List.of("grass"), "oddish").multiplier(), 1e-6);
		assertEquals(2F, eval(DEFAULTS, Season.SUMMER, List.of("fire"), "charmander").multiplier(), 1e-6);
		assertEquals(2F, eval(DEFAULTS, Season.SUMMER, List.of("ground"), "diglett").multiplier(), 1e-6);
		assertEquals(2F, eval(DEFAULTS, Season.AUTUMN, List.of("ghost"), "gastly").multiplier(), 1e-6);
		assertEquals(2F, eval(DEFAULTS, Season.AUTUMN, List.of("dark"), "murkrow").multiplier(), 1e-6);
	}

	@Test
	void typesWithoutSeasonNeverChange() {
		for (Season season : Season.values()) {
			assertEquals(SeasonRules.Result.UNCHANGED, eval(DEFAULTS, season, List.of("water", "normal"), "rattata"));
		}
	}

	@Test
	void dualTypeUsesTheBestAndIsInSeasonIfAnyTypeIs() {
		// Hielo/Tierra (Swinub): de temporada en invierno (×2.5) y en verano (×2).
		assertEquals(2.5F, eval(DEFAULTS, Season.WINTER, List.of("ice", "ground"), "swinub").multiplier(), 1e-6);
		assertEquals(2F, eval(DEFAULTS, Season.SUMMER, List.of("ice", "ground"), "swinub").multiplier(), 1e-6);
		// En primavera ninguno de los dos: fuera de temporada.
		assertTrue(eval(DEFAULTS, Season.SPRING, List.of("ice", "ground"), "swinub").offSeason());
	}

	@Test
	void blockModeBlocksOutOfSeason() {
		SeasonsConfig config = SeasonsConfig.defaults();
		config.offSeasonMode = SeasonsConfig.OffSeasonMode.BLOCK;
		assertFalse(eval(config, Season.SUMMER, List.of("ice"), "snorunt").allowed());
		assertTrue(eval(config, Season.WINTER, List.of("ice"), "snorunt").allowed());
	}

	@Test
	void noneModeOnlyBoosts() {
		SeasonsConfig config = SeasonsConfig.defaults();
		config.offSeasonMode = SeasonsConfig.OffSeasonMode.NONE;
		assertEquals(1F, eval(config, Season.SUMMER, List.of("ice"), "snorunt").multiplier(), 1e-6);
	}

	@Test
	void speciesRuleOverridesTypesAndMatchesForms() {
		SeasonsConfig config = SeasonsConfig.fromJson(JsonParser.parseString("""
				{"speciesSeasons": {"Vulpix-Alola": {"seasons": ["winter"], "offSeason": "block"}},
				 "speciesMultipliers": {"winter": {"vulpix_alola": 3}}}
				""").getAsJsonObject(), message -> {
		});
		// sin typeMultipliers en el JSON: los tipos no hacen nada
		assertFalse(eval(config, Season.SUMMER, List.of("ice"), "vulpix_alola", "vulpix").allowed());
		assertEquals(3F, eval(config, Season.WINTER, List.of("ice"), "vulpix_alola", "vulpix").multiplier(), 1e-6);
		// el Vulpix normal no tiene regla
		assertEquals(SeasonRules.Result.UNCHANGED, eval(config, Season.SUMMER, List.of("fire"), "vulpix"));
	}

	@Test
	void disabledOrNoSeasonChangesNothing() {
		SeasonsConfig config = SeasonsConfig.defaults();
		config.enabled = false;
		assertEquals(SeasonRules.Result.UNCHANGED, eval(config, Season.WINTER, List.of("ice"), "snorunt"));
		assertEquals(SeasonRules.Result.UNCHANGED, eval(DEFAULTS, null, List.of("ice"), "snorunt"));
	}

	@Test
	void configRoundTripsThroughJson() {
		SeasonsConfig config = SeasonsConfig.defaults();
		config.offSeasonMode = SeasonsConfig.OffSeasonMode.BLOCK;
		config.offSeasonMultiplier = 0.25F;
		config.speciesSeasons.put("sandshrew_alola", new SeasonsConfig.SpeciesSeasons(List.of(Season.WINTER, Season.AUTUMN), SeasonsConfig.OffSeasonMode.REDUCE));
		JsonObject json = config.toJson();
		List<String> warnings = new ArrayList<>();
		SeasonsConfig back = SeasonsConfig.fromJson(json, warnings::add);
		assertTrue(warnings.isEmpty(), warnings.toString());
		assertEquals(json, back.toJson());
		assertEquals(Season.AUTUMN, Season.fromName("fall"));
	}

	@Test
	void unknownSeasonIsReportedNotFatal() {
		List<String> warnings = new ArrayList<>();
		SeasonsConfig.fromJson(JsonParser.parseString("{\"typeMultipliers\": {\"monsoon\": {\"water\": 2}}}").getAsJsonObject(), warnings::add);
		assertEquals(1, warnings.size());
	}
}
