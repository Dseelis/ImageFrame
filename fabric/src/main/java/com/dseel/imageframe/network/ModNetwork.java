package com.dseel.imageframe.network;

import com.dseel.imageframe.gallery.GalleryCommands;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class ModNetwork {
    public static void register() {
        PayloadTypeRegistry.playS2C().register(GalleryPagePacket.TYPE, GalleryPagePacket.CODEC);
        PayloadTypeRegistry.playC2S().register(GalleryRequestPacket.TYPE, GalleryRequestPacket.CODEC);
        PayloadTypeRegistry.playC2S().register(SetImagePacket.TYPE, SetImagePacket.CODEC);
        PayloadTypeRegistry.playC2S().register(SpawnImageFramePacket.TYPE, SpawnImageFramePacket.CODEC);
        PayloadTypeRegistry.playC2S().register(RemoveImageFramePacket.TYPE, RemoveImageFramePacket.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(GalleryRequestPacket.TYPE,
                (packet, context) -> GalleryCommands.handle(packet, context.player()));
        ServerPlayNetworking.registerGlobalReceiver(SetImagePacket.TYPE,
                (packet, context) -> SetImagePacket.handle(packet, context.player()));
        ServerPlayNetworking.registerGlobalReceiver(SpawnImageFramePacket.TYPE,
                (packet, context) -> SpawnImageFramePacket.handle(packet, context.player()));
        ServerPlayNetworking.registerGlobalReceiver(RemoveImageFramePacket.TYPE,
                (packet, context) -> RemoveImageFramePacket.handle(packet, context.player()));
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        if (ServerPlayNetworking.canSend(player, payload.type().id())) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendToServer(CustomPacketPayload payload) {
        ClientPlayNetworking.send(payload);
    }
}
