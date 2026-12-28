package net.liukrast.blocknet;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.liukrast.blocknet.network.BlockNetNetworking;
import net.liukrast.blocknet.registry.BlockNetItems;
import net.minecraft.world.InteractionResult;

public class BlockNetFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        BlockNetItems.init();
        ItemGroupEvents.modifyEntriesEvent(BlockNetItems.TAB).register(output -> output.accept(BlockNetItems.WRENCH.get()));

        PayloadTypeRegistry.playC2S().register(BlockNetNetworking.Update.TYPE, BlockNetNetworking.Update.CODEC);
        PayloadTypeRegistry.playC2S().register(BlockNetNetworking.Close.TYPE, BlockNetNetworking.Close.CODEC);
        PayloadTypeRegistry.playS2C().register(BlockNetNetworking.State.TYPE, BlockNetNetworking.State.CODEC);
        PayloadTypeRegistry.playS2C().register(BlockNetNetworking.Denied.TYPE, BlockNetNetworking.Denied.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(BlockNetNetworking.Update.TYPE,
                (payload, context) -> BlockNetNetworking.onUpdate(payload, context.player()));
        ServerPlayNetworking.registerGlobalReceiver(BlockNetNetworking.Close.TYPE,
                (payload, context) -> BlockNetNetworking.onClose(payload, context.player()));

        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            var result = BlockNet.useItemOn(player, level, hit.getBlockPos());
            return result != null ? result : InteractionResult.PASS;
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> server.getPlayerList().getPlayers().forEach(BlockNetNetworking::tick));
        ServerPlayConnectionEvents.DISCONNECT.register((listener, server) -> BlockNetNetworking.loggedOut(listener.player.getUUID()));
    }
}
