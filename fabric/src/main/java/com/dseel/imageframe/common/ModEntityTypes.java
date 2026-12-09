package com.dseel.imageframe.common;

import com.dseel.imageframe.ImageFrameMod;
import com.dseel.imageframe.entity.ImageFrameEntity;
import com.dseel.imageframe.entity.TransparentFrameEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import java.util.function.Supplier;

public class ModEntityTypes {
    public static final Supplier<EntityType<ImageFrameEntity>> IMAGE_FRAME = register("image_frame",
            EntityType.Builder.<ImageFrameEntity>of(ImageFrameEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f).clientTrackingRange(10).noSummon());
    public static final Supplier<EntityType<TransparentFrameEntity>> TRANSPARENT_FRAME = register("transparent_frame",
            EntityType.Builder.<TransparentFrameEntity>of(TransparentFrameEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f).clientTrackingRange(10));

    private static <T extends Entity> Supplier<EntityType<T>> register(
            String path, EntityType.Builder<T> builder) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(ImageFrameMod.MODID, path);
        // Fabric accepts a null DataFixer choice for modded entities. The registry ID still controls saving.
        EntityType<T> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, id, builder.build(null));
        return () -> type;
    }

    public static void register() {}
}
