package net.liukrast.blocknet.registry;

import net.liukrast.blocknet.platform.Services;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public final class BlockNetItems {
    public static final Supplier<Item> WRENCH = Services.PLATFORM.registerItem("wrench", properties -> new Item(properties.stacksTo(1)));

    /**
     * The creative tab with the wrench. The constant of Minecraft is private.
     */
    public static final ResourceKey<CreativeModeTab> TAB =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("tools_and_utilities"));

    private BlockNetItems() {}

    /**
     * Loads the class, which registers the items.
     */
    public static void init() {}
}
