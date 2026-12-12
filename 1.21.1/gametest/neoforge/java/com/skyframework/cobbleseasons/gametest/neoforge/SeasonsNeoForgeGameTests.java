package com.skyframework.cobbleseasons.gametest.neoforge;

import com.skyframework.cobbleseasons.gametest.SeasonsGameTestLogic;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("sf_cobblemon_seasons")
@PrefixGameTestTemplate(false)
public final class SeasonsNeoForgeGameTests {
	@GameTest(template = "empty")
	public static void influenceRegistered(GameTestHelper helper) {
		SeasonsGameTestLogic.influenceRegistered(helper);
	}

	@GameTest(template = "empty")
	public static void iceWeighsMoreInWinter(GameTestHelper helper) {
		SeasonsGameTestLogic.iceWeighsMoreInWinter(helper);
	}
}
