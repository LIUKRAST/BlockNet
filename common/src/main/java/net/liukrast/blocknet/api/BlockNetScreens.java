package net.liukrast.blocknet.api;

import net.liukrast.blocknet.network.BlockNetNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * Opens settings screens. Only one can be open for each player: opening another closes the first.
 */
public final class BlockNetScreens {
    private BlockNetScreens() {}

    /**
     * Opens the settings of a block entity, if the player can reach it and is allowed to see them.
     *
     * @param player the player
     * @param pos    the position of the block entity
     * @return {@code true} if the screen was opened
     */
    public static boolean open(ServerPlayer player, BlockPos pos) {
        return open(player, BlockNetTarget.of(pos));
    }

    /**
     * Opens settings, if the player can reach their block and is allowed to see them.
     *
     * @param player the player
     * @param target the settings
     * @return {@code true} if the screen was opened
     */
    public static boolean open(ServerPlayer player, BlockNetTarget target) {
        return open(player, target, BlockNetAccess.reach(target));
    }

    /**
     * Opens settings reached in another way, for example from far away. The player must still be allowed to see them.
     *
     * @param player the player
     * @param target the settings
     * @param access checks, now and while the screen is open, that the player can still use it
     * @return {@code true} if the screen was opened
     */
    public static boolean open(ServerPlayer player, BlockNetTarget target, BlockNetAccess access) {
        return BlockNetNetworking.open(player, target, access);
    }

    /**
     * Closes the settings screen of a player, if one is open.
     *
     * @param player the player
     */
    public static void close(ServerPlayer player) {
        BlockNetNetworking.close(player);
    }

    /**
     * Returns the settings a player has open.
     *
     * @param player the player
     * @return the settings, or {@code null} if no screen is open
     */
    public static @Nullable BlockNetTarget getOpen(ServerPlayer player) {
        return BlockNetNetworking.openTarget(player);
    }
}
