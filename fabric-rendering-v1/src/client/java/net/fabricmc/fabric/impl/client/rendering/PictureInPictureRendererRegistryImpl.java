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

package net.fabricmc.fabric.impl.client.rendering;

import java.util.ArrayList;
import java.util.List;

import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import net.neoforged.neoforge.client.gui.PictureInPictureRendererRegistration;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry.Context;

public final class PictureInPictureRendererRegistryImpl {
	private static final List<PictureInPictureRendererRegistry.Factory> FACTORIES = new ArrayList<>();
	private static final List<PictureInPictureRendererRegistration<?>> REGISTRATIONS = new ArrayList<>();
	private static boolean frozen;

	private PictureInPictureRendererRegistryImpl() {
	}

	public static void register(PictureInPictureRendererRegistry.Factory factory) {
		if (frozen) {
			throw new IllegalStateException("Too late to register, GuiRenderer has already been initialized.");
		}

		FACTORIES.add(factory);
	}

	public static void apply(RegisterPictureInPictureRenderersEvent event) {
		frozen = true;
		REGISTRATIONS.clear();
		Context context = new ContextImpl(Minecraft.getInstance());

		for (PictureInPictureRendererRegistry.Factory factory : FACTORIES) {
			// Fabric factories expose their state class only through a renderer instance.
			try (PictureInPictureRenderer<?> renderer = factory.createRenderer(context)) {
				register(event, renderer.getRenderStateClass(), factory, context);
			}
		}
	}

	@SuppressWarnings("unchecked")
	private static <T extends PictureInPictureRenderState> void register(RegisterPictureInPictureRenderersEvent event, Class<T> type, PictureInPictureRendererRegistry.Factory factory, Context context) {
		var registration = new PictureInPictureRendererRegistration<>(type, () -> (PictureInPictureRenderer<T>) factory.createRenderer(context));
		event.register(type, registration.factory());
		REGISTRATIONS.add(registration);
	}

	// Only the main GuiRenderer gathers factories through NeoForge's registration event.
	public static List<PictureInPictureRendererRegistration<?>> includeFabricRenderers(List<PictureInPictureRendererRegistration<?>> factories) {
		if (REGISTRATIONS.isEmpty()) {
			return factories;
		}

		var result = new ArrayList<>(factories);

		for (var registration : REGISTRATIONS) {
			if (factories.stream().noneMatch(existing -> existing.stateClass() == registration.stateClass())) {
				result.add(registration);
			}
		}

		return result;
	}

	public record ContextImpl(Minecraft minecraft) implements PictureInPictureRendererRegistry.Context {
	}
}
