package com.g1739.tfccoconutpatch.common.blockentities;

import net.dries007.tfc.common.blockentities.BerryBushBlockEntity;
import net.dries007.tfc.common.blockentities.TickCounterBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class CoconutBerryBushBlockEntity extends BerryBushBlockEntity
{
    private int plannedTotalHeight = 1;
    private int remainingGrowthBursts = 0;
    private long fruitingStartTick = Long.MIN_VALUE;

    public static void reset(Level level, BlockPos pos)
    {
        level.getBlockEntity(pos, ModBlockEntities.COCONUT_BERRY_BUSH.get()).ifPresent(TickCounterBlockEntity::resetCounter);
    }

    public static void addTicks(Level level, BlockPos pos, long ticks)
    {
        level.getBlockEntity(pos, ModBlockEntities.COCONUT_BERRY_BUSH.get()).ifPresent(entity -> entity.increaseCounter(ticks));
    }

    public static void resetPickedTick(Level level, BlockPos pos)
    {
        level.getBlockEntity(pos, ModBlockEntities.COCONUT_BERRY_BUSH.get()).ifPresent(BerryBushBlockEntity::resetLastPickedCounter);
    }

    public CoconutBerryBushBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.COCONUT_BERRY_BUSH.get(), pos, state);
    }

    @Override
    public void loadAdditional(CompoundTag nbt, HolderLookup.Provider provider)
    {
        plannedTotalHeight = Math.max(1, nbt.getInt("plannedTotalHeight"));
        remainingGrowthBursts = Math.max(0, nbt.getInt("remainingGrowthBursts"));
        fruitingStartTick = nbt.contains("fruitingStartTick") ? nbt.getLong("fruitingStartTick") : Long.MIN_VALUE;
        super.loadAdditional(nbt, provider);
    }

    @Override
    public void saveAdditional(CompoundTag nbt, HolderLookup.Provider provider)
    {
        nbt.putInt("plannedTotalHeight", plannedTotalHeight);
        nbt.putInt("remainingGrowthBursts", remainingGrowthBursts);
        nbt.putLong("fruitingStartTick", fruitingStartTick);
        super.saveAdditional(nbt, provider);
    }

    public void setGrowthPlan(int plannedTotalHeight, int remainingGrowthBursts)
    {
        this.plannedTotalHeight = Math.max(1, plannedTotalHeight);
        this.remainingGrowthBursts = Math.max(0, remainingGrowthBursts);
        setChanged();
    }

    public int getPlannedTotalHeight()
    {
        return plannedTotalHeight;
    }

    public int getRemainingGrowthBursts()
    {
        return remainingGrowthBursts;
    }

    public boolean hasRemainingGrowthBursts()
    {
        return remainingGrowthBursts > 0;
    }

    public void resetFruitingStartTick()
    {
        if (fruitingStartTick != Long.MIN_VALUE)
        {
            fruitingStartTick = Long.MIN_VALUE;
            setChanged();
        }
    }

    public void beginFruitingCycle(long tick)
    {
        if (fruitingStartTick == Long.MIN_VALUE)
        {
            fruitingStartTick = tick;
            setChanged();
        }
    }

    public long getFruitingElapsedTicks(long currentTick)
    {
        return fruitingStartTick == Long.MIN_VALUE ? 0L : Math.max(0L, currentTick - fruitingStartTick);
    }
}
