package net.liukrast.blocknet.test;

import net.fabricmc.api.ModInitializer;
import net.liukrast.blocknet.api.BlockNetLookups;

public class DemoFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        DemoBlocks.registerBlocks();
        DemoBlocks.registerItems();
        DemoBlocks.registerBlockEntities();
        DemoBlocks.registerTests();
        // A second group of settings in the same block, opened on its own
        BlockNetLookups.CONFIGURABLE.registerForBlockEntity(
                (blockEntity, part) -> part.equals(DemoBlockEntity.LAMP) ? blockEntity.lamp : null, DemoBlocks.BLOCK_ENTITY);
    }
}
