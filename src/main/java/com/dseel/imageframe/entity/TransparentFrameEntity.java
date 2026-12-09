package com.dseel.imageframe.entity;

import com.dseel.imageframe.common.ModEntityTypes;
import com.dseel.imageframe.common.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class TransparentFrameEntity extends ItemFrame {
    public TransparentFrameEntity(EntityType<? extends ItemFrame> type, Level level) {
        super(type, level);
    }

    public TransparentFrameEntity(Level level, BlockPos position, Direction facing) {
        super(ModEntityTypes.TRANSPARENT_FRAME.get(), level, position, facing);
        setInvisible(true);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setInvisible(true);
    }

    @Override
    protected ItemStack getFrameItemStack() {
        return new ItemStack(ModItems.TRANSPARENT_FRAME.get());
    }
}
