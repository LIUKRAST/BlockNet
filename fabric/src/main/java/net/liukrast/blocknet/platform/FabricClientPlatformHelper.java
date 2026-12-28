package net.liukrast.blocknet.platform;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.liukrast.blocknet.api.client.BlockNetVisualsRegistry;
import net.liukrast.blocknet.api.client.RegisterBlockNetVisualsCallback;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class FabricClientPlatformHelper implements ClientPlatformHelper {
    @Override
    public void sendToServer(CustomPacketPayload payload) {
        ClientPlayNetworking.send(payload);
    }

    @Override
    public void registerVisuals(BlockNetVisualsRegistry registry) {
        RegisterBlockNetVisualsCallback.EVENT.invoker().register(registry);
    }
}
