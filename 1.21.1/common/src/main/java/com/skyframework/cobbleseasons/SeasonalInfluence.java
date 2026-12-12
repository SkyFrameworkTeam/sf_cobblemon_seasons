package com.skyframework.cobbleseasons;

import com.cobblemon.mod.common.api.spawning.detail.SpawnDetail;
import com.cobblemon.mod.common.api.spawning.influence.SpawningInfluence;
import com.cobblemon.mod.common.api.spawning.position.SpawnablePosition;

/** Influencia de spawn de Cobblemon 1.8.x: bloquea o multiplica el peso según la estación. Sin estado. */
public final class SeasonalInfluence implements SpawningInfluence {
	public static final SeasonalInfluence INSTANCE = new SeasonalInfluence();

	private SeasonalInfluence() {
	}

	@Override
	public boolean affectSpawnable(SpawnDetail detail, SpawnablePosition position) {
		return CobbleSeasons.evaluate(detail, position.getWorld(), position.getPosition()).allowed();
	}

	@Override
	public float affectWeight(SpawnDetail detail, SpawnablePosition position, float weight) {
		return weight * CobbleSeasons.evaluate(detail, position.getWorld(), position.getPosition()).multiplier();
	}
}
