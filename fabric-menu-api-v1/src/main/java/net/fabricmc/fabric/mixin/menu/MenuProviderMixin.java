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

package net.fabricmc.fabric.mixin.menu;

import net.neoforged.neoforge.common.extensions.IMenuProviderExtension;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.fabricmc.fabric.api.menu.v1.FabricMenuProvider;

@Mixin(MenuProvider.class)
interface MenuProviderMixin extends IMenuProviderExtension, FabricMenuProvider {
	@Override
	default boolean shouldTriggerClientSideContainerClosingOnOpen() {
		return shouldCloseCurrentScreen();
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	default void writeClientSideData(ServerPlayer player, AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
		if (this instanceof ExtendedMenuProvider<?> extendedProvider && menu.getType() instanceof ExtendedMenuType extendedType) {
			// NeoForge ignores empty data, which would prevent the menu from being opened with codecs that do not write anything
			buffer.writeBoolean(true);
			extendedType.getStreamCodec().encode(buffer, extendedProvider.getScreenOpeningData(player));
		} else {
			IMenuProviderExtension.super.writeClientSideData(player, menu, buffer);
		}
	}
}
