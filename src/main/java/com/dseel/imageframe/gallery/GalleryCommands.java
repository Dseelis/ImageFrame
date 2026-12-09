package com.dseel.imageframe.gallery;

import com.dseel.imageframe.ImageFrameMod;
import com.dseel.imageframe.common.FrameAttachments;
import com.dseel.imageframe.entity.ImageFrameEntity;
import com.dseel.imageframe.network.GalleryPagePacket;
import com.dseel.imageframe.network.GalleryRequestPacket;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@EventBusSubscriber(modid = ImageFrameMod.MODID)
public class GalleryCommands {
    private static final Comparator<GalleryEntry> ORDER = Comparator
            .comparing(GalleryEntry::dimension)
            .thenComparingInt(entry -> entry.position().getX())
            .thenComparingInt(entry -> entry.position().getY())
            .thenComparingInt(entry -> entry.position().getZ())
            .thenComparing(GalleryEntry::id);

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("imageframe")
                .executes(context -> open(context.getSource().getPlayerOrException()))
                .then(Commands.literal("list")
                        .executes(context -> open(context.getSource().getPlayerOrException()))));
    }

    private static int open(ServerPlayer player) {
        MinecraftServer server = player.serverLevel().getServer();
        GalleryData gallery = GalleryData.get(server);
        var importing = gallery.importSavedFrames(server);
        if (!importing.isDone()) {
            player.displayClientMessage(Component.translatable("gui.imageframe.gallery.loading"), true);
        }
        importing.whenCompleteAsync((unused, error) -> {
            if (error != null) {
                LogUtils.getLogger().error("Could not import ImageFrame paintings", error);
            }
            if (!player.hasDisconnected()) {
                if (error != null) {
                    player.sendSystemMessage(Component.translatable("gui.imageframe.gallery.import_failed"));
                }
                sendPage(player, gallery, 0, true);
            }
        }, server);
        return 1;
    }

    public static void handle(GalleryRequestPacket request, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;

        MinecraftServer server = player.serverLevel().getServer();
        GalleryData gallery = GalleryData.get(server);
        if (request.deleteId() != null) {
            GalleryEntry entry = gallery.find(request.deleteId());
            if (entry != null) {
                ImageFrameEntity frame = loadedFrame(server, entry);
                if (!canRemove(player, entry, frame)) {
                    player.sendSystemMessage(Component.translatable("gui.imageframe.gallery.delete_denied"));
                } else if (frame != null) {
                    FrameAttachments.removeImage(frame);
                } else {
                    gallery.deferRemoval(entry.id());
                }
            }
        }
        sendPage(player, gallery, request.page(), false);
    }

    private static ImageFrameEntity loadedFrame(MinecraftServer server, GalleryEntry entry) {
        ServerLevel level = server.getLevel(ResourceKey.create(Registries.DIMENSION, entry.dimension()));
        return level != null && level.getEntity(entry.id()) instanceof ImageFrameEntity frame ? frame : null;
    }

    private static boolean canRemove(ServerPlayer player, GalleryEntry entry, ImageFrameEntity frame) {
        return !player.isSpectator() && player.mayBuild()
                && (player.hasPermissions(2)
                    || player.serverLevel().getServer().isSingleplayerOwner(player.getGameProfile())
                    || player.getUUID().equals(entry.owner())
                    || (frame != null && frame.level() == player.level() && player.canInteractWithEntity(frame, 1.0)));
    }

    private static void sendPage(ServerPlayer player, GalleryData gallery, int requestedPage, boolean open) {
        List<GalleryEntry> entries = gallery.entries().stream().sorted(ORDER).toList();
        int pageSize = GalleryPagePacket.PAGE_SIZE;
        int pageCount = Math.max(1, Math.ceilDiv(entries.size(), pageSize));
        int page = Math.clamp(requestedPage, 0, pageCount - 1);
        int start = page * pageSize;
        List<GalleryPagePacket.Row> rows = new ArrayList<>();
        for (int i = start; i < Math.min(entries.size(), start + pageSize); i++) {
            GalleryEntry entry = entries.get(i);
            boolean canRemove = canRemove(player, entry, loadedFrame(player.serverLevel().getServer(), entry));
            rows.add(new GalleryPagePacket.Row(entry.id(), entry.dimension(), entry.position(), entry.url(),
                    entry.width(), entry.height(), entry.mirrored(), canRemove));
        }
        PacketDistributor.sendToPlayer(player, new GalleryPagePacket(open, page, pageCount, rows));
    }
}
