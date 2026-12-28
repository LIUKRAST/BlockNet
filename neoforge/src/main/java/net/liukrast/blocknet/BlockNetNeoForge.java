package net.liukrast.blocknet;

import net.liukrast.blocknet.client.SettingsSession;
import net.liukrast.blocknet.datagen.BlockNetDatagen;
import net.liukrast.blocknet.network.BlockNetNetworking;
import net.liukrast.blocknet.platform.NeoForgePlatformHelper;
import net.liukrast.blocknet.registry.BlockNetItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(BlockNetConstants.MOD_ID)
public class BlockNetNeoForge {
    public BlockNetNeoForge(IEventBus bus) {
        BlockNetItems.init();
        NeoForgePlatformHelper.ITEMS.register(bus);
        bus.addListener(BlockNetNeoForge::registerPayloads);
        bus.addListener(BlockNetDatagen::gatherData);
        bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey().equals(BlockNetItems.TAB)) event.accept(BlockNetItems.WRENCH.get());
        });
        NeoForge.EVENT_BUS.addListener(BlockNetNeoForge::useItemOn);
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post event) -> {
            if (event.getEntity() instanceof ServerPlayer player) BlockNetNetworking.tick(player);
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> BlockNetNetworking.loggedOut(event.getEntity().getUUID()));
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar(BlockNetNetworking.PROTOCOL)
                .playToServer(BlockNetNetworking.Update.TYPE, BlockNetNetworking.Update.CODEC, (payload, context) -> {
                    if (context.player() instanceof ServerPlayer player) BlockNetNetworking.onUpdate(payload, player);
                })
                .playToServer(BlockNetNetworking.Close.TYPE, BlockNetNetworking.Close.CODEC, (payload, context) -> {
                    if (context.player() instanceof ServerPlayer player) BlockNetNetworking.onClose(payload, player);
                })
                .playToClient(BlockNetNetworking.State.TYPE, BlockNetNetworking.State.CODEC, (payload, context) -> SettingsSession.onState(payload))
                .playToClient(BlockNetNetworking.Denied.TYPE, BlockNetNetworking.Denied.CODEC, (payload, context) -> SettingsSession.onDenied(payload));
    }

    private static void useItemOn(UseItemOnBlockEvent event) {
        var result = BlockNet.useItemOn(event.getPlayer(), event.getLevel(), event.getPos());
        if (result != null) event.cancelWithResult(result == InteractionResult.SUCCESS ? ItemInteractionResult.SUCCESS : ItemInteractionResult.CONSUME);
    }
}
