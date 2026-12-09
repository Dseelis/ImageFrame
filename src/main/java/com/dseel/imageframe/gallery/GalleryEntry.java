package com.dseel.imageframe.gallery;

import com.dseel.imageframe.entity.ImageFrameEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record GalleryEntry(UUID id, ResourceLocation dimension, BlockPos position, String url,
                           int width, int height, boolean mirrored, UUID owner) {
    static GalleryEntry from(ImageFrameEntity frame) {
        return new GalleryEntry(frame.getUUID(), frame.level().dimension().location(), frame.blockPosition(),
                frame.getImageUrl(), frame.getWidth(), frame.getHeight(), frame.isMirrored(), frame.getOwner());
    }

    static GalleryEntry read(CompoundTag tag) {
        return new GalleryEntry(tag.getUUID("Id"), ResourceLocation.parse(tag.getString("Dimension")),
                BlockPos.of(tag.getLong("Position")), tag.getString("Url"),
                tag.getInt("Width"), tag.getInt("Height"), tag.getBoolean("Mirrored"),
                tag.hasUUID("Owner") ? tag.getUUID("Owner") : null);
    }

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("Id", id);
        tag.putString("Dimension", dimension.toString());
        tag.putLong("Position", position.asLong());
        tag.putString("Url", url);
        tag.putInt("Width", width);
        tag.putInt("Height", height);
        tag.putBoolean("Mirrored", mirrored);
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
        return tag;
    }
}
