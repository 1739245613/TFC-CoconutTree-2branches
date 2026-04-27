package com.g1739.tfccoconutpatch.common.items;

import com.g1739.tfccoconutpatch.TFCCoconutPatch;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems
{
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, TFCCoconutPatch.MOD_ID);

    public static final RegistryObject<Item> COCONUT = ITEMS.register("food/coconut", () ->
        new CoconutItem(new Item.Properties())
    );

    public static final RegistryObject<Item> OPEN_COCONUT = ITEMS.register("food/open_coconut", () ->
        new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationMod(0.3f).build()))
    );

    private ModItems()
    {
    }
}
