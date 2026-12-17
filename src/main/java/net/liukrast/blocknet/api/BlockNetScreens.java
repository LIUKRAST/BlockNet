package net.liukrast.blocknet.api;

import net.liukrast.blocknet.network.BlockNetNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

/**
 * Opens settings screens.
 */
public final class BlockNetScreens {
    private BlockNetScreens() {}

    /**
     * Opens the settings of a block entity, if the player is allowed to see them.
     *
     * @param player the player
     * @param pos    the position of the block entity
     * @return {@code true} if the screen was opened
     */
    public static boolean open(ServerPlayer player, BlockPos pos) {
        return BlockNetNetworking.open(player, pos);
    }
}
