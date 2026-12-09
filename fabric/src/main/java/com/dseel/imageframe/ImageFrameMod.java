package com.dseel.imageframe;

import com.dseel.imageframe.common.ModEntityTypes;
import com.dseel.imageframe.common.ModItems;
import com.dseel.imageframe.gallery.GalleryCommands;
import com.dseel.imageframe.gallery.GalleryData;
import com.dseel.imageframe.network.ModNetwork;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ItemFrame;

public class ImageFrameMod implements ModInitializer {
    public static final String MODID = "imageframe";

    @Override
    public void onInitialize() {
        ModEntityTypes.register();
        ModItems.register();
        ModNetwork.register();

        CommandRegistrationCallback.EVENT.register((dispatcher, registries, selection) -> GalleryCommands.register(dispatcher));
        ServerEntityEvents.ENTITY_LOAD.register(GalleryData::onEntityLoad);
        ServerEntityEvents.ENTITY_UNLOAD.register(GalleryData::onEntityUnload);

        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) ->
                entity instanceof ItemFrame && ModItems.holdsScrewdriver(player)
                        ? InteractionResult.CONSUME : InteractionResult.PASS);
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) ->
                entity instanceof ItemFrame && ModItems.holdsScrewdriver(player)
                        ? InteractionResult.FAIL : InteractionResult.PASS);
    }
}
