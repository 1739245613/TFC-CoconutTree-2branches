package com.g1739.tfccoconutpatch.common.items;

import com.g1739.tfccoconutpatch.common.blocks.CoconutPlantBlock;
import com.g1739.tfccoconutpatch.common.util.CoconutTreeHelpers;
import java.util.List;
import java.util.Locale;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import net.dries007.tfc.client.ClientHelpers;
import net.dries007.tfc.common.items.PlantableInfo;
import net.dries007.tfc.util.calendar.Calendars;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.dries007.tfc.util.climate.ClimateRange;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class CoconutSaplingBlockItem extends BlockItem implements PlantableInfo
{
    private final Supplier<ClimateRange> climateRange;
    private final LongSupplier growTicks;

    public CoconutSaplingBlockItem(Block block, Supplier<ClimateRange> climateRange, LongSupplier growTicks)
    {
        super(block, new Properties());
        this.climateRange = climateRange;
        this.growTicks = growTicks;
    }

    @Override
    public @Nullable ClimateRange getClimateRangeInfo()
    {
        return climateRange.get();
    }

    @Override
    public int getGrowthTimeInfo()
    {
        return (int) growTicks.getAsLong();
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag tooltipFlag)
    {
        super.appendHoverText(stack, context, tooltip, tooltipFlag);
        if (ClientHelpers.hasShiftDown())
        {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.tfc_coconut_patch.coconut_shift.summary1",
                String.format(Locale.ROOT, "%.0f", CoconutTreeHelpers.SURVIVAL_MIN_TEMPERATURE),
                CoconutTreeHelpers.SURVIVAL_MIN_HYDRATION
            ).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.tfc_coconut_patch.coconut_shift.summary2",
                String.format(Locale.ROOT, "%.0f", CoconutTreeHelpers.FRUITING_MIN_TEMPERATURE),
                CoconutTreeHelpers.FRUITING_MIN_HYDRATION
            ).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.tfc_coconut_patch.coconut_shift.summary3",
                Calendars.CLIENT.getTimeDelta(CoconutPlantBlock.SAPLING_GROWTH_TICKS),
                Calendars.CLIENT.getTimeDelta(CoconutPlantBlock.FRUITING_DELAY_TICKS),
                Calendars.CLIENT.getTimeDelta(CoconutPlantBlock.FRUIT_RIPENING_TICKS)
            ).withStyle(ChatFormatting.GRAY));
        }
    }
}
