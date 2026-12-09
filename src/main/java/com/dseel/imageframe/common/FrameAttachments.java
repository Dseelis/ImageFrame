package com.dseel.imageframe.common;

import com.dseel.imageframe.entity.ImageFrameEntity;
import com.dseel.imageframe.entity.TransparentFrameEntity;
import com.dseel.imageframe.gallery.GalleryData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.ItemFrame;

public final class FrameAttachments {
    private FrameAttachments() {}

    public static ImageFrameEntity findImage(ItemFrame frame) {
        return frame.level().getEntitiesOfClass(ImageFrameEntity.class, frame.getBoundingBox().inflate(0.01),
                image -> image.getBackingFrame() != null
                        ? image.getBackingFrame().equals(frame.getUUID())
                        : samePlacement(image, frame)).stream().findFirst().orElse(null);
    }

    public static void removeImage(ImageFrameEntity image) {
        for (ItemFrame frame : image.level().getEntitiesOfClass(ItemFrame.class,
                image.getBoundingBox().inflate(0.01),
                frame -> image.getBackingFrame() != null
                        ? image.getBackingFrame().equals(frame.getUUID())
                        : samePlacement(image, frame))) {
            if (!(frame instanceof TransparentFrameEntity)) {
                frame.setInvisible(image.getBackingFrame() != null && image.wasBackingFrameInvisible());
            }
            break;
        }
        image.discard();
        if (image.level() instanceof ServerLevel level) {
            GalleryData.get(level.getServer()).forget(image.getUUID());
        }
    }

    private static boolean samePlacement(ImageFrameEntity image, ItemFrame frame) {
        return image.getFacingDirection() == frame.getDirection() && image.distanceToSqr(frame) < 0.0001;
    }
}
