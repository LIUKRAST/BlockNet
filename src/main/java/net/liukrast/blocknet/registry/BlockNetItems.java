package net.liukrast.blocknet.registry;

import net.liukrast.blocknet.BlockNetConstants;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class BlockNetItems {
    private static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(BlockNetConstants.MOD_ID);

    public static final DeferredItem<Item> WRENCH = REGISTER.registerSimpleItem("wrench", new Item.Properties().stacksTo(1));

    private BlockNetItems() {}

    public static void init(IEventBus bus) {
        REGISTER.register(bus);
    }
}
