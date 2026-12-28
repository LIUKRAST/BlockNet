package net.liukrast.blocknet;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.liukrast.blocknet.client.FabricThemes;
import net.liukrast.blocknet.client.BlockNetVisuals;
import net.liukrast.blocknet.client.SettingsSession;
import net.liukrast.blocknet.network.BlockNetNetworking;
import net.minecraft.server.packs.PackType;

public class BlockNetFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new FabricThemes());
        ClientPlayNetworking.registerGlobalReceiver(BlockNetNetworking.State.TYPE, (payload, context) -> SettingsSession.onState(payload));
        ClientPlayNetworking.registerGlobalReceiver(BlockNetNetworking.Denied.TYPE, (payload, context) -> SettingsSession.onDenied(payload));
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> BlockNetVisuals.init());
    }
}
