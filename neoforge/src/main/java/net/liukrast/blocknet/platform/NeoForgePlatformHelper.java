package net.liukrast.blocknet.platform;

import net.liukrast.blocknet.BlockNetConstants;
import net.liukrast.blocknet.api.BlockNetCapabilities;
import net.liukrast.blocknet.api.BlockNetConfigurable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Supplier;

public class NeoForgePlatformHelper implements PlatformHelper {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BlockNetConstants.MOD_ID);

    @Override
    public Supplier<Item> registerItem(String name, Function<Item.Properties, Item> factory) {
        return ITEMS.registerItem(name, factory)::get;
    }

    @Override
    public String modName(String modId) {
        return ModList.get().getModContainerById(modId).map(container -> container.getModInfo().getDisplayName()).orElse(modId);
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    @Override
    public @Nullable BlockNetConfigurable findConfigurable(Level level, BlockPos pos, String part) {
        return level.getCapability(BlockNetCapabilities.CONFIGURABLE, pos, part);
    }
}
