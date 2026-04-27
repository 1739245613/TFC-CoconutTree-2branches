package com.g1739.tfccoconutpatch.common.blockentities;

import com.g1739.tfccoconutpatch.TFCCoconutPatch;
import com.g1739.tfccoconutpatch.common.blocks.ModBlocks;
import net.dries007.tfc.util.registry.RegistrationHelpers;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities
{
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TFCCoconutPatch.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoconutTickCounterBlockEntity>> COCONUT_TICK_COUNTER =
        RegistrationHelpers.register(BLOCK_ENTITIES, "coconut_tick_counter", CoconutTickCounterBlockEntity::new, () -> ModBlocks.DEAD_COCONUT_PLANT.get());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoconutTickingPlantBlockEntity>> COCONUT_TICKING_PLANT =
        RegistrationHelpers.register(BLOCK_ENTITIES, "coconut_ticking_plant", CoconutTickingPlantBlockEntity::new, () -> ModBlocks.COCONUT_SAPLING.get());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoconutBerryBushBlockEntity>> COCONUT_BERRY_BUSH =
        RegistrationHelpers.register(BLOCK_ENTITIES, "coconut_berry_bush", CoconutBerryBushBlockEntity::new, () -> ModBlocks.COCONUT_PLANT.get());

    private ModBlockEntities()
    {
    }
}
