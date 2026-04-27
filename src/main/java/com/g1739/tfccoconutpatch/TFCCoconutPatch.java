package com.g1739.tfccoconutpatch;

import com.g1739.tfccoconutpatch.client.TFCCoconutPatchClient;
import com.g1739.tfccoconutpatch.common.blocks.ModBlocks;
import com.g1739.tfccoconutpatch.common.blockentities.ModBlockEntities;
import com.g1739.tfccoconutpatch.common.ModCreativeTabs;
import com.g1739.tfccoconutpatch.common.items.ModItems;
import com.g1739.tfccoconutpatch.common.world.ModFeatures;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(TFCCoconutPatch.MOD_ID)
public final class TFCCoconutPatch
{
    public static final String MOD_ID = "tfc_coconut_patch";

    public TFCCoconutPatch(IEventBus modBus, ModContainer ignoredContainer)
    {
        ModItems.ITEMS.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModFeatures.FEATURES.register(modBus);
        ModCreativeTabs.CREATIVE_TABS.register(modBus);

        modBus.addListener(this::commonSetup);
        modBus.addListener(this::clientSetup);
        modBus.addListener(ModCreativeTabs::onBuildCreativeTab);
    }

    private void commonSetup(FMLCommonSetupEvent event)
    {
        event.enqueueWork(ModBlocks::registerFlowerPotFlowers);
    }

    private void clientSetup(FMLClientSetupEvent event)
    {
        event.enqueueWork(TFCCoconutPatchClient::registerRenderLayers);
    }

    public static ResourceLocation id(String path)
    {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
