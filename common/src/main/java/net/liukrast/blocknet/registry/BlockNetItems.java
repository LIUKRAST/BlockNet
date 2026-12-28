package net.liukrast.blocknet.registry;

import net.liukrast.blocknet.platform.Services;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public final class BlockNetItems {
    public static final Supplier<Item> WRENCH = Services.PLATFORM.registerItem("wrench", () -> new Item(new Item.Properties().stacksTo(1)));

    public static final ResourceKey<CreativeModeTab> TAB =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.withDefaultNamespace("tools_and_utilities"));

    private BlockNetItems() {}

    public static void init() {}
}
