package net.liukrast.blocknet.registry;

import net.liukrast.blocknet.BlockNetConstants;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class BlockNetItems {
    private static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(BlockNetConstants.MOD_ID);

    public static final DeferredItem<Item> WRENCH = REGISTER.registerSimpleItem("wrench", new Item.Properties().stacksTo(1));

    private BlockNetItems() {}

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
        bus.addListener(BlockNetItems::addToCreativeTab);
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) event.accept(WRENCH);
    }
}
