/*
 * Copyright (c) 2016, 2017, 2018, 2019 FabricMC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package net.fabricmc.fabric.test.entity.event.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.test.entity.event.EntityEventTests;

public class EntitySleepGameTest {
	@GameTest
	public void sleepingDirection(GameTestHelper context) {
		var entity = context.spawn(EntityTypes.PIG, 1, 2, 1);
		context.assertTrue(entity.getBedOrientation() == null, "An awake entity has no sleeping direction");

		BlockPos bed = new BlockPos(1, 1, 1);
		context.setBlock(bed, EntityEventTests.TEST_BED);
		entity.setSleepingPos(context.absolutePos(bed));
		context.assertTrue(entity.getBedOrientation() == Direction.NORTH, "The custom bed should supply the sleeping direction");
		context.succeed();
	}
}
