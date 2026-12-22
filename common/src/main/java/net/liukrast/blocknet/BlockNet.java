package net.liukrast.blocknet;

import net.liukrast.blocknet.api.BlockNetAccess;
import net.liukrast.blocknet.api.BlockNetBlock;
import net.liukrast.blocknet.api.BlockNetConfigurable;
import net.liukrast.blocknet.api.BlockNetScreens;
import net.liukrast.blocknet.api.BlockNetTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class BlockNet {
    private BlockNet() {}

    /**
     * Opens the settings of a block clicked with a wrench. Called on both sides, before the block and the item do anything.
     *
     * @return the result of the click, or {@code null} to let it go on
     */
    public static @Nullable InteractionResult useItemOn(@Nullable Player player, Level level, BlockPos clicked) {
        if (player == null || player.isSpectator() || player.isSecondaryUseActive()) return null;
        var state = level.getBlockState(clicked);
        var pos = state.getBlock() instanceof BlockNetBlock block ? block.getSettingsPos(level, clicked, state) : clicked;
        var target = BlockNetTarget.of(pos);
        BlockNetConfigurable configurable = target.find(level);
        if (configurable == null || !player.isHolding(configurable::allowsConfigMenu)) return null;
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.SUCCESS;
        return BlockNetScreens.open(serverPlayer, target, BlockNetAccess.wrench(target)) ? InteractionResult.CONSUME : null;
    }
}
