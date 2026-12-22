package net.liukrast.blocknet.platform;

import net.liukrast.blocknet.api.BlockNetConfigurable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Supplier;

public interface PlatformHelper {
    /**
     * Registers an item of BlockNet. The properties already have the id of the item.
     */
    Supplier<Item> registerItem(String name, Function<Item.Properties, Item> factory);

    /**
     * Returns the readable name of a mod, or its id when the mod is not loaded.
     */
    String modName(String modId);

    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    /**
     * Finds the settings given by another mod for a part of a block.
     */
    @Nullable BlockNetConfigurable findConfigurable(Level level, BlockPos pos, String part);
}
