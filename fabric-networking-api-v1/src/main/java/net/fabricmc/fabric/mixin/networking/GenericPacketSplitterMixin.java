package net.fabricmc.fabric.mixin.networking;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.neoforged.neoforge.network.filters.GenericPacketSplitter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.network.PacketEncoder;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;

import net.fabricmc.fabric.impl.networking.PayloadTypeRegistryImpl;
import net.fabricmc.fabric.impl.networking.splitter.FabricPacketSplitter;

@Mixin(GenericPacketSplitter.class)
abstract class GenericPacketSplitterMixin {
	// NeoForge assumes compression will shrink an 8 MiB packet into a VarInt21 frame.
	// Incompressible Fabric payloads need the same smaller limit for both the split
	// decision and the size of each part. Leave room for framing and zlib overhead.
	@ModifyExpressionValue(method = "encode(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;Ljava/util/List;)V", at = {
			@At(value = "INVOKE", target = "Lnet/neoforged/neoforge/network/filters/GenericPacketSplitter$SizeLimits;packet()I"),
			@At(value = "INVOKE", target = "Lnet/neoforged/neoforge/network/filters/GenericPacketSplitter$SizeLimits;part()I")
	})
	private int limitFabricPayloadSize(int original, @Local(argsOnly = true) Packet<?> packet, @Local PacketEncoder<?> encoder) {
		var payload = switch (packet) {
		case ClientboundCustomPayloadPacket clientbound -> clientbound.payload();
		case ServerboundCustomPayloadPacket serverbound -> serverbound.payload();
		default -> null;
		};

		if (payload != null) {
			var registry = PayloadTypeRegistryImpl.get(encoder.getProtocolInfo());

			if (registry != null && registry.get(payload.type().id()) != null) {
				return Math.min(original, FabricPacketSplitter.SAFE_S2C_SPLIT_SIZE);
			}
		}

		return original;
	}
}
