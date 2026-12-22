package net.liukrast.blocknet.registry;

import net.liukrast.blocknet.platform.Services;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public final class BlockNetItems {
    public static final Supplier<Item> WRENCH = Services.PLATFORM.registerItem("wrench", properties -> new Item(properties.stacksTo(1)));

    private BlockNetItems() {}

    /**
     * Loads the class, which registers the items.
     */
    public static void init() {}
}
