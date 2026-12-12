package com.skyframework.cobbleseasons;

import com.cobblemon.mod.common.api.spawning.SpawnBucket;
import com.cobblemon.mod.common.api.spawning.context.SpawningContext;
import com.cobblemon.mod.common.api.spawning.context.calculators.SpawningContextCalculator;
import com.cobblemon.mod.common.api.spawning.detail.SpawnAction;
import com.cobblemon.mod.common.api.spawning.detail.SpawnDetail;
import com.cobblemon.mod.common.api.spawning.influence.SpawningInfluence;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

/**
 * Influencia de spawn de Cobblemon 1.5.x: bloquea o multiplica el peso según la estación. Sin estado.
 * En 1.5.x la interfaz no tiene métodos por defecto en Java, así que se implementan todos.
 */
public final class SeasonalInfluence implements SpawningInfluence {
	public static final SeasonalInfluence INSTANCE = new SeasonalInfluence();

	private SeasonalInfluence() {
	}

	@Override
	public boolean affectSpawnable(SpawnDetail detail, SpawningContext context) {
		return CobbleSeasons.evaluate(detail, context.getWorld(), context.getPosition()).allowed();
	}

	@Override
	public float affectWeight(SpawnDetail detail, SpawningContext context, float weight) {
		return weight * CobbleSeasons.evaluate(detail, context.getWorld(), context.getPosition()).multiplier();
	}

	@Override
	public boolean isExpired() {
		return false;
	}

	@Override
	public void affectAction(SpawnAction<?> action) {
	}

	@Override
	public void affectSpawn(Entity entity) {
	}

	@Override
	public float affectBucketWeight(SpawnBucket bucket, float weight) {
		return weight;
	}

	@Override
	public boolean isAllowedPosition(ServerLevel level, BlockPos pos, SpawningContextCalculator<?, ?> calculator) {
		return true;
	}
}
