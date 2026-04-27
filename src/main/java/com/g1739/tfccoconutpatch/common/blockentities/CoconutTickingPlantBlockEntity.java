package com.g1739.tfccoconutpatch.common.blockentities;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class CoconutTickingPlantBlockEntity extends CoconutTickCounterBlockEntity
{
    public static void reset(Level level, BlockPos pos)
    {
        level.getBlockEntity(pos, ModBlockEntities.COCONUT_TICKING_PLANT.get()).ifPresent(CoconutTickingPlantBlockEntity::resetCounter);
    }

    public static void addTicks(Level level, BlockPos pos, long ticks)
    {
        level.getBlockEntity(pos, ModBlockEntities.COCONUT_TICKING_PLANT.get()).ifPresent(entity -> entity.increaseCounter(ticks));
    }

    public static void setStemPos(Level level, BlockPos pos, BlockPos stemPos)
    {
        level.getBlockEntity(pos, ModBlockEntities.COCONUT_TICKING_PLANT.get()).ifPresent(entity -> entity.setStemPos(stemPos));
    }

    private BlockPos stemPos;

    public CoconutTickingPlantBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.COCONUT_TICKING_PLANT.get(), pos, state);
        stemPos = pos;
    }

    @Override
    public void loadAdditional(CompoundTag nbt)
    {
        stemPos = nbt.contains("stemPos") ? BlockPos.of(nbt.getLong("stemPos")) : getBlockPos();
        super.loadAdditional(nbt);
    }

    @Override
    public void saveAdditional(CompoundTag nbt)
    {
        nbt.putLong("stemPos", stemPos.asLong());
        super.saveAdditional(nbt);
    }

    public void setStemPos(BlockPos stemPos)
    {
        this.stemPos = stemPos;
        setChanged();
    }

    public BlockPos getStemPos()
    {
        return stemPos;
    }
}
