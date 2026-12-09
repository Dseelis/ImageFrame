package com.dseel.imageframe.common;

import com.dseel.imageframe.ImageFrameMod;
import com.dseel.imageframe.item.TransparentFrameItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public class ModItems {
    public static final Supplier<Item> SCREWDRIVER =
            registerItem("screwdriver", new Item(new Item.Properties().stacksTo(1)));
    public static final Supplier<TransparentFrameItem> TRANSPARENT_FRAME =
            registerItem("transparent_frame", new TransparentFrameItem(new Item.Properties()));

    public static boolean holdsScrewdriver(Player player) {
        return player.getMainHandItem().is(SCREWDRIVER.get()) || player.getOffhandItem().is(SCREWDRIVER.get());
    }

    public static void register() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("imageframe"), FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.imageframe.imageframe"))
                .icon(() -> SCREWDRIVER.get().getDefaultInstance())
                .displayItems((parameters, output) -> {
                    output.accept(SCREWDRIVER.get());
                    output.accept(TRANSPARENT_FRAME.get());
                })
                .build());
        ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.withDefaultNamespace("tools_and_utilities")))
                .register(entries -> entries.accept(SCREWDRIVER.get()));
        ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.withDefaultNamespace("functional_blocks")))
                .register(entries -> entries.accept(TRANSPARENT_FRAME.get()));
    }

    private static <T extends Item> Supplier<T> registerItem(String path, T item) {
        T registered = Registry.register(BuiltInRegistries.ITEM, id(path), item);
        return () -> registered;
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ImageFrameMod.MODID, path);
    }
}
