package net.liukrast.blocknet;

import net.liukrast.blocknet.api.BlockNetAccess;
import net.liukrast.blocknet.api.BlockNetBlock;
import net.liukrast.blocknet.api.BlockNetTarget;
import net.liukrast.blocknet.api.BlockNetConfigurable;
import net.liukrast.blocknet.api.BlockNetScreens;
import net.liukrast.blocknet.datagen.BlockNetDatagen;
import net.liukrast.blocknet.network.BlockNetNetworking;
import net.liukrast.blocknet.registry.BlockNetItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ItemInteractionResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

@Mod(BlockNetConstants.MOD_ID)
public class BlockNet {
    public BlockNet(IEventBus bus) {
        BlockNetItems.init(bus);
        bus.addListener(BlockNetNetworking::register);
        bus.addListener(BlockNetDatagen::gatherData);
        NeoForge.EVENT_BUS.addListener(BlockNet::useItemOn);
        NeoForge.EVENT_BUS.addListener(BlockNetNetworking::tick);
        NeoForge.EVENT_BUS.addListener(BlockNetNetworking::loggedOut);
    }

    private static void useItemOn(UseItemOnBlockEvent event) {
        var player = event.getPlayer();
        if (player == null || player.isSecondaryUseActive()) return;
        var level = event.getLevel();
        var state = level.getBlockState(event.getPos());
        var pos = state.getBlock() instanceof BlockNetBlock block ? block.getSettingsPos(level, event.getPos(), state) : event.getPos();
        var target = BlockNetTarget.of(pos);
        BlockNetConfigurable configurable = target.find(level);
        if (configurable == null || !player.isHolding(configurable::allowsConfigMenu)) return;
        if (!(player instanceof ServerPlayer serverPlayer)) event.cancelWithResult(ItemInteractionResult.SUCCESS);
        else if (BlockNetScreens.open(serverPlayer, target, BlockNetAccess.wrench(target))) event.cancelWithResult(ItemInteractionResult.CONSUME);
    }
}
