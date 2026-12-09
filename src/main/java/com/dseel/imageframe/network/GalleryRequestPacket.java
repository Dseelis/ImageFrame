package com.dseel.imageframe.network;

import com.dseel.imageframe.ImageFrameMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record GalleryRequestPacket(int page, UUID deleteId) implements CustomPacketPayload {
    public static final Type<GalleryRequestPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ImageFrameMod.MODID, "gallery_request"));
    public static final StreamCodec<FriendlyByteBuf, GalleryRequestPacket> CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeVarInt(packet.page());
                buf.writeNullable(packet.deleteId(), (target, id) -> target.writeUUID(id));
            },
            buf -> new GalleryRequestPacket(buf.readVarInt(), buf.readNullable(source -> source.readUUID()))
    );

    @Override
    public Type<GalleryRequestPacket> type() {
        return TYPE;
    }
}
