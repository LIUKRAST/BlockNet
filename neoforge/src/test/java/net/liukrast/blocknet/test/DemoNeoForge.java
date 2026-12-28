package net.liukrast.blocknet.test;

import net.liukrast.blocknet.api.BlockNetCapabilities;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(DemoBlocks.MOD_ID)
public class DemoNeoForge {
    public DemoNeoForge(IEventBus bus) {
        bus.addListener((RegisterEvent event) -> {
            var registry = event.getRegistryKey();
            if (registry.equals(Registries.BLOCK)) DemoBlocks.registerBlocks();
            else if (registry.equals(Registries.ITEM)) DemoBlocks.registerItems();
            else if (registry.equals(Registries.BLOCK_ENTITY_TYPE)) DemoBlocks.registerBlockEntities();
        });
        bus.addListener((RegisterGameTestsEvent event) -> event.register(SettingsGameTests.class));
        bus.addListener((RegisterCapabilitiesEvent event) -> event.registerBlockEntity(BlockNetCapabilities.CONFIGURABLE, DemoBlocks.BLOCK_ENTITY,
                (blockEntity, part) -> part.equals(DemoBlockEntity.LAMP) ? blockEntity.lamp : null));
    }

    @Mod("blocknet_other")
    public static class OtherMod {}
}
