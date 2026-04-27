package com.g1739.tfccoconutpatch.common.blocks;

import com.g1739.tfccoconutpatch.common.blockentities.CoconutTickingPlantBlockEntity;
import com.g1739.tfccoconutpatch.common.util.CoconutTreeHelpers;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.plant.Plant;
import net.dries007.tfc.common.blocks.plant.fruit.FruitTreeSaplingBlock;
import net.dries007.tfc.common.blocks.plant.fruit.Lifecycle;
import net.dries007.tfc.common.blocks.soil.FarmlandBlock;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.calendar.ICalendar;
import net.dries007.tfc.util.climate.ClimateRange;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class CoconutSaplingBlock extends FruitTreeSaplingBlock
{
    private final Supplier<ClimateRange> coconutClimateRange;
    private final Supplier<Integer> growthTicks;

    public CoconutSaplingBlock(ExtendedProperties properties, Lifecycle[] stages, Supplier<? extends Block> block, Supplier<Integer> ticksToGrow, Supplier<ClimateRange> climateRange)
    {
        super(properties, block, () -> Math.max(1, ticksToGrow.get() / ICalendar.TICKS_IN_DAY), climateRange, stages);
        this.coconutClimateRange = climateRange;
        this.growthTicks = ticksToGrow;
    }

    @Override
    public void addHoeOverlayInfo(Level level, BlockPos pos, BlockState state, List<Component> text, boolean isDebug)
    {
        if (level.getBlockEntity(pos) instanceof CoconutTickingPlantBlockEntity sapling)
        {
            final BlockPos stemPos = sapling.getStemPos();
            final int hydration = CoconutTreeHelpers.getHydration(level, stemPos.below());
            final float temperature = CoconutTreeHelpers.getTemperature(level, pos, stemPos);
            final ClimateRange range = coconutClimateRange.get();

            text.add(FarmlandBlock.getHydrationTooltip(level, stemPos.below(), range, false, hydration));
            text.add(FarmlandBlock.getAverageTemperatureTooltip(level, stemPos, range, false));
            text.add(Component.translatable("tooltip.tfc_coconut_patch.sapling_space_requirement", CoconutPlantBlock.REQUIRED_GROWTH_SPACE, CoconutPlantBlock.REQUIRED_HEADROOM));
            if (block.get() instanceof CoconutPlantBlock coconutPlant)
            {
                final CoconutPlantBlock.GrowthSpaceCheck growthCheck = coconutPlant.getSaplingGrowthCheck(level, stemPos);
                text.add(Component.translatable(growthCheck.status().translationKey()));
                if (growthCheck.blockedPos() != null)
                {
                    text.add(Component.translatable("tooltip.tfc_coconut_patch.sapling_blocked_pos", String.format(Locale.ROOT, "%d, %d, %d", growthCheck.blockedPos().getX(), growthCheck.blockedPos().getY(), growthCheck.blockedPos().getZ())));
                }
            }
            text.add(Component.translatable("tooltip.tfc_coconut_patch.coconut_requirements", CoconutTreeHelpers.FRUITING_MIN_HYDRATION, String.format(Locale.ROOT, "%.0f", CoconutTreeHelpers.FRUITING_MIN_TEMPERATURE)));
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)
    {
        return InteractionResult.PASS;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random)
    {
        if (level.getBlockEntity(pos) instanceof CoconutTickingPlantBlockEntity counter)
        {
            final BlockPos stemPos = counter.getStemPos();
            final int hydration = CoconutTreeHelpers.getHydration(level, stemPos.below());
            final float temperature = CoconutTreeHelpers.getTemperature(level, pos, stemPos);
            if (!CoconutTreeHelpers.canSurvive(coconutClimateRange.get(), hydration, temperature))
            {
                level.setBlockAndUpdate(pos, TFCBlocks.PLANTS.get(Plant.DEAD_BUSH).get().defaultBlockState());
                return;
            }

            final long elapsedTicks = counter.getTicksSinceUpdate();
            if (elapsedTicks > getTicksToGrow())
            {
                createTree(level, pos, state, random, elapsedTicks - getTicksToGrow(), stemPos);
            }
        }
    }

    public void createTree(Level level, BlockPos pos, BlockState state, RandomSource random, long ticksToAdd, BlockPos stemPos)
    {
        if (block.get() instanceof CoconutPlantBlock coconutPlant)
        {
            coconutPlant.createFromSapling(level, pos, random, ticksToAdd, stemPos);
        }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack)
    {
        final BlockPos downPos = pos.below();
        final BlockState downState = level.getBlockState(downPos);
        if (Helpers.isBlock(downState, TFCTags.Blocks.FRUIT_TREE_BRANCH))
        {
            CoconutTickingPlantBlockEntity.setStemPos(level, pos, findBaseOfTree(level, downPos, downState));
        }
        CoconutTickingPlantBlockEntity.reset(level, pos);
    }

    protected BlockPos findBaseOfTree(Level level, BlockPos startPos, BlockState startState)
    {
        for (Direction dir : Direction.Plane.HORIZONTAL)
        {
            if (startState.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(dir)))
            {
                final BlockPos.MutableBlockPos mutablePos = startPos.mutable();
                mutablePos.move(dir);
                while (Helpers.isBlock(level.getBlockState(mutablePos), TFCTags.Blocks.FRUIT_TREE_BRANCH))
                {
                    mutablePos.move(Direction.DOWN);
                }
                return mutablePos.above();
            }
        }
        return startPos;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos)
    {
        return CoconutTreeHelpers.isCoconutGround(level.getBlockState(pos.below()));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
    }

    public long getTicksToGrow()
    {
        return growthTicks.get().longValue();
    }
}
