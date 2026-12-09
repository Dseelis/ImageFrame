package com.dseel.imageframe.client;

import com.dseel.imageframe.common.FrameAttachments;
import com.dseel.imageframe.common.ModItems;
import com.dseel.imageframe.entity.ImageFrameEntity;
import com.dseel.imageframe.network.ModNetwork;
import com.dseel.imageframe.network.RemoveImageFramePacket;
import com.dseel.imageframe.screen.ImageFrameScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.phys.EntityHitResult;

public final class FrameControls {
    private FrameControls() {}

    public static boolean handleClick(boolean useItem) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || player.isSpectator()
                || minecraft.screen != null || !ModItems.holdsScrewdriver(player)
                || !(minecraft.hitResult instanceof EntityHitResult hit)) {
            return false;
        }

        Entity target = hit.getEntity();
        if (!(target instanceof ImageFrameEntity) && !(target instanceof ItemFrame)) return false;

        if (!player.mayBuild() || !player.canInteractWithEntity(target, 1.0)
                || !target.level().getWorldBorder().isWithinBounds(target.blockPosition())) return true;

        ItemFrame backing = target instanceof ItemFrame frame ? frame : null;
        ImageFrameEntity image = target instanceof ImageFrameEntity frame ? frame : FrameAttachments.findImage(backing);
        if (useItem) {
            minecraft.setScreen(image != null ? new ImageFrameScreen(image) : new ImageFrameScreen(backing));
        } else if (image != null) {
            ModNetwork.sendToServer(new RemoveImageFramePacket(image.getId()));
        }
        return true;
    }
}
