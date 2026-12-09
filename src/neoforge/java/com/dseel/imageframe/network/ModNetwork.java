package com.dseel.imageframe.network;

import com.dseel.imageframe.ImageFrameMod;
import com.dseel.imageframe.gallery.GalleryCommands;
import com.dseel.imageframe.screen.GalleryScreen;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = ImageFrameMod.MODID)
public class ModNetwork {
    @SubscribeEvent
    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("2");
        registrar.playToClient(GalleryPagePacket.TYPE, GalleryPagePacket.CODEC,
                (packet, context) -> GalleryScreen.showPage(packet));
        registrar.playToServer(GalleryRequestPacket.TYPE, GalleryRequestPacket.CODEC,
                (packet, context) -> GalleryCommands.handle(packet, (ServerPlayer) context.player()));
        registrar.playToServer(SetImagePacket.TYPE, SetImagePacket.CODEC,
                (packet, context) -> SetImagePacket.handle(packet, (ServerPlayer) context.player()));
        registrar.playToServer(SpawnImageFramePacket.TYPE, SpawnImageFramePacket.CODEC,
                (packet, context) -> SpawnImageFramePacket.handle(packet, (ServerPlayer) context.player()));
        registrar.playToServer(RemoveImageFramePacket.TYPE, RemoveImageFramePacket.CODEC,
                (packet, context) -> RemoveImageFramePacket.handle(packet, (ServerPlayer) context.player()));
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }
}
