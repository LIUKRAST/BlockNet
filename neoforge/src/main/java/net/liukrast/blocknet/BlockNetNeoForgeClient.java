package net.liukrast.blocknet;

import net.liukrast.blocknet.client.BlockNetThemes;
import net.liukrast.blocknet.client.BlockNetVisuals;
import net.liukrast.blocknet.client.SettingsSession;
import net.liukrast.blocknet.network.BlockNetNetworking;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

@Mod(value = BlockNetConstants.MOD_ID, dist = Dist.CLIENT)
public class BlockNetNeoForgeClient {
    public BlockNetNeoForgeClient(IEventBus bus) {
        bus.addListener((AddClientReloadListenersEvent event) -> event.addListener(BlockNetThemes.LISTENER_ID, BlockNetThemes.INSTANCE));
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(BlockNetVisuals::init));
        bus.addListener((RegisterClientPayloadHandlersEvent event) -> {
            event.register(BlockNetNetworking.State.TYPE, (payload, context) -> SettingsSession.onState(payload));
            event.register(BlockNetNetworking.Denied.TYPE, (payload, context) -> SettingsSession.onDenied(payload));
        });
    }
}
