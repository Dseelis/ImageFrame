package com.dseel.imageframe.client;

import com.dseel.imageframe.ImageFrameMod;
import com.dseel.imageframe.common.ModEntityTypes;
import com.dseel.imageframe.network.GalleryPagePacket;
import com.dseel.imageframe.renderer.ImageFrameRenderer;
import com.dseel.imageframe.screen.GalleryScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = ImageFrameMod.MODID, value = Dist.CLIENT)
public class ClientSetup {

    public static void showGalleryPage(GalleryPagePacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        if (packet.open()) {
            minecraft.setScreen(new GalleryScreen(packet));
        } else if (minecraft.screen instanceof GalleryScreen gallery) {
            gallery.updatePage(packet);
        }
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.IMAGE_FRAME.get(), ImageFrameRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.TRANSPARENT_FRAME.get(), ItemFrameRenderer::new);
    }
}
