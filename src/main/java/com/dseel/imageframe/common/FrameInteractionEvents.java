package com.dseel.imageframe.common;

import com.dseel.imageframe.ImageFrameMod;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = ImageFrameMod.MODID)
public class FrameInteractionEvents {
    @SubscribeEvent
    public static void onInteractAt(PlayerInteractEvent.EntityInteractSpecific event) {
        if (protectsFrame(event.getEntity(), event.getTarget())) {
            event.setCancellationResult(InteractionResult.CONSUME);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (protectsFrame(event.getEntity(), event.getTarget())) {
            event.setCancellationResult(InteractionResult.CONSUME);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (protectsFrame(event.getEntity(), event.getTarget())) {
            event.setCanceled(true);
        }
    }

    private static boolean protectsFrame(Player player, Entity target) {
        return target instanceof ItemFrame && ModItems.holdsScrewdriver(player);
    }
}
