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

package net.fabricmc.fabric.mixin.biome;

import net.neoforged.neoforge.common.world.EnvironmentAttributeMapBuilder;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.modifier.AttributeModifier;
import net.minecraft.world.level.biome.MobSpawnSettings;

@Mixin(ModifiableBiomeInfo.BiomeInfo.Builder.class)
abstract class BiomeInfoBuilderMixin {
	@Shadow
	public abstract EnvironmentAttributeMapBuilder getAttributes();

	// NeoForge normally overlays the spawn builder. An explicit Fabric set must
	// replace inherited spawns and costs, even after edits through the builder.
	@ModifyArg(method = "build", index = 1, at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/common/world/EnvironmentAttributeMapBuilder;modify(Lnet/minecraft/world/attribute/EnvironmentAttribute;Lnet/minecraft/world/attribute/modifier/AttributeModifier;Ljava/lang/Object;)Lnet/minecraft/world/attribute/EnvironmentAttributeMap$Builder;"))
	private AttributeModifier<?, ?> preserveSpawnOverride(AttributeModifier<?, ?> modifier) {
		var entry = getAttributes().get(EnvironmentAttributes.NATURAL_MOB_SPAWNS);
		return entry != null && entry.modifier() == AttributeModifier.<MobSpawnSettings>override() ? entry.modifier() : modifier;
	}
}
