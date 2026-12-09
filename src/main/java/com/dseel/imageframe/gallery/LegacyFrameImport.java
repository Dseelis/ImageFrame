package com.dseel.imageframe.gallery;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.RegionFile;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelResource;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class LegacyFrameImport {
    private static final Pattern REGION = Pattern.compile("r\\.(-?\\d+)\\.(-?\\d+)\\.mca");

    private record EntityFolder(Path path, RegionStorageInfo info) {}

    private LegacyFrameImport() {}

    static CompletableFuture<List<GalleryEntry>> read(MinecraftServer server) {
        Path world = server.getWorldPath(LevelResource.ROOT);
        List<EntityFolder> folders = new ArrayList<>();
        for (var level : server.getAllLevels()) {
            Path folder = DimensionType.getStorageFolder(level.dimension(), world).resolve("entities");
            folders.add(new EntityFolder(folder, new RegionStorageInfo(server.getWorldData().getLevelName(),
                    level.dimension(), "entities")));
        }

        return CompletableFuture.supplyAsync(() -> {
            List<GalleryEntry> entries = new ArrayList<>();
            for (EntityFolder folder : folders) {
                if (!Files.isDirectory(folder.path())) continue;
                try (var files = Files.newDirectoryStream(folder.path(), "r.*.mca")) {
                    for (Path file : files) {
                        Matcher name = REGION.matcher(file.getFileName().toString());
                        if (name.matches()) {
                            readRegion(folder, file, Integer.parseInt(name.group(1)), Integer.parseInt(name.group(2)), entries);
                        }
                    }
                } catch (IOException error) {
                    throw new UncheckedIOException(error);
                }
            }
            return entries;
        }, Util.ioPool());
    }

    private static void readRegion(EntityFolder folder, Path path, int regionX, int regionZ,
                                   List<GalleryEntry> entries) throws IOException {
        try (RegionFile region = new RegionFile(folder.info(), path, folder.path(), false)) {
            for (int z = 0; z < 32; z++) {
                for (int x = 0; x < 32; x++) {
                    ChunkPos chunk = new ChunkPos(regionX * 32 + x, regionZ * 32 + z);
                    try (DataInputStream stream = region.getChunkDataInputStream(chunk)) {
                        if (stream != null) {
                            readEntities(NbtIo.read(stream).getList("Entities", Tag.TAG_COMPOUND), folder.info(), entries);
                        }
                    }
                }
            }
        }
    }

    private static void readEntities(ListTag entities, RegionStorageInfo info, List<GalleryEntry> entries) {
        for (int i = 0; i < entities.size(); i++) {
            CompoundTag entity = entities.getCompound(i);
            String url = entity.getString("ImageUrl");
            ListTag pos = entity.getList("Pos", Tag.TAG_DOUBLE);
            if (entity.getString("id").equals("imageframe:image_frame")
                    && entity.hasUUID("UUID") && pos.size() == 3 && !url.isBlank()) {
                entries.add(new GalleryEntry(entity.getUUID("UUID"), info.dimension().location(),
                        BlockPos.containing(pos.getDouble(0), pos.getDouble(1), pos.getDouble(2)),
                        url, entity.getInt("FrameWidth"), entity.getInt("FrameHeight"),
                        entity.getBoolean("Mirrored"), entity.hasUUID("Owner") ? entity.getUUID("Owner") : null));
            }
            readEntities(entity.getList("Passengers", Tag.TAG_COMPOUND), info, entries);
        }
    }
}
