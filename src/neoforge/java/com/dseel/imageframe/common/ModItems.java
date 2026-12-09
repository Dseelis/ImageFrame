package com.dseel.imageframe.common;

import com.dseel.imageframe.ImageFrameMod;
import com.dseel.imageframe.item.TransparentFrameItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = ImageFrameMod.MODID)
public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ImageFrameMod.MODID);
    public static final DeferredItem<Item> SCREWDRIVER =
            ITEMS.register("screwdriver", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<TransparentFrameItem> TRANSPARENT_FRAME =
            ITEMS.register("transparent_frame", () -> new TransparentFrameItem(new Item.Properties()));

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ImageFrameMod.MODID);

    static {
        CREATIVE_TABS.register("imageframe", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.imageframe.imageframe"))
                .icon(() -> SCREWDRIVER.get().getDefaultInstance())
                .displayItems((parameters, output) -> {
                    output.accept(SCREWDRIVER.get());
                    output.accept(TRANSPARENT_FRAME.get());
                })
                .build());
    }

    public static boolean holdsScrewdriver(Player player) {
        return player.getMainHandItem().is(SCREWDRIVER.get()) || player.getOffhandItem().is(SCREWDRIVER.get());
    }

    @SubscribeEvent
    public static void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) {
            event.accept(SCREWDRIVER.get());
        }
        if (event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) {
            event.accept(TRANSPARENT_FRAME.get());
        }
    }
}
