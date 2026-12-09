package com.dseel.imageframe.client;

import com.dseel.imageframe.ImageFrameMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;

@EventBusSubscriber(modid = ImageFrameMod.MODID, value = Dist.CLIENT)
public class ClientEventHandler {
    @SubscribeEvent
    public static void onInteract(InputEvent.InteractionKeyMappingTriggered event) {
        if ((event.isUseItem() || event.isAttack()) && FrameControls.handleClick(event.isUseItem())) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }
}
