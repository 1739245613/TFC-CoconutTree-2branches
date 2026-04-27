package com.g1739.tfccoconutpatch;

import com.g1739.tfccoconutpatch.client.TFCCoconutPatchClient;
import com.g1739.tfccoconutpatch.common.ModCreativeTabs;
import com.g1739.tfccoconutpatch.common.blockentities.ModBlockEntities;
import com.g1739.tfccoconutpatch.common.blocks.ModBlocks;
import com.g1739.tfccoconutpatch.common.items.ModItems;
import com.g1739.tfccoconutpatch.common.world.ModFeatures;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(TFCCoconutPatch.MOD_ID)
public final class TFCCoconutPatch
{
    public static final String MOD_ID = "tfc_coconut_patch";

    public TFCCoconutPatch()
    {
        final IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.ITEMS.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModFeatures.FEATURES.register(modBus);
        ModCreativeTabs.CREATIVE_TABS.register(modBus);

        modBus.addListener(this::commonSetup);
        modBus.addListener(ModCreativeTabs::onBuildCreativeTab);

        if (FMLEnvironment.dist == Dist.CLIENT)
        {
            TFCCoconutPatchClient.init(modBus);
        }
    }

    private void commonSetup(FMLCommonSetupEvent event)
    {
        event.enqueueWork(ModBlocks::registerFlowerPotFlowers);
    }

    public static ResourceLocation id(String path)
    {
        return new ResourceLocation(MOD_ID, path);
    }
}
