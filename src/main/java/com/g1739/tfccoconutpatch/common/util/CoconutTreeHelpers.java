package com.g1739.tfccoconutpatch.common.util;

import com.g1739.tfccoconutpatch.common.compat.GreenhouseCompat;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blocks.soil.FarmlandBlock;
import net.dries007.tfc.util.climate.Climate;
import net.dries007.tfc.util.climate.ClimateRange;
import net.dries007.tfc.util.tracker.WorldTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

public final class CoconutTreeHelpers
{
    public static final int SURVIVAL_MIN_HYDRATION = 18;
    public static final int FRUITING_MIN_HYDRATION = 40;
    public static final float SURVIVAL_MIN_TEMPERATURE = 5f;
    public static final float FRUITING_MIN_TEMPERATURE = 20f;

    private CoconutTreeHelpers()
    {
    }

    public static boolean isCoconutGround(BlockState state)
    {
        return state.is(TFCTags.Blocks.BUSH_PLANTABLE_ON) || state.is(net.minecraft.tags.BlockTags.SAND) || state.is(Tags.Blocks.SANDS);
    }

    public static boolean isBeachWorldgenGround(BlockState state)
    {
        return isCoconutGround(state);
    }

    public static int getHydration(Level level, BlockPos rootPos)
    {
        final float averageRainfall = WorldTracker.get(level).getClimateModel().getAverageRainfall(level, rootPos);
        return FarmlandBlock.getInstantHydrationFromRainHydration(level, rootPos, FarmlandBlock.getInstantRainHydration(averageRainfall));
    }

    public static float getTemperature(Level level, BlockPos queryPos, BlockPos climatePos)
    {
        final float fallback = Climate.getAverageTemperature(level, climatePos);
        return GreenhouseCompat.getControlledTemperature(level, queryPos, fallback);
    }

    public static boolean canFruit(int hydration, float temperature)
    {
        return hydration >= FRUITING_MIN_HYDRATION && temperature >= FRUITING_MIN_TEMPERATURE;
    }

    public static boolean canSurvive(ClimateRange range, int hydration, float temperature)
    {
        return temperature >= SURVIVAL_MIN_TEMPERATURE && range.checkBoth(hydration, temperature, false);
    }

    public static boolean canGrowUpward(Level level, BlockPos currentPos, BlockPos growPos)
    {
        return hasSkyAccess(level, growPos) || GreenhouseCompat.isControlledGreenhouse(level, currentPos) || GreenhouseCompat.isControlledGreenhouse(level, growPos);
    }

    public static boolean allowsSkyGrowth(LevelReader level, BlockPos pos, BlockState state)
    {
        return state.isAir() || state.canBeReplaced() || state.propagatesSkylightDown(level, pos);
    }

    public static boolean hasSkyAccess(Level level, BlockPos pos)
    {
        if (level.canSeeSky(pos))
        {
            return true;
        }

        final BlockPos.MutableBlockPos mutablePos = pos.mutable();
        for (int y = pos.getY() + 1; y < level.getMaxBuildHeight(); y++)
        {
            mutablePos.setY(y);
            final BlockState stateAbove = level.getBlockState(mutablePos);
            if (!allowsSkyGrowth(level, mutablePos, stateAbove))
            {
                return false;
            }
        }
        return true;
    }
}
