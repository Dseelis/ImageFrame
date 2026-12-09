package com.dseel.imageframe.client;

import com.dseel.imageframe.ImageFrameMod;
import com.dseel.imageframe.common.FrameAttachments;
import com.dseel.imageframe.common.ModItems;
import com.dseel.imageframe.entity.ImageFrameEntity;
import com.dseel.imageframe.network.RemoveImageFramePacket;
import com.dseel.imageframe.screen.ImageFrameScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = ImageFrameMod.MODID, value = Dist.CLIENT)
public class ClientEventHandler {
    @SubscribeEvent
    public static void onInteract(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem() && !event.isAttack()) return;

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || player.isSpectator()
                || minecraft.screen != null || !ModItems.holdsScrewdriver(player)
                || !(minecraft.hitResult instanceof EntityHitResult hit)) {
            return;
        }

        Entity target = hit.getEntity();
        if (!(target instanceof ImageFrameEntity) && !(target instanceof ItemFrame)) return;

        event.setCanceled(true);
        event.setSwingHand(false);

        if (!player.mayBuild() || !player.canInteractWithEntity(target, 1.0)
                || !target.level().getWorldBorder().isWithinBounds(target.blockPosition())) return;

        ItemFrame backing = target instanceof ItemFrame frame ? frame : null;
        ImageFrameEntity image = target instanceof ImageFrameEntity frame ? frame : FrameAttachments.findImage(backing);
        if (event.isUseItem()) {
            minecraft.setScreen(image != null ? new ImageFrameScreen(image) : new ImageFrameScreen(backing));
        } else if (image != null) {
            PacketDistributor.sendToServer(new RemoveImageFramePacket(image.getId()));
        }
    }
}
