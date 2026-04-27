package com.g1739.tfccoconutpatch.common.blockentities;

import net.dries007.tfc.common.blockentities.BerryBushBlockEntity;
import net.dries007.tfc.util.calendar.Calendars;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class CoconutBerryBushBlockEntity extends BerryBushBlockEntity
{
    private BlockPos stemPos;
    private long lastGrowthTick;
    private long lastPickedTick;
    private int plannedTotalHeight = 1;
    private int remainingGrowthBursts = 0;
    private long fruitingStartTick = Long.MIN_VALUE;

    public static void serverTick(Level level, BlockPos pos, BlockState state, CoconutBerryBushBlockEntity bush)
    {
        BerryBushBlockEntity.serverTick(level, pos, state, bush);
    }

    public static void reset(Level level, BlockPos pos)
    {
        level.getBlockEntity(pos, ModBlockEntities.COCONUT_BERRY_BUSH.get()).ifPresent(CoconutBerryBushBlockEntity::resetCounter);
    }

    public static void addTicks(Level level, BlockPos pos, long ticks)
    {
        level.getBlockEntity(pos, ModBlockEntities.COCONUT_BERRY_BUSH.get()).ifPresent(entity -> entity.increaseCounter(ticks));
    }

    public static void resetPickedTick(Level level, BlockPos pos)
    {
        level.getBlockEntity(pos, ModBlockEntities.COCONUT_BERRY_BUSH.get()).ifPresent(CoconutBerryBushBlockEntity::resetLastPickedCounter);
    }

    public CoconutBerryBushBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.COCONUT_BERRY_BUSH.get(), pos, state);
        stemPos = pos;
        lastGrowthTick = Calendars.SERVER.getTicks();
        resetLastPickedCounter();
    }

    @Override
    public void loadAdditional(CompoundTag nbt)
    {
        stemPos = nbt.contains("stemPos") ? BlockPos.of(nbt.getLong("stemPos")) : getBlockPos();
        lastGrowthTick = nbt.contains("lastGrowthTick") ? nbt.getLong("lastGrowthTick") : Calendars.SERVER.getTicks();
        lastPickedTick = nbt.getLong("lastPickedTick");
        plannedTotalHeight = Math.max(1, nbt.getInt("plannedTotalHeight"));
        remainingGrowthBursts = Math.max(0, nbt.getInt("remainingGrowthBursts"));
        fruitingStartTick = nbt.contains("fruitingStartTick") ? nbt.getLong("fruitingStartTick") : Long.MIN_VALUE;
        super.loadAdditional(nbt);
    }

    @Override
    public void saveAdditional(CompoundTag nbt)
    {
        nbt.putLong("stemPos", stemPos.asLong());
        nbt.putLong("lastGrowthTick", lastGrowthTick);
        nbt.putLong("lastPickedTick", lastPickedTick);
        nbt.putInt("plannedTotalHeight", plannedTotalHeight);
        nbt.putInt("remainingGrowthBursts", remainingGrowthBursts);
        nbt.putLong("fruitingStartTick", fruitingStartTick);
        super.saveAdditional(nbt);
    }

    public void resetCounter()
    {
        lastGrowthTick = Calendars.SERVER.getTicks();
        setChanged();
    }

    public long getTicksSinceUpdate()
    {
        final long currentTicks = level != null ? Calendars.get(level).getTicks() : Calendars.SERVER.getTicks();
        return Math.max(0L, currentTicks - lastGrowthTick);
    }

    public void increaseCounter(long amount)
    {
        lastGrowthTick -= amount;
        setChanged();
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

    public void setLastPickedTick(long tick)
    {
        lastPickedTick = tick;
        setChanged();
    }

    public long getLastPickedTick()
    {
        return lastPickedTick;
    }

    public void resetLastPickedCounter()
    {
        setLastPickedTick(Calendars.SERVER.getTicks());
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
