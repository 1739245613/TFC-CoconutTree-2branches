package com.g1739.tfccoconutpatch.common.world;

import com.g1739.tfccoconutpatch.TFCCoconutPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModFeatures
{
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, TFCCoconutPatch.MOD_ID);

    public static final RegistryObject<CoconutPalmFruitTreeFeature> COCONUT_PALM = FEATURES.register("coconut_palm", () ->
        new CoconutPalmFruitTreeFeature(BlockStateConfiguration.CODEC)
    );

    private ModFeatures()
    {
    }
}
