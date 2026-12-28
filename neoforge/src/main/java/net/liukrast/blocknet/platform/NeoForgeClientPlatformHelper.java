package net.liukrast.blocknet.platform;

import net.liukrast.blocknet.api.client.BlockNetVisualsRegistry;
import net.liukrast.blocknet.api.client.RegisterBlockNetVisualsEvent;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.network.PacketDistributor;

public class NeoForgeClientPlatformHelper implements ClientPlatformHelper {
    @Override
    public void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    @Override
    public void registerVisuals(BlockNetVisualsRegistry registry) {
        ModLoader.postEvent(new RegisterBlockNetVisualsEvent());
    }
}
