package com.g1739.tfccoconutpatch.common.items;

import java.util.List;
import net.dries007.tfc.common.component.TFCComponents;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.util.Helpers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class CoconutItem extends Item
{
    public CoconutItem(Properties properties)
    {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        final ItemStack stack = player.getItemInHand(hand);
        final InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        final ItemStack otherStack = player.getItemInHand(otherHand);

        if (Helpers.isItem(otherStack, TFCTags.Items.TOOLS_CHISEL))
        {
            if (!level.isClientSide)
            {
                if (!player.getAbilities().instabuild)
                {
                    stack.shrink(1);
                    otherStack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(otherHand));
                }
                ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(ModItems.OPEN_COCONUT.get(), 2));
            }
            level.playSound(player, player.blockPosition(), SoundEvents.AXE_STRIP, SoundSource.PLAYERS, 0.8f, 1.1f);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        return super.use(level, player, hand);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected)
    {
        if (stack.has(DataComponents.FOOD))
        {
            stack.remove(DataComponents.FOOD);
        }
        if (stack.has(TFCComponents.FOOD.get()))
        {
            stack.remove(TFCComponents.FOOD.get());
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag tooltipFlag)
    {
        super.appendHoverText(stack, context, tooltip, tooltipFlag);
        tooltip.add(Component.translatable("tooltip.tfc_coconut_patch.whole_coconut.sapling").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.tfc_coconut_patch.whole_coconut.open_hand").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.tfc_coconut_patch.whole_coconut.open_crafting").withStyle(ChatFormatting.DARK_GRAY));
    }
}
