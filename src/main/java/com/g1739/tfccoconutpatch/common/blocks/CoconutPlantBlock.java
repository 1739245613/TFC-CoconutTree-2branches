package com.g1739.tfccoconutpatch.common.blocks;

import com.g1739.tfccoconutpatch.common.blockentities.CoconutBerryBushBlockEntity;
import com.g1739.tfccoconutpatch.common.blockentities.CoconutTickCounterBlockEntity;
import com.g1739.tfccoconutpatch.common.items.ModItems;
import com.g1739.tfccoconutpatch.common.util.CoconutTreeHelpers;
import com.g1739.tfccoconutpatch.common.util.ModClimateRanges;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blockentities.BerryBushBlockEntity;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.plant.fruit.IBushBlock;
import net.dries007.tfc.common.blocks.plant.fruit.Lifecycle;
import net.dries007.tfc.common.blocks.plant.fruit.SeasonalPlantBlock;
import net.dries007.tfc.common.blocks.soil.FarmlandBlock;
import net.dries007.tfc.common.blocks.soil.HoeOverlayBlock;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.calendar.Calendars;
import net.dries007.tfc.util.calendar.ICalendar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.ticks.TickPriority;
import org.jetbrains.annotations.Nullable;

public class CoconutPlantBlock extends SeasonalPlantBlock implements HoeOverlayBlock, IBushBlock
{
    private static final int FINAL_TOP_STAGE = 1;
    public static final BooleanProperty MATURE = BooleanProperty.create("mature");
    public static final int SAPLING_GROWTH_TICKS = 6 * ICalendar.TICKS_IN_DAY;
    public static final int TRUNK_GROWTH_TICKS = 6 * ICalendar.TICKS_IN_DAY;
    public static final int FRUITING_DELAY_TICKS = 8 * ICalendar.TICKS_IN_DAY;
    public static final int FRUIT_RIPENING_TICKS = 8 * ICalendar.TICKS_IN_DAY;
    public static final int REQUIRED_GROWTH_SPACE = 6;
    public static final int REQUIRED_HEADROOM = 1;
    private static final int FIRST_BURST_MIN = 2;
    private static final int FIRST_BURST_MAX = 3;
    private static final int SECOND_BURST_MIN = 2;
    private static final int SECOND_BURST_MAX = 3;
    private static final int MIN_TOTAL_PLAYER_HEIGHT = FIRST_BURST_MIN + SECOND_BURST_MIN;
    private static final int MAX_TOTAL_PLAYER_HEIGHT = FIRST_BURST_MAX + SECOND_BURST_MAX;
    private static final int STICK_DROP_MIN = 4;
    private static final int STICK_DROP_MAX = 7;
    private static final int MATURE_OPEN_COCONUT_DROPS = 4;
    private static final VoxelShape TRUNK_0_YOUNG = box(6.1, 0.0, 6.1, 9.9, 16.0, 9.9);
    private static final VoxelShape TRUNK_0_MATURE = box(6.1, 0.0, 6.1, 9.9, 16.0, 9.9);
    private static final VoxelShape TRUNK_1 = box(6.1, 0.0, 6.1, 9.9, 16.0, 9.9);
    private static int suppressTopKillDuringBulkRemoval = 0;
    private static int suppressFallbackLootDuringPlayerDestroy = 0;

    public enum GrowthSpaceStatus
    {
        READY("tooltip.tfc_coconut_patch.sapling_space_ready"),
        BLOCKED_TRUNK("tooltip.tfc_coconut_patch.sapling_space_blocked"),
        BLOCKED_HEADROOM("tooltip.tfc_coconut_patch.sapling_headroom_blocked");

        private final String translationKey;

        GrowthSpaceStatus(String translationKey)
        {
            this.translationKey = translationKey;
        }

        public String translationKey()
        {
            return translationKey;
        }
    }

    public static final class GrowthSpaceCheck
    {
        private static final GrowthSpaceCheck READY = new GrowthSpaceCheck(GrowthSpaceStatus.READY, null);

        private final GrowthSpaceStatus status;
        @Nullable private final BlockPos blockedPos;

        private GrowthSpaceCheck(GrowthSpaceStatus status, @Nullable BlockPos blockedPos)
        {
            this.status = status;
            this.blockedPos = blockedPos;
        }

        public static GrowthSpaceCheck ready()
        {
            return READY;
        }

        public static GrowthSpaceCheck blocked(GrowthSpaceStatus status, BlockPos blockedPos)
        {
            return new GrowthSpaceCheck(status, blockedPos.immutable());
        }

        public boolean canGrow()
        {
            return status == GrowthSpaceStatus.READY;
        }

        public GrowthSpaceStatus status()
        {
            return status;
        }

        @Nullable
        public BlockPos blockedPos()
        {
            return blockedPos;
        }
    }

    public static void kill(Level level, BlockPos pos)
    {
        if (!level.isClientSide)
        {
            final BlockState deadState = ModBlocks.DEAD_COCONUT_PLANT.get().defaultBlockState();
            final BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
            convert(level, mutable.set(pos), deadState, Direction.UP);
            convert(level, mutable.set(pos.below()), deadState, Direction.DOWN);
        }
    }

    private static void convert(Level level, BlockPos.MutableBlockPos pos, BlockState deadState, Direction direction)
    {
        while (Helpers.isBlock(level.getBlockState(pos), ModBlocks.COCONUT_PLANT.get()))
        {
            final BlockState foundState = level.getBlockState(pos);
            level.setBlockAndUpdate(pos, deadState.setValue(STAGE, foundState.getValue(STAGE)));
            if (level.getBlockEntity(pos) instanceof CoconutTickCounterBlockEntity counter)
            {
                counter.resetCounter();
            }
            pos.move(direction);
        }
    }

    public CoconutPlantBlock(ExtendedProperties properties, Supplier<? extends Item> productItem, Lifecycle[] stages)
    {
        super(properties, ModClimateRanges.COCONUT_TREE, productItem, stages);
        registerDefaultState(defaultBlockState().setValue(LIFECYCLE, Lifecycle.HEALTHY).setValue(STAGE, 0).setValue(MATURE, false));
    }

    public static int getMinPlayerHeight()
    {
        return MIN_TOTAL_PLAYER_HEIGHT;
    }

    public static int getMaxPlayerHeight()
    {
        return MAX_TOTAL_PLAYER_HEIGHT;
    }

    public void createFromSapling(Level level, BlockPos pos, RandomSource random, long ticksToAdd, BlockPos stemPos)
    {
        final GrowthSpaceCheck growthCheck = getSaplingGrowthCheck(level, stemPos);
        if (!growthCheck.canGrow())
        {
            return;
        }

        final int plannedTotalHeight = random.nextInt(MIN_TOTAL_PLAYER_HEIGHT, MAX_TOTAL_PLAYER_HEIGHT + 1);
        final int minFirstBurstHeight = Math.max(FIRST_BURST_MIN, plannedTotalHeight - SECOND_BURST_MAX);
        final int maxFirstBurstHeight = Math.min(FIRST_BURST_MAX, plannedTotalHeight - SECOND_BURST_MIN);
        final int firstStageHeight = random.nextInt(minFirstBurstHeight, maxFirstBurstHeight + 1);

        buildTree(level, stemPos, firstStageHeight, FINAL_TOP_STAGE, ticksToAdd, 1, plannedTotalHeight, false);
        scheduleTopTick(level, stemPos, firstStageHeight);
    }

    public GrowthSpaceCheck getSaplingGrowthCheck(Level level, BlockPos stemPos)
    {
        return inspectGrowthSpace(level, stemPos, 0, REQUIRED_GROWTH_SPACE);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random)
    {
        final BlockPos stemPos = getStemPos(level, pos);
        final int hydration = CoconutTreeHelpers.getHydration(level, stemPos.below());
        final float temperature = CoconutTreeHelpers.getTemperature(level, pos, stemPos);

        if (CoconutTreeHelpers.canSurvive(climateRange.get(), hydration, temperature))
        {
            tick(state, level, pos, random);
        }
        else
        {
            kill(level, pos);
        }
    }

    @Override
    public void onUpdate(Level level, BlockPos pos, BlockState state)
    {
        if (level.getBlockEntity(pos) instanceof CoconutBerryBushBlockEntity plant)
        {
            final BlockPos stemPos = getStemPos(level, pos);
            syncMatureSegments(level, stemPos);
            final int hydration = CoconutTreeHelpers.getHydration(level, stemPos.below());
            final float temperature = CoconutTreeHelpers.getTemperature(level, pos, stemPos);
            final boolean matureTop = state.getValue(STAGE) >= FINAL_TOP_STAGE && !plant.hasRemainingGrowthBursts();
            final boolean canFruit = matureTop && CoconutTreeHelpers.canFruit(hydration, temperature);
            final Lifecycle expected;

            if (!canFruit)
            {
                plant.resetFruitingStartTick();
                expected = Lifecycle.HEALTHY;
            }
            else
            {
                final long currentTick = Calendars.SERVER.getTicks();
                plant.beginFruitingCycle(currentTick);
                final long elapsed = plant.getFruitingElapsedTicks(currentTick);
                if (elapsed >= getFruitingDelayTicks() + getFruitRipeningTicks())
                {
                    expected = Lifecycle.FRUITING;
                }
                else if (elapsed >= getFruitingDelayTicks())
                {
                    expected = Lifecycle.FLOWERING;
                }
                else
                {
                    expected = Lifecycle.HEALTHY;
                }
            }

            final Lifecycle updatedLifecycle = state.getValue(LIFECYCLE).advanceTowards(expected);
            final BlockState newState = state.setValue(LIFECYCLE, updatedLifecycle);

            if (state != newState)
            {
                level.setBlock(pos, newState, 3);
            }

            tryAdvanceGrowth(level, pos, newState, plant);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rand)
    {
        onUpdate(level, pos, state);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)
    {
        if (state.getValue(STAGE) < FINAL_TOP_STAGE)
        {
            return InteractionResult.PASS;
        }
        final InteractionResult result = super.use(state, level, pos, player, hand, hit);
        if (result.consumesAction() && level.getBlockEntity(pos) instanceof CoconutBerryBushBlockEntity bush)
        {
            bush.resetFruitingStartTick();
            if (!level.isClientSide)
            {
                final BlockPos stemPos = getStemPos(level, pos);
                scheduleTopTick(level, stemPos, getCurrentHeight(level, stemPos));
            }
        }
        return result;
    }

    @Override
    public BlockState stateAfterPicking(BlockState state)
    {
        return state.setValue(LIFECYCLE, Lifecycle.HEALTHY);
    }

    @Override
    public void addHoeOverlayInfo(Level level, BlockPos pos, BlockState state, List<Component> text, boolean isDebug)
    {
        if (level.getBlockEntity(pos) instanceof BerryBushBlockEntity)
        {
            final BlockPos stemPos = getStemPos(level, pos);
            final int hydration = CoconutTreeHelpers.getHydration(level, stemPos.below());
            final float temperature = CoconutTreeHelpers.getTemperature(level, pos, stemPos);

            text.add(FarmlandBlock.getHydrationTooltip(level, stemPos.below(), climateRange.get(), false, hydration));
            text.add(FarmlandBlock.getAverageTemperatureTooltip(level, stemPos, climateRange.get(), false));
            text.add(Component.translatable("tooltip.tfc_coconut_patch.coconut_requirements", CoconutTreeHelpers.FRUITING_MIN_HYDRATION, String.format(Locale.ROOT, "%.0f", CoconutTreeHelpers.FRUITING_MIN_TEMPERATURE)));
        }
    }

    @Override
    public ItemStack getProductItem(RandomSource random)
    {
        return new ItemStack(productItem.get(), 6);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return switch (state.getValue(STAGE))
        {
            case 0 -> isMature(state) ? TRUNK_0_MATURE : TRUNK_0_YOUNG;
            case 1 -> TRUNK_1;
            default -> Shapes.block();
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        super.createBlockStateDefinition(builder.add(MATURE));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return getShape(state, level, pos, context);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity)
    {
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player)
    {
        if (!level.isClientSide)
        {
            suppressFallbackLootDuringPlayerDestroy++;
            destroyWholeTree(level, pos, player, !player.isCreative());
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity tile, ItemStack stack)
    {
        try
        {
            super.playerDestroy(level, player, pos, Blocks.AIR.defaultBlockState(), tile, stack);
        }
        finally
        {
            if (!level.isClientSide && suppressFallbackLootDuringPlayerDestroy > 0)
            {
                suppressFallbackLootDuringPlayerDestroy--;
            }
        }
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params)
    {
        if (suppressFallbackLootDuringPlayerDestroy > 0 && state.getValue(STAGE) >= FINAL_TOP_STAGE)
        {
            return List.of();
        }
        return super.getDrops(state, params);
    }

    protected void grow(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, int cycles)
    {
        if (state.getValue(STAGE) == 1 && level.getBlockEntity(pos) instanceof CoconutBerryBushBlockEntity bush && bush.hasRemainingGrowthBursts())
        {
            final BlockPos stemPos = getStemPos(level, pos);
            final int currentHeight = getCurrentHeight(level, stemPos);
            final int plannedTotalHeight = bush.getPlannedTotalHeight();
            final int remainingGrowthBursts = Math.max(0, bush.getRemainingGrowthBursts() - 1);
            if (plannedTotalHeight <= currentHeight)
            {
                bush.setGrowthPlan(plannedTotalHeight, 0);
                scheduleTopTick(level, stemPos, currentHeight);
                return;
            }

            if (!getGrowthBurstCheck(level, stemPos, plannedTotalHeight).canGrow())
            {
                return;
            }

            buildTree(level, stemPos, plannedTotalHeight, FINAL_TOP_STAGE, 0L, remainingGrowthBursts, plannedTotalHeight, remainingGrowthBursts == 0);
            scheduleTopTick(level, stemPos, plannedTotalHeight);
        }
    }

    private void tryAdvanceGrowth(Level level, BlockPos pos, BlockState state, CoconutBerryBushBlockEntity plant)
    {
        if (!(level instanceof ServerLevel serverLevel) || state.getValue(STAGE) != FINAL_TOP_STAGE || !state.getValue(LIFECYCLE).active() || !plant.hasRemainingGrowthBursts())
        {
            return;
        }

        final BlockPos stemPos = getStemPos(level, pos);
        final int maxCycles = (int) (plant.getTicksSinceUpdate() / (long) TRUNK_GROWTH_TICKS);
        if (maxCycles < 1 || !getGrowthBurstCheck(level, stemPos, plant.getPlannedTotalHeight()).canGrow())
        {
            return;
        }

        plant.resetCounter();
        grow(state, serverLevel, pos, serverLevel.random, 0);
    }

    private void buildTree(Level level, BlockPos stemPos, int totalHeight, int topStage, long carriedTicks, int remainingGrowthBursts, int plannedTotalHeight, boolean mature)
    {
        final BlockState baseState = defaultBlockState().setValue(LIFECYCLE, Lifecycle.HEALTHY).setValue(MATURE, mature);
        for (int i = 0; i < totalHeight; i++)
        {
            final BlockPos segmentPos = stemPos.above(i);
            final int stage = i == totalHeight - 1 ? topStage : 0;
            level.setBlockAndUpdate(segmentPos, baseState.setValue(STAGE, stage));
            if (level.getBlockEntity(segmentPos) instanceof CoconutBerryBushBlockEntity bush)
            {
                bush.resetCounter();
                bush.setStemPos(stemPos);
                bush.setGrowthPlan(plannedTotalHeight, remainingGrowthBursts);
                bush.resetFruitingStartTick();
                if (i == totalHeight - 1 && mature && remainingGrowthBursts == 0)
                {
                    bush.resetLastPickedCounter();
                }
                if (i == totalHeight - 1 && carriedTicks > 0)
                {
                    bush.increaseCounter(carriedTicks);
                }
            }
        }
    }

    private long getFruitingDelayTicks()
    {
        return FRUITING_DELAY_TICKS;
    }

    private long getFruitRipeningTicks()
    {
        return FRUIT_RIPENING_TICKS;
    }

    private void scheduleTopTick(Level level, BlockPos stemPos, int totalHeight)
    {
        level.scheduleTick(stemPos.above(totalHeight - 1), this, 20, TickPriority.NORMAL);
    }

    private void syncMatureSegments(Level level, BlockPos stemPos)
    {
        final int height = getCurrentHeight(level, stemPos);
        if (height <= 0)
        {
            return;
        }

        final BlockPos topPos = stemPos.above(height - 1);
        final BlockState topState = level.getBlockState(topPos);
        if (!Helpers.isBlock(topState, this) || topState.getValue(STAGE) < FINAL_TOP_STAGE || !isMature(topState))
        {
            return;
        }

        for (int i = 0; i < height; i++)
        {
            final BlockPos segmentPos = stemPos.above(i);
            final BlockState segmentState = level.getBlockState(segmentPos);
            if (!Helpers.isBlock(segmentState, this) || isMature(segmentState))
            {
                continue;
            }
            level.setBlock(segmentPos, segmentState.setValue(MATURE, true), 3);
        }
    }

    private static int getCurrentHeight(Level level, BlockPos stemPos)
    {
        int height = 0;
        while (Helpers.isBlock(level.getBlockState(stemPos.above(height)), ModBlocks.COCONUT_PLANT.get()))
        {
            height++;
        }
        return height;
    }

    private static int getWholeTreeHeight(Level level, BlockPos stemPos)
    {
        int height = 0;
        while (isAnyCoconutTreeSegment(level.getBlockState(stemPos.above(height))))
        {
            height++;
        }
        return height;
    }

    private GrowthSpaceCheck getGrowthBurstCheck(Level level, BlockPos stemPos, int plannedTotalHeight)
    {
        return inspectGrowthSpace(level, stemPos, getCurrentHeight(level, stemPos), plannedTotalHeight);
    }

    private GrowthSpaceCheck inspectGrowthSpace(Level level, BlockPos stemPos, int currentHeight, int requestedTotalHeight)
    {
        for (int height = currentHeight + 1; height <= requestedTotalHeight; height++)
        {
            final BlockPos nextPos = stemPos.above(height - 1);
            if (!canPlaceGrowthBlock(level, nextPos, stemPos))
            {
                return GrowthSpaceCheck.blocked(GrowthSpaceStatus.BLOCKED_TRUNK, nextPos);
            }
        }

        final BlockPos blockedHeadroomPos = findBlockedHeadroom(level, stemPos.above(requestedTotalHeight - 1));
        if (blockedHeadroomPos != null)
        {
            return GrowthSpaceCheck.blocked(GrowthSpaceStatus.BLOCKED_HEADROOM, blockedHeadroomPos);
        }
        return GrowthSpaceCheck.ready();
    }

    private boolean canPlaceGrowthBlock(Level level, BlockPos pos, BlockPos stemPos)
    {
        final BlockState state = level.getBlockState(pos);
        return (Helpers.isBlock(state, this) || Helpers.isBlock(state, ModBlocks.COCONUT_SAPLING.get()) || state.canBeReplaced())
            && CoconutTreeHelpers.canGrowUpward(level, stemPos, pos);
    }

    @Nullable
    private BlockPos findBlockedHeadroom(Level level, BlockPos topPos)
    {
        for (int i = 1; i <= REQUIRED_HEADROOM; i++)
        {
            final BlockPos headroomPos = topPos.above(i);
            final BlockState state = level.getBlockState(headroomPos);
            if (!state.canBeReplaced() && !CoconutTreeHelpers.allowsSkyGrowth(level, headroomPos, state))
            {
                return headroomPos;
            }
        }
        return null;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving)
    {
        if (suppressTopKillDuringBulkRemoval == 0 && state.getValue(STAGE) >= FINAL_TOP_STAGE && newState.isAir())
        {
            kill(level, pos);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos)
    {
        final BlockState belowState = level.getBlockState(pos.below());
        return CoconutTreeHelpers.isCoconutGround(belowState) || Helpers.isBlock(belowState, TFCTags.Blocks.ANY_SPREADING_BUSH) || Helpers.isBlock(belowState, this);
    }

    protected BlockPos getStemPos(Level level, BlockPos pos)
    {
        BlockPos stemPos = pos;
        if (level.getBlockEntity(pos) instanceof CoconutBerryBushBlockEntity bush)
        {
            final BlockPos storedStemPos = bush.getStemPos();
            if (Helpers.isBlock(level.getBlockState(storedStemPos), this))
            {
                stemPos = storedStemPos;
            }
        }

        while (Helpers.isBlock(level.getBlockState(stemPos.below()), this))
        {
            stemPos = stemPos.below();
        }
        return stemPos;
    }

    private static boolean isMature(BlockState state)
    {
        return state.hasProperty(MATURE) && state.getValue(MATURE);
    }

    private static boolean isAnyCoconutTreeSegment(BlockState state)
    {
        return Helpers.isBlock(state, ModBlocks.COCONUT_PLANT.get()) || Helpers.isBlock(state, ModBlocks.DEAD_COCONUT_PLANT.get());
    }

    private void destroyWholeTree(Level level, BlockPos pos, Player player, boolean dropLoot)
    {
        final BlockPos stemPos = getStemPos(level, pos);
        final int height = getWholeTreeHeight(level, stemPos);
        if (height <= 0)
        {
            return;
        }

        final BlockState topState = level.getBlockState(stemPos.above(height - 1));

        suppressTopKillDuringBulkRemoval++;
        try
        {
            for (int i = 0; i < height; i++)
            {
                final BlockPos segmentPos = stemPos.above(i);
                if (!segmentPos.equals(pos) && isAnyCoconutTreeSegment(level.getBlockState(segmentPos)))
                {
                    level.setBlock(segmentPos, Blocks.AIR.defaultBlockState(), 35);
                }
            }
        }
        finally
        {
            suppressTopKillDuringBulkRemoval--;
        }

        if (dropLoot)
        {
            dropWholeTreeLoot(level, pos, topState);
        }
    }

    private void dropWholeTreeLoot(Level level, BlockPos pos, BlockState topState)
    {
        final RandomSource random = level.getRandom();
        final boolean matureTree = Helpers.isBlock(topState, ModBlocks.COCONUT_PLANT.get())
            && topState.getValue(STAGE) >= FINAL_TOP_STAGE;
        final boolean fullyFruitingTree = matureTree && topState.getValue(LIFECYCLE) == Lifecycle.FRUITING;
        final int stickCount = STICK_DROP_MIN + random.nextInt(STICK_DROP_MAX - STICK_DROP_MIN + 1);

        popResource(level, pos, new ItemStack(Items.STICK, stickCount));
        popResource(level, pos, new ItemStack(ModBlocks.COCONUT_SAPLING.get()));

        if (fullyFruitingTree)
        {
            popResource(level, pos, new ItemStack(ModItems.OPEN_COCONUT.get(), MATURE_OPEN_COCONUT_DROPS));
        }
    }
}
