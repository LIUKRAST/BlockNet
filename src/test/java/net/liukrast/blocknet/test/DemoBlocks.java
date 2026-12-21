package net.liukrast.blocknet.test;

import net.liukrast.blocknet.api.BlockNetCapabilities;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(DemoBlocks.MOD_ID)
public class DemoBlocks {
    public static final String MOD_ID = "blocknet_test";

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);

    public static final DeferredBlock<Block> DEMO = BLOCKS.register("demo", () -> new DemoBlock(BlockBehaviour.Properties.of()));
    public static final DeferredBlock<Block> STRESS = BLOCKS.register("stress", () -> new DemoBlock(BlockBehaviour.Properties.of()));
    public static final DeferredBlock<Block> GAUGE = BLOCKS.register("gauge", () -> new DemoBlock(BlockBehaviour.Properties.of()));
    public static final DeferredItem<BlockItem> GAUGE_ITEM = ITEMS.registerSimpleBlockItem(GAUGE);
    public static final DeferredItem<BlockItem> DEMO_ITEM = ITEMS.registerSimpleBlockItem(DEMO);
    public static final DeferredItem<BlockItem> STRESS_ITEM = ITEMS.registerSimpleBlockItem(STRESS);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DemoBlockEntity>> BLOCK_ENTITY = BLOCK_ENTITIES.register("demo",
            () -> BlockEntityType.Builder.of(DemoBlockEntity::new, DEMO.get(), STRESS.get(), GAUGE.get()).build(null));

    public DemoBlocks(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        // A second group of settings in the same block, opened on its own
        bus.addListener((RegisterCapabilitiesEvent event) -> event.registerBlockEntity(BlockNetCapabilities.CONFIGURABLE, BLOCK_ENTITY.get(),
                (blockEntity, part) -> part.equals(DemoBlockEntity.LAMP) ? blockEntity.lamp : null));
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @Mod("blocknet_other")
    public static class OtherMod {}
}
