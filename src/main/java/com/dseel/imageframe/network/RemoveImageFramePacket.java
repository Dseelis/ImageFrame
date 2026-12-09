package com.dseel.imageframe.network;

import com.dseel.imageframe.common.FrameAttachments;
import com.dseel.imageframe.common.ModItems;
import com.dseel.imageframe.entity.ImageFrameEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RemoveImageFramePacket(int entityId) implements CustomPacketPayload {

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath("imageframe", "remove_image_frame");

    public static final CustomPacketPayload.Type<RemoveImageFramePacket> TYPE =
            new CustomPacketPayload.Type<>(ID);

    public static final StreamCodec<FriendlyByteBuf, RemoveImageFramePacket> CODEC =
            StreamCodec.of(
                    (buf, pkt) -> buf.writeInt(pkt.entityId()),
                    buf -> new RemoveImageFramePacket(buf.readInt())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(RemoveImageFramePacket pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player.isSpectator() || !player.mayBuild() || !ModItems.holdsScrewdriver(player)) return;

            ServerLevel level = player.serverLevel();
            Entity entity = level.getEntity(pkt.entityId());
            if (entity instanceof ImageFrameEntity frame && player.canInteractWithEntity(frame, 1.0)) {
                FrameAttachments.removeImage(frame);
            }
        });
    }
}
