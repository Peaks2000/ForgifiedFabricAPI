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

package net.fabricmc.fabric.mixin.transfer;

import java.util.Optional;

import net.neoforged.neoforge.common.SoundAction;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.common.extensions.IFluidExtension;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributeHandler;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.impl.transfer.fluid.FluidVariantCache;
import net.fabricmc.fabric.impl.transfer.fluid.FluidVariantImpl;

/**
 * <ul>
 *     <li>Cache the FluidVariant with a null tag inside each Fluid directly.</li>
 *     <li>Automatically uses the correct bucket filling sound for
 *     fluid attributes handlers overriding {@link FluidVariantAttributeHandler#getEmptySound}.</li>
 *     <li>Exposes attributes registered using {@link FluidVariantAttributes} to NeoForge.</li>
 * </ul>
 */
@Mixin(Fluid.class)
abstract class FluidMixin implements FluidVariantCache, IFluidExtension {
	@Unique
	@SuppressWarnings("ConstantConditions")
	private final FluidVariant cachedFluidVariant = new FluidVariantImpl((Fluid) (Object) this, DataComponentPatch.EMPTY);

	@Override
	public FluidVariant fabric_getCachedFluidVariant() {
		return cachedFluidVariant;
	}

	@Inject(
			method = "getPickupSound",
			at = @At("HEAD"),
			cancellable = true
	)
	public void hookGetBucketFillSound(CallbackInfoReturnable<Optional<SoundEvent>> cir) {
		Fluid fluid = (Fluid) (Object) this;
		Optional<SoundEvent> sound = FluidVariantAttributes.getHandlerOrDefault(fluid).getFillSound(FluidVariant.of(fluid));

		if (sound.isPresent()) {
			cir.setReturnValue(sound);
		}
	}

	@Unique
	private @Nullable FluidVariantAttributeHandler fabric_getAttributes() {
		Fluid fluid = (Fluid) (Object) this;
		return fluid == Fluids.WATER || fluid == Fluids.LAVA ? null : FluidVariantAttributes.getHandler(fluid);
	}

	@Override
	public Component getDescription() {
		FluidVariantAttributeHandler handler = fabric_getAttributes();
		return handler != null ? handler.getName(FluidVariant.of((Fluid) (Object) this)) : IFluidExtension.super.getDescription();
	}

	@Override
	public @Nullable SoundEvent getSound(SoundAction action) {
		FluidVariantAttributeHandler handler = fabric_getAttributes();

		if (handler != null && action == SoundActions.BUCKET_EMPTY) {
			return handler.getEmptySound(FluidVariant.of((Fluid) (Object) this)).orElse(null);
		}

		return IFluidExtension.super.getSound(action);
	}

	@Override
	public int getLightEmission() {
		FluidVariantAttributeHandler handler = fabric_getAttributes();
		return handler != null ? handler.getLightEmission(FluidVariant.of((Fluid) (Object) this)) : IFluidExtension.super.getLightEmission();
	}
}
