package net.liukrast.blocknet.test;

import net.liukrast.blocknet.api.client.BlockNetIcon;
import net.liukrast.blocknet.api.client.BlockNetIcons;
import net.liukrast.blocknet.api.client.RegisterBlockNetVisualsEvent;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(value = DemoBlocks.MOD_ID, dist = Dist.CLIENT)
public class DemoClient {
    public DemoClient(IEventBus bus) {
        bus.addListener(DemoClient::registerVisuals);
        if (Boolean.getBoolean("blocknet.autoTest")) AutoTest.start();
    }

    private static void registerVisuals(RegisterBlockNetVisualsEvent event) {
        event.registerRow(FriendsSetting.TYPE, (setting, context) -> new FriendsRow(context));
        event.registerRow(KeySetting.TYPE, (setting, context) -> new KeyRow(context));
        event.registerIcon(DemoBlockEntity.BEHAVIOUR, BlockNetIcons.WRENCH);
        event.registerIcon(DemoBlockEntity.SECURITY, BlockNetIcons.LOCK);
        event.registerIcon(DemoBlockEntity.OTHER_SECURITY, BlockNetIcon.item(() -> Items.BELL));
        event.registerIcon(DemoBlockEntity.VISUAL, BlockNetIcons.EYE);
    }
}
