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

package net.fabricmc.fabric.impl.registry.sync;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

import com.mojang.serialization.Codec;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;

import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.mixin.registry.sync.NewDatapackRegistryEventAccessor;

public final class DynamicRegistriesImpl {
	private static final List<PendingRegistry<?>> PENDING_REGISTRIES = new ArrayList<>();
	public static final Set<ResourceKey<?>> FABRIC_DYNAMIC_REGISTRY_KEYS = new HashSet<>();

	private static boolean initialized;

	private DynamicRegistriesImpl() {
	}

	public static @Unmodifiable List<RegistryDataLoader.RegistryData<?>> getAllDynamicRegistries() {
		return Stream.of(RegistryDataLoader.WORLD_REGISTRIES, RegistryDataLoader.DIMENSION_REGISTRIES, RegistryDataLoader.RELOADABLE_REGISTRIES)
				.<RegistryDataLoader.RegistryData<?>>flatMap(List::stream)
				.toList();
	}

	// NeoForge exposes live views of its registry lists, which include modded registries
	public static @Unmodifiable List<RegistryDataLoader.RegistryData<?>> getWorldRegistries() {
		return List.copyOf(RegistryDataLoader.WORLD_REGISTRIES);
	}

	public static @Unmodifiable List<RegistryDataLoader.RegistryData<?>> getReloadableRegistries() {
		return List.copyOf(RegistryDataLoader.RELOADABLE_REGISTRIES);
	}

	public static <T> void register(ResourceKey<? extends Registry<T>> key, Codec<T> serverCodec) {
		register(new PendingRegistry<>(key, serverCodec, null, false));
	}

	public static <T> void registerSynced(ResourceKey<? extends Registry<T>> key, Codec<T> serverCodec, Codec<T> clientCodec, DynamicRegistries.SyncOption... options) {
		Objects.requireNonNull(clientCodec, "Client codec cannot be null");
		Objects.requireNonNull(options, "Options cannot be null");

		register(new PendingRegistry<>(key, serverCodec, clientCodec, false));
	}

	public static <T> void registerReloadable(ResourceKey<? extends Registry<T>> key, Codec<T> serverCodec) {
		register(new PendingRegistry<>(key, serverCodec, null, true));
	}

	private static synchronized void register(PendingRegistry<?> registry) {
		Objects.requireNonNull(registry.key(), "Registry key cannot be null");
		Objects.requireNonNull(registry.serverCodec(), "Server codec cannot be null");

		if (getAllDynamicRegistries().stream().anyMatch(d -> d.key().equals(registry.key()))
				|| FABRIC_DYNAMIC_REGISTRY_KEYS.contains(registry.key())
		) {
			throw new IllegalArgumentException("Dynamic registry " + registry.key() + " has already been registered!");
		}

		FABRIC_DYNAMIC_REGISTRY_KEYS.add(registry.key());

		if (initialized) {
			NewDatapackRegistryEvent event = NewDatapackRegistryEventAccessor.create();
			registry.register(event);
			((NewDatapackRegistryEventAccessor) (Object) event).invokeProcess();
		} else {
			PENDING_REGISTRIES.add(registry);
		}
	}

	static synchronized void onNewDatapackRegistries(NewDatapackRegistryEvent event) {
		for (PendingRegistry<?> registry : PENDING_REGISTRIES) {
			registry.register(event);
		}

		PENDING_REGISTRIES.clear();
		initialized = true;
	}

	private record PendingRegistry<T>(ResourceKey<? extends Registry<T>> key, Codec<T> serverCodec, @Nullable Codec<T> networkCodec, boolean reloadable) {
		@SuppressWarnings("unchecked")
		void register(NewDatapackRegistryEvent event) {
			ResourceKey<Registry<T>> registryKey = (ResourceKey<Registry<T>>) this.key;

			if (this.reloadable) {
				event.reloadableRegistry(registryKey, this.serverCodec);
			} else {
				event.worldRegistry(registryKey, this.serverCodec, this.networkCodec);
			}
		}
	}
}
