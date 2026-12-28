package net.liukrast.blocknet.platform;

import net.liukrast.blocknet.api.client.BlockNetVisualsRegistry;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public interface ClientPlatformHelper {
    void sendToServer(CustomPacketPayload payload);

    void registerVisuals(BlockNetVisualsRegistry registry);
}
