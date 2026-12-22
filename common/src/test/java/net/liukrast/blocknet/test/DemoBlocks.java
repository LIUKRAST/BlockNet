package net.liukrast.blocknet.test;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.Set;

/**
 * The blocks of the demo. Each loader calls the methods when its registries are open, in this order.
 */
public final class DemoBlocks {
    public static final String MOD_ID = "blocknet_test";

    public static Block DEMO, STRESS, GAUGE;
    public static BlockEntityType<DemoBlockEntity> BLOCK_ENTITY;

    private DemoBlocks() {}

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void registerBlocks() {
        DEMO = block("demo");
        STRESS = block("stress");
        GAUGE = block("gauge");
    }

    public static void registerItems() {
        for (Block block : new Block[]{DEMO, STRESS, GAUGE}) {
            var key = ResourceKey.create(Registries.ITEM, BuiltInRegistries.BLOCK.getKey(block));
            Registry.register(BuiltInRegistries.ITEM, key, new BlockItem(block, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
        }
    }

    public static void registerBlockEntities() {
        BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("demo"),
                new BlockEntityType<>(DemoBlockEntity::new, Set.of(DEMO, STRESS, GAUGE)));
    }

    /**
     * The functions are run by the tests in {@code data/blocknet_test/test_instance}.
     */
    public static void registerTests() {
        SettingsGameTests.ALL.forEach((name, test) -> Registry.register(BuiltInRegistries.TEST_FUNCTION, id(name), test));
    }

    private static Block block(String name) {
        var key = ResourceKey.create(Registries.BLOCK, id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, new DemoBlock(BlockBehaviour.Properties.of().setId(key)));
    }
}
