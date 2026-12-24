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

package net.fabricmc.fabric.impl.content.registry;

import java.util.Objects;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import org.jspecify.annotations.Nullable;

import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringCopperCollection;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

import net.fabricmc.fabric.impl.item.BlockTransformerHelperImpl;

public final class OxidizableBlocksRegistryImpl {
	// NeoForge ignores the vanilla maps in favor of its data maps
	private static final BiMap<Block, Block> NEXT_STAGES = HashBiMap.create();
	private static final BiMap<Block, Block> WAXED = HashBiMap.create();

	private OxidizableBlocksRegistryImpl() {
	}

	public static void registerNextStage(Block from, Block to) {
		Objects.requireNonNull(from, "Oxidizable block cannot be null!");
		Objects.requireNonNull(to, "Oxidizable block cannot be null!");
		WeatheringCopper.NEXT_BY_BLOCK.get().put(from, to);
		NEXT_STAGES.put(from, to);
		// Fix #4371
		refreshRandomTickCache(from);
		refreshRandomTickCache(to);

		BlockTransformerHelperImpl.registerOxidationScraping(BlockPredicate.matchesBlocks(to), BlockStateProvider.of(from));
	}

	public static void registerWaxable(Block unwaxed, Block waxed) {
		Objects.requireNonNull(unwaxed, "Unwaxed block cannot be null!");
		Objects.requireNonNull(waxed, "Waxed block cannot be null!");
		HoneycombItem.WAXABLES.get().put(unwaxed, waxed);
		WAXED.put(unwaxed, waxed);

		BlockTransformerHelperImpl.registerWaxScraping(BlockPredicate.matchesBlocks(waxed), BlockStateProvider.of(unwaxed));
	}

	public static void registerWeatheringCopperBlocks(WeatheringCopperCollection<Block> copperBlocks) {
		Objects.requireNonNull(copperBlocks, "copperBlocks cannot be null!");
		copperBlocks.weathering().progressMapping(OxidizableBlocksRegistryImpl::registerNextStage);
		copperBlocks.zipUnwaxedWaxed(OxidizableBlocksRegistryImpl::registerWaxable);
	}

	public static @Nullable Block getNextStage(Block block) {
		return NEXT_STAGES.get(block);
	}

	public static @Nullable Block getPreviousStage(Block block) {
		return NEXT_STAGES.inverse().get(block);
	}

	public static @Nullable Block getWaxed(Block block) {
		return WAXED.get(block);
	}

	public static @Nullable Block getUnwaxed(Block block) {
		return WAXED.inverse().get(block);
	}

	private static void refreshRandomTickCache(Block block) {
		block.getStateDefinition().getPossibleStates().forEach(state -> ((RandomTickCacheRefresher) state).fabric_api$refreshRandomTickCache());
	}

	public interface RandomTickCacheRefresher {
		void fabric_api$refreshRandomTickCache();
	}
}
