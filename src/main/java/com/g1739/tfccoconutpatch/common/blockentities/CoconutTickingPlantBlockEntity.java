package com.g1739.tfccoconutpatch.common.blockentities;

import net.dries007.tfc.common.blockentities.TickCounterBlockEntity;
import net.dries007.tfc.common.blockentities.TickingPlantBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class CoconutTickingPlantBlockEntity extends TickingPlantBlockEntity
{
    public static void reset(Level level, BlockPos pos)
    {
        level.getBlockEntity(pos, ModBlockEntities.COCONUT_TICKING_PLANT.get()).ifPresent(TickCounterBlockEntity::resetCounter);
    }

    public static void addTicks(Level level, BlockPos pos, long ticks)
    {
        level.getBlockEntity(pos, ModBlockEntities.COCONUT_TICKING_PLANT.get()).ifPresent(entity -> entity.increaseCounter(ticks));
    }

    public static void setStemPos(Level level, BlockPos pos, BlockPos stemPos)
    {
        level.getBlockEntity(pos, ModBlockEntities.COCONUT_TICKING_PLANT.get()).ifPresent(entity -> entity.setStemPos(stemPos));
    }

    public CoconutTickingPlantBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.COCONUT_TICKING_PLANT.get(), pos, state);
    }
}
