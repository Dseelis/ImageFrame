package com.dseel.imageframe.gallery;

import com.dseel.imageframe.ImageFrameMod;
import com.dseel.imageframe.entity.ImageFrameEntity;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = ImageFrameMod.MODID)
public class GalleryData extends SavedData {
    private static final Factory<GalleryData> FACTORY = new Factory<>(GalleryData::new, GalleryData::load);

    private final Map<UUID, GalleryEntry> entries = new HashMap<>();
    private final Set<UUID> pendingRemovals = new HashSet<>();
    private final Set<UUID> removedDuringImport = new HashSet<>();
    private boolean imported;
    private CompletableFuture<Void> importing;

    public static GalleryData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, "imageframe_gallery");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof ImageFrameEntity frame) {
            get(level.getServer()).put(frame);
        }
    }

    @SubscribeEvent
    public static void onEntityLeave(EntityLeaveLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof ImageFrameEntity frame
                && frame.getRemovalReason() != null && frame.getRemovalReason().shouldDestroy()) {
            get(level.getServer()).forget(frame.getUUID());
        }
    }

    public void put(ImageFrameEntity frame) {
        GalleryEntry entry = GalleryEntry.from(frame);
        if (!entry.url().isBlank() && !isPendingRemoval(entry.id())
                && !entry.equals(entries.put(entry.id(), entry))) {
            setDirty();
        }
    }

    GalleryEntry find(UUID id) {
        return entries.get(id);
    }

    Collection<GalleryEntry> entries() {
        return entries.values();
    }

    public boolean isPendingRemoval(UUID id) {
        return pendingRemovals.contains(id);
    }

    void deferRemoval(UUID id) {
        if (entries.remove(id) != null) {
            pendingRemovals.add(id);
            setDirty();
        }
    }

    public void forget(UUID id) {
        boolean changed = entries.remove(id) != null;
        changed |= pendingRemovals.remove(id);
        if (!imported) {
            changed |= removedDuringImport.add(id);
        }
        if (changed) {
            setDirty();
        }
    }

    CompletableFuture<Void> importSavedFrames(MinecraftServer server) {
        if (imported) {
            return CompletableFuture.completedFuture(null);
        }
        if (importing == null || importing.isCompletedExceptionally()) {
            importing = LegacyFrameImport.read(server).thenAcceptAsync(savedFrames -> {
                for (GalleryEntry entry : savedFrames) {
                    if (!removedDuringImport.contains(entry.id()) && !isPendingRemoval(entry.id())) {
                        entries.putIfAbsent(entry.id(), entry);
                    }
                }
                removedDuringImport.clear();
                imported = true;
                setDirty();
            }, server);
        }
        return importing;
    }

    private static GalleryData load(CompoundTag tag, HolderLookup.Provider registries) {
        GalleryData data = new GalleryData();
        data.imported = tag.getBoolean("Imported");
        ListTag entries = tag.getList("Entries", Tag.TAG_COMPOUND);
        for (int i = 0; i < entries.size(); i++) {
            GalleryEntry entry = GalleryEntry.read(entries.getCompound(i));
            data.entries.put(entry.id(), entry);
        }
        tag.getList("PendingRemovals", Tag.TAG_INT_ARRAY).forEach(id -> data.pendingRemovals.add(NbtUtils.loadUUID(id)));
        tag.getList("RemovedDuringImport", Tag.TAG_INT_ARRAY).forEach(id -> data.removedDuringImport.add(NbtUtils.loadUUID(id)));
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag savedEntries = new ListTag();
        entries.values().forEach(entry -> savedEntries.add(entry.save()));
        ListTag savedRemovals = new ListTag();
        pendingRemovals.forEach(id -> savedRemovals.add(NbtUtils.createUUID(id)));
        ListTag savedImportRemovals = new ListTag();
        removedDuringImport.forEach(id -> savedImportRemovals.add(NbtUtils.createUUID(id)));
        tag.putBoolean("Imported", imported);
        tag.put("Entries", savedEntries);
        tag.put("PendingRemovals", savedRemovals);
        tag.put("RemovedDuringImport", savedImportRemovals);
        return tag;
    }
}
