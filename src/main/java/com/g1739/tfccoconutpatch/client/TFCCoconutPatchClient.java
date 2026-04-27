package com.g1739.tfccoconutpatch.client;

import com.g1739.tfccoconutpatch.common.blocks.ModBlocks;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class TFCCoconutPatchClient
{
    private TFCCoconutPatchClient()
    {
    }

    public static void init(IEventBus bus)
    {
        bus.addListener(TFCCoconutPatchClient::onClientSetup);
    }

    private static void onClientSetup(FMLClientSetupEvent event)
    {
        event.enqueueWork(TFCCoconutPatchClient::registerRenderLayers);
    }

    public static void registerRenderLayers()
    {
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.COCONUT_PLANT.get(), RenderType.cutoutMipped());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.DEAD_COCONUT_PLANT.get(), RenderType.cutoutMipped());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.COCONUT_SAPLING.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.POTTED_COCONUT_SAPLING.get(), RenderType.cutout());
    }
}
