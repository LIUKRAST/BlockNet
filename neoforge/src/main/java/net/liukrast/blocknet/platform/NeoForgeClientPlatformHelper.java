package net.liukrast.blocknet.platform;

import net.liukrast.blocknet.api.client.BlockNetVisualsRegistry;
import net.liukrast.blocknet.api.client.RegisterBlockNetVisualsEvent;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public class NeoForgeClientPlatformHelper implements ClientPlatformHelper {
    @Override
    public void sendToServer(CustomPacketPayload payload) {
        ClientPacketDistributor.sendToServer(payload);
    }

    @Override
    public void registerVisuals(BlockNetVisualsRegistry registry) {
        // The event is a registry itself
        ModLoader.postEvent(new RegisterBlockNetVisualsEvent());
    }
}
