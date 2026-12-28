package net.liukrast.blocknet.test;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class DemoBlocks {
    public static final String MOD_ID = "blocknet_test";

    public static Block DEMO, STRESS, GAUGE;
    public static BlockEntityType<DemoBlockEntity> BLOCK_ENTITY;

    private DemoBlocks() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void registerBlocks() {
        DEMO = block("demo");
        STRESS = block("stress");
        GAUGE = block("gauge");
    }

    public static void registerItems() {
        for (Block block : new Block[]{DEMO, STRESS, GAUGE})
            Registry.register(BuiltInRegistries.ITEM, BuiltInRegistries.BLOCK.getKey(block), new BlockItem(block, new Item.Properties()));
    }

    public static void registerBlockEntities() {
        BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("demo"),
                BlockEntityType.Builder.of(DemoBlockEntity::new, DEMO, STRESS, GAUGE).build(null));
    }

    private static Block block(String name) {
        return Registry.register(BuiltInRegistries.BLOCK, id(name), new DemoBlock(BlockBehaviour.Properties.of()));
    }
}
