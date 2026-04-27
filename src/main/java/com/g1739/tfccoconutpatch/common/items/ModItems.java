package com.g1739.tfccoconutpatch.common.items;

import com.g1739.tfccoconutpatch.TFCCoconutPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems
{
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, TFCCoconutPatch.MOD_ID);

    public static final DeferredHolder<Item, Item> COCONUT = ITEMS.register("food/coconut", () ->
        new CoconutItem(new Item.Properties())
    );

    public static final DeferredHolder<Item, Item> OPEN_COCONUT = ITEMS.register("food/open_coconut", () ->
        new Item(new Item.Properties())
    );

    private ModItems()
    {
    }
}
