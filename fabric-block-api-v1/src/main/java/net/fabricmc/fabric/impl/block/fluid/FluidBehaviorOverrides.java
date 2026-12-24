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

package net.fabricmc.fabric.impl.block.fluid;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import net.minecraft.world.level.material.Fluid;

import net.fabricmc.fabric.api.block.v1.fluid.FabricFluid;

/**
 * Finds out whether a fluid class overrides any of the methods in {@link FabricFluid}.
 */
public final class FluidBehaviorOverrides {
	private static final List<Method> METHODS = Arrays.stream(FabricFluid.class.getMethods())
			.filter(Method::isDefault)
			.toList();

	private static final ClassValue<Boolean> OVERRIDES = new ClassValue<>() {
		@Override
		protected Boolean computeValue(Class<?> type) {
			return Stream.<Class<?>>iterate(type, c -> c != null && c != Fluid.class, Class::getSuperclass)
					.anyMatch(FluidBehaviorOverrides::declaresAny);
		}
	};

	public static boolean isPresent(Class<?> fluidClass) {
		return OVERRIDES.get(fluidClass);
	}

	private static boolean declaresAny(Class<?> cls) {
		for (Method method : METHODS) {
			try {
				cls.getDeclaredMethod(method.getName(), method.getParameterTypes());
				return true;
			} catch (NoSuchMethodException ignored) {
				// Not overridden
			}
		}

		return false;
	}

	private FluidBehaviorOverrides() {
	}
}
