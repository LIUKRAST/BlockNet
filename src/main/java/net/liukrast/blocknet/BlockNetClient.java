package net.liukrast.blocknet;

import net.liukrast.blocknet.client.BlockNetThemes;
import net.liukrast.blocknet.client.BlockNetVisuals;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

@Mod(value = BlockNetConstants.MOD_ID, dist = Dist.CLIENT)
public class BlockNetClient {
    public BlockNetClient(IEventBus bus) {
        bus.addListener(BlockNetVisuals::registerDefaults);
        bus.addListener((RegisterClientReloadListenersEvent event) -> event.registerReloadListener(BlockNetThemes.INSTANCE));
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(BlockNetVisuals::init));
    }
}
