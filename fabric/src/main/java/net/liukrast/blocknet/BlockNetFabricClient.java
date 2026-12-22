package net.liukrast.blocknet;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.liukrast.blocknet.client.BlockNetThemes;
import net.liukrast.blocknet.client.BlockNetVisuals;
import net.liukrast.blocknet.client.SettingsSession;
import net.liukrast.blocknet.network.BlockNetNetworking;
import net.minecraft.server.packs.PackType;

public class BlockNetFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(BlockNetThemes.LISTENER_ID, BlockNetThemes.INSTANCE);
        ClientPlayNetworking.registerGlobalReceiver(BlockNetNetworking.State.TYPE, (payload, context) -> SettingsSession.onState(payload));
        ClientPlayNetworking.registerGlobalReceiver(BlockNetNetworking.Denied.TYPE, (payload, context) -> SettingsSession.onDenied(payload));
        // Later than the initializers of the other mods, which add their listeners there
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> BlockNetVisuals.init());
    }
}
