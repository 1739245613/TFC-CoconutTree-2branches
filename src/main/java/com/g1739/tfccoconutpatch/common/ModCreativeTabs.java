package com.g1739.tfccoconutpatch.common;

import com.g1739.tfccoconutpatch.TFCCoconutPatch;
import com.g1739.tfccoconutpatch.common.blocks.ModBlocks;
import com.g1739.tfccoconutpatch.common.items.ModItems;
import net.dries007.tfc.common.TFCCreativeTabs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs
{
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TFCCoconutPatch.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = CREATIVE_TABS.register("main", () -> CreativeModeTab.builder()
        .icon(() -> new ItemStack(ModItems.COCONUT.get()))
        .title(Component.translatable("itemGroup." + TFCCoconutPatch.MOD_ID))
        .displayItems((parameters, output) -> {
            accept(output, ModItems.COCONUT.get());
            accept(output, ModItems.OPEN_COCONUT.get());
            accept(output, ModBlocks.COCONUT_SAPLING.get());
        })
        .build());

    private ModCreativeTabs()
    {
    }

    public static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event)
    {
        if (event.getTab() == TFCCreativeTabs.FOOD.tab().get())
        {
            acceptParentOnly(event, ModItems.COCONUT.get());
            acceptParentOnly(event, ModItems.OPEN_COCONUT.get());
        }
        else if (event.getTab() == TFCCreativeTabs.FLORA.tab().get())
        {
            acceptParentOnly(event, ModBlocks.COCONUT_SAPLING.get());
        }
    }

    private static void accept(CreativeModeTab.Output output, ItemLike item)
    {
        output.accept(item);
    }

    private static void acceptParentOnly(CreativeModeTab.Output output, ItemLike item)
    {
        output.accept(item, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
    }
}
