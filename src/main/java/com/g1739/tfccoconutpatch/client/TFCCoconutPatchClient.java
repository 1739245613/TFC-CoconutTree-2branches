package com.g1739.tfccoconutpatch.client;

import com.g1739.tfccoconutpatch.common.blocks.ModBlocks;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;

public final class TFCCoconutPatchClient
{
    private TFCCoconutPatchClient()
    {
    }

    public static void registerRenderLayers()
    {
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.COCONUT_PLANT.get(), RenderType.cutoutMipped());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.DEAD_COCONUT_PLANT.get(), RenderType.cutoutMipped());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.COCONUT_SAPLING.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.POTTED_COCONUT_SAPLING.get(), RenderType.cutout());
    }
}
