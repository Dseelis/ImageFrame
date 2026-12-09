package com.dseel.imageframe.network;

import com.dseel.imageframe.ImageFrameMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record GalleryPagePacket(boolean open, int page, int pageCount, List<Row> rows) implements CustomPacketPayload {
    public static final int PAGE_SIZE = 6;
    public static final Type<GalleryPagePacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ImageFrameMod.MODID, "gallery_page"));
    public static final StreamCodec<FriendlyByteBuf, GalleryPagePacket> CODEC =
            StreamCodec.of(GalleryPagePacket::write, GalleryPagePacket::read);

    public record Row(UUID id, ResourceLocation dimension, BlockPos position, String url,
                      int width, int height, boolean mirrored, boolean canRemove) {}

    private static void write(FriendlyByteBuf buf, GalleryPagePacket packet) {
        buf.writeBoolean(packet.open());
        buf.writeVarInt(packet.page());
        buf.writeVarInt(packet.pageCount());
        buf.writeVarInt(packet.rows().size());
        for (Row row : packet.rows()) {
            buf.writeUUID(row.id());
            buf.writeResourceLocation(row.dimension());
            buf.writeBlockPos(row.position());
            buf.writeUtf(row.url());
            buf.writeVarInt(row.width());
            buf.writeVarInt(row.height());
            buf.writeBoolean(row.mirrored());
            buf.writeBoolean(row.canRemove());
        }
    }

    private static GalleryPagePacket read(FriendlyByteBuf buf) {
        boolean open = buf.readBoolean();
        int page = buf.readVarInt();
        int pageCount = buf.readVarInt();
        int count = buf.readVarInt();
        if (count < 0 || count > PAGE_SIZE) {
            throw new IllegalArgumentException("Invalid ImageFrame gallery page size: " + count);
        }
        List<Row> rows = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            rows.add(new Row(buf.readUUID(), buf.readResourceLocation(), buf.readBlockPos(), buf.readUtf(),
                    buf.readVarInt(), buf.readVarInt(), buf.readBoolean(), buf.readBoolean()));
        }
        return new GalleryPagePacket(open, page, pageCount, rows);
    }

    @Override
    public Type<GalleryPagePacket> type() {
        return TYPE;
    }
}
