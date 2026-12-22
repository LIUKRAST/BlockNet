package net.liukrast.blocknet.test;

import net.liukrast.blocknet.api.client.RegisterBlockNetVisualsEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = DemoBlocks.MOD_ID, dist = Dist.CLIENT)
public class DemoNeoForgeClient {
    public DemoNeoForgeClient(IEventBus bus) {
        bus.addListener((RegisterBlockNetVisualsEvent event) -> DemoClient.registerVisuals(event));
        if (!DemoClient.AUTO_TEST) return;
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> AutoTest.tick());
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Render.Pre event) -> AutoTest.frameStarted());
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Render.Post event) -> AutoTest.frameEnded());
    }
}
