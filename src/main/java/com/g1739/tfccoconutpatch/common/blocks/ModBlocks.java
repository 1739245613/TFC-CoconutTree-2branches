package com.g1739.tfccoconutpatch.common.blocks;

import com.g1739.tfccoconutpatch.TFCCoconutPatch;
import com.g1739.tfccoconutpatch.common.blockentities.CoconutBerryBushBlockEntity;
import com.g1739.tfccoconutpatch.common.blockentities.ModBlockEntities;
import com.g1739.tfccoconutpatch.common.items.CoconutSaplingBlockItem;
import com.g1739.tfccoconutpatch.common.items.ModItems;
import com.g1739.tfccoconutpatch.common.util.ModClimateRanges;
import java.util.function.Function;
import java.util.function.Supplier;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.plant.fruit.Lifecycle;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static net.dries007.tfc.common.blocks.plant.fruit.Lifecycle.HEALTHY;

public final class ModBlocks
{
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, TFCCoconutPatch.MOD_ID);

    private static final Lifecycle[] COCONUT_STAGES = new Lifecycle[] {
        HEALTHY, HEALTHY, HEALTHY, HEALTHY, HEALTHY, HEALTHY,
        HEALTHY, HEALTHY, HEALTHY, HEALTHY, HEALTHY, HEALTHY
    };

    public static final RegistryObject<Block> COCONUT_PLANT = registerNoItem("plant/coconut_plant", () ->
        new CoconutPlantBlock(
            ExtendedProperties.of(MapColor.PLANT)
                .strength(0.5F)
                .sound(SoundType.GRASS)
                .randomTicks()
                .noOcclusion()
                .forceSolidOn()
                .blockEntity(() -> ModBlockEntities.COCONUT_BERRY_BUSH.get())
                .serverTicks((level, pos, state, blockEntity) -> CoconutBerryBushBlockEntity.serverTick(level, pos, state, (CoconutBerryBushBlockEntity) blockEntity))
                .flammableLikeLeaves(),
            ModItems.COCONUT,
            COCONUT_STAGES
        )
    );

    public static final RegistryObject<Block> DEAD_COCONUT_PLANT = registerNoItem("plant/dead_coconut_plant", () ->
        new DeadCoconutPlantBlock(
            ExtendedProperties.of(MapColor.PLANT)
                .strength(0.6F)
                .noOcclusion()
                .sound(SoundType.SWEET_BERRY_BUSH)
                .randomTicks()
                .blockEntity(() -> ModBlockEntities.COCONUT_TICK_COUNTER.get())
                .flammable(120, 90)
        )
    );

    public static final RegistryObject<Block> COCONUT_SAPLING = register("plant/coconut_sapling", () ->
        new CoconutSaplingBlock(
            ExtendedProperties.of(MapColor.PLANT)
                .noCollission()
                .randomTicks()
                .strength(0.0F)
                .sound(SoundType.GRASS)
                .blockEntity(() -> ModBlockEntities.COCONUT_TICKING_PLANT.get())
                .flammableLikeLeaves(),
            COCONUT_STAGES,
            COCONUT_PLANT,
            () -> CoconutPlantBlock.SAPLING_GROWTH_TICKS,
            ModClimateRanges.COCONUT_TREE
        ),
        block -> new CoconutSaplingBlockItem(block, ModClimateRanges.COCONUT_TREE, () -> CoconutPlantBlock.SAPLING_GROWTH_TICKS)
    );

    public static final RegistryObject<Block> POTTED_COCONUT_SAPLING = registerNoItem("plant/potted/coconut_sapling", () ->
        new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, COCONUT_SAPLING, BlockBehaviour.Properties.of().instabreak().noOcclusion())
    );

    private ModBlocks()
    {
    }

    public static void registerFlowerPotFlowers()
    {
        final FlowerPotBlock pot = (FlowerPotBlock) Blocks.FLOWER_POT;
        pot.addPlant(COCONUT_SAPLING.getId(), POTTED_COCONUT_SAPLING);
    }

    private static <T extends Block> RegistryObject<T> register(String name, Supplier<T> blockSupplier)
    {
        return register(name, blockSupplier, block -> new BlockItem(block, new Item.Properties()));
    }

    private static <T extends Block> RegistryObject<T> registerNoItem(String name, Supplier<T> blockSupplier)
    {
        return register(name, blockSupplier, null);
    }

    private static <T extends Block> RegistryObject<T> register(String name, Supplier<T> blockSupplier, Function<T, ? extends BlockItem> blockItemFactory)
    {
        final RegistryObject<T> block = BLOCKS.register(name, blockSupplier);
        if (blockItemFactory != null)
        {
            ModItems.ITEMS.register(name, () -> blockItemFactory.apply(block.get()));
        }
        return block;
    }
}
