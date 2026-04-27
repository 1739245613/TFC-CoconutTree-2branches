package com.g1739.tfccoconutpatch.common.world;

import com.g1739.tfccoconutpatch.common.blockentities.CoconutBerryBushBlockEntity;
import com.g1739.tfccoconutpatch.common.blocks.CoconutPlantBlock;
import com.g1739.tfccoconutpatch.common.util.CoconutTreeHelpers;
import com.mojang.serialization.Codec;
import net.dries007.tfc.common.blocks.plant.fruit.Lifecycle;
import net.dries007.tfc.common.blocks.plant.fruit.SeasonalPlantBlock;
import net.dries007.tfc.util.EnvironmentHelpers;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;

public class CoconutPalmFruitTreeFeature extends Feature<BlockStateConfiguration>
{
    public CoconutPalmFruitTreeFeature(Codec<BlockStateConfiguration> codec)
    {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<BlockStateConfiguration> context)
    {
        final WorldGenLevel level = context.level();
        final BlockPos origin = context.origin();
        final BlockState state = context.config().state;
        final int totalHeight = context.random().nextInt(CoconutPlantBlock.getMinPlayerHeight(), CoconutPlantBlock.getMaxPlayerHeight() + 1);

        if (!CoconutTreeHelpers.isBeachWorldgenGround(level.getBlockState(origin.below())))
        {
            return false;
        }

        final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = 0; y < totalHeight + 2; y++)
        {
            cursor.set(origin).move(0, y, 0);
            if (!EnvironmentHelpers.isWorldgenReplaceable(level, cursor))
            {
                return false;
            }
        }

        for (int i = 0; i < totalHeight; i++)
        {
            cursor.set(origin).move(0, i, 0);
            final int stage = i == totalHeight - 1 ? 1 : 0;
            setBlock(level, cursor, state.setValue(SeasonalPlantBlock.STAGE, stage).setValue(SeasonalPlantBlock.LIFECYCLE, Lifecycle.HEALTHY).setValue(CoconutPlantBlock.MATURE, true));
            if (level.getBlockEntity(cursor) instanceof CoconutBerryBushBlockEntity bush)
            {
                bush.setStemPos(origin);
                bush.setGrowthPlan(totalHeight, 0);
                bush.resetCounter();
                bush.resetFruitingStartTick();
                if (stage == 1)
                {
                    bush.resetLastPickedCounter();
                }
            }
        }
        return true;
    }
}
