package net.liukrast.blocknet.test;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.liukrast.blocknet.api.client.RegisterBlockNetVisualsCallback;

public class DemoFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        RegisterBlockNetVisualsCallback.EVENT.register(DemoClient::registerVisuals);
        if (!DemoClient.AUTO_TEST) return;
        ClientTickEvents.END_CLIENT_TICK.register(client -> AutoTest.tick());
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            ScreenEvents.beforeExtract(screen).register((s, graphics, mouseX, mouseY, partialTick) -> AutoTest.frameStarted());
            ScreenEvents.afterExtract(screen).register((s, graphics, mouseX, mouseY, partialTick) -> AutoTest.frameEnded());
        });
    }
}
