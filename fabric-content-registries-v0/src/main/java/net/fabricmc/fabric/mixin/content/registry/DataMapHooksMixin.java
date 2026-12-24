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

package net.fabricmc.fabric.mixin.content.registry;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.neoforged.neoforge.common.DataMapHooks;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.level.block.Block;

import net.fabricmc.fabric.impl.content.registry.OxidizableBlocksRegistryImpl;

@Mixin(DataMapHooks.class)
abstract class DataMapHooksMixin {
	@ModifyReturnValue(method = "getNextOxidizedStage", at = @At("RETURN"))
	private static @Nullable Block getNextStage(@Nullable Block original, Block block) {
		return original != null ? original : OxidizableBlocksRegistryImpl.getNextStage(block);
	}

	@ModifyReturnValue(method = "getPreviousOxidizedStage", at = @At("RETURN"))
	private static @Nullable Block getPreviousStage(@Nullable Block original, Block block) {
		return original != null ? original : OxidizableBlocksRegistryImpl.getPreviousStage(block);
	}

	@ModifyReturnValue(method = "getBlockWaxed", at = @At("RETURN"))
	private static @Nullable Block getWaxed(@Nullable Block original, Block block) {
		return original != null ? original : OxidizableBlocksRegistryImpl.getWaxed(block);
	}

	@ModifyReturnValue(method = "getBlockUnwaxed", at = @At("RETURN"))
	private static @Nullable Block getUnwaxed(@Nullable Block original, Block block) {
		return original != null ? original : OxidizableBlocksRegistryImpl.getUnwaxed(block);
	}
}
