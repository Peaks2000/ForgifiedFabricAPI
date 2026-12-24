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

package net.fabricmc.fabric.mixin.command.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;

import net.fabricmc.fabric.impl.command.client.ClientCommandInternals;

@Mixin(ClientCommonPacketListenerImpl.class)
abstract class ClientCommonPacketListenerImplMixin {
	// NeoForge creates a new SuggestionBox after merging client commands
	@ModifyExpressionValue(method = "handleCommands", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/client/ClientCommandHandler;mergeServerCommands(Lnet/minecraft/network/protocol/common/ClientCommonPacketListener;Lnet/minecraft/network/protocol/game/ClientboundCommandsPacket;)Lnet/minecraft/commands/SuggestionBox;"))
	private SuggestionBox storePacket(SuggestionBox original, @Local(argsOnly = true) ClientboundCommandsPacket packet) {
		((ClientCommandInternals.LastReceivedCommandsPacketAccessor) (Object) original).fabric_api$setLastReceivedCommandsPacket(packet);
		return original;
	}
}
