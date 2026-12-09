package com.dseel.imageframe.client;

import com.dseel.imageframe.common.ModEntityTypes;
import com.dseel.imageframe.network.GalleryPagePacket;
import com.dseel.imageframe.renderer.ImageFrameRenderer;
import com.dseel.imageframe.screen.GalleryScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;

public class ClientSetup implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntityTypes.IMAGE_FRAME.get(), ImageFrameRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.TRANSPARENT_FRAME.get(), ItemFrameRenderer::new);
        ClientPlayNetworking.registerGlobalReceiver(GalleryPagePacket.TYPE,
                (packet, context) -> GalleryScreen.showPage(packet));
    }
}
