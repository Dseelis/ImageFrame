package com.dseel.imageframe.item;

import com.dseel.imageframe.entity.TransparentFrameEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

public class TransparentFrameItem extends Item {
    public TransparentFrameItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Direction facing = context.getClickedFace();
        BlockPos position = context.getClickedPos().relative(facing);
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        if (player != null && !player.mayUseItemAt(position, facing, stack)) {
            return InteractionResult.FAIL;
        }

        TransparentFrameEntity frame = new TransparentFrameEntity(level, position, facing);
        if (!frame.survives()) {
            return InteractionResult.CONSUME;
        }

        if (!level.isClientSide) {
            if (!level.addFreshEntity(frame)) {
                return InteractionResult.FAIL;
            }
            frame.playPlacementSound();
            level.gameEvent(player, GameEvent.ENTITY_PLACE, frame.position());
        }
        stack.consume(1, player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
