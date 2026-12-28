package net.liukrast.blocknet.platform;

import net.liukrast.blocknet.api.BlockNetConfigurable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public interface PlatformHelper {
    Supplier<Item> registerItem(String name, Supplier<Item> factory);

    String modName(String modId);

    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    @Nullable BlockNetConfigurable findConfigurable(Level level, BlockPos pos, String part);
}
