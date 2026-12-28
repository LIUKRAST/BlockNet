package net.liukrast.blocknet.platform;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.liukrast.blocknet.BlockNetConstants;
import net.liukrast.blocknet.api.BlockNetConfigurable;
import net.liukrast.blocknet.api.BlockNetLookups;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class FabricPlatformHelper implements PlatformHelper {
    @Override
    public Supplier<Item> registerItem(String name, Supplier<Item> factory) {
        Item item = Registry.register(BuiltInRegistries.ITEM, BlockNetConstants.id(name), factory.get());
        return () -> item;
    }

    @Override
    public String modName(String modId) {
        return FabricLoader.getInstance().getModContainer(modId).map(container -> container.getMetadata().getName()).orElse(modId);
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }

    @Override
    public @Nullable BlockNetConfigurable findConfigurable(Level level, BlockPos pos, String part) {
        return BlockNetLookups.CONFIGURABLE.find(level, pos, part);
    }
}
