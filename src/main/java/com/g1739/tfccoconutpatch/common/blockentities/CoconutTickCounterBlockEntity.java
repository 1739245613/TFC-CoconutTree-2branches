package com.g1739.tfccoconutpatch.common.blockentities;

import net.dries007.tfc.common.blockentities.TickCounterBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class CoconutTickCounterBlockEntity extends TickCounterBlockEntity
{
    public CoconutTickCounterBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.COCONUT_TICK_COUNTER.get(), pos, state);
    }

    protected CoconutTickCounterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state);
    }

    public void increaseCounter(long amount)
    {
        lastUpdateTick -= amount;
        setChanged();
    }
}
