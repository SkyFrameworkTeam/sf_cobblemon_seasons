package com.skyframework.cobbleseasons.gametest.fabric;

import com.skyframework.cobbleseasons.gametest.SeasonsGameTestLogic;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public final class SeasonsFabricGameTests implements FabricGameTest {
	@GameTest(template = EMPTY_STRUCTURE)
	public void influenceRegistered(GameTestHelper helper) {
		SeasonsGameTestLogic.influenceRegistered(helper);
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void iceWeighsMoreInWinter(GameTestHelper helper) {
		SeasonsGameTestLogic.iceWeighsMoreInWinter(helper);
	}
}
