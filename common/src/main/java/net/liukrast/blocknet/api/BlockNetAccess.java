package net.liukrast.blocknet.api;

import net.minecraft.server.level.ServerPlayer;

/**
 * How a player reached a settings screen. Checked on the server when the screen opens and each tick while it is open:
 * when it fails, the screen closes. It is checked together with {@link BlockNetConfigurable#canOpenScreen}.
 * <p>
 * Use your own to open settings from far away, for example from a computer that controls other blocks:
 * <pre>{@code
 * BlockNetScreens.open(player, BlockNetTarget.of(lampPos), (p, settings) ->
 *         !computer.isRemoved() && p.isWithinBlockInteractionRange(computer.getBlockPos(), 4) && computer.isLinked(lampPos));
 * }</pre>
 */
@FunctionalInterface
public interface BlockNetAccess {
    /**
     * The player is close enough to the target: see {@link BlockNetConfigurable#canReach}.
     */
    static BlockNetAccess reach(BlockNetTarget target) {
        return (player, configurable) -> configurable.canReach(player, target.pos());
    }

    /**
     * The player is close enough and holds an item that opens the settings, like a wrench: see
     * {@link BlockNetConfigurable#allowsConfigMenu}. Used when a block is clicked with a wrench.
     */
    static BlockNetAccess wrench(BlockNetTarget target) {
        return (player, configurable) -> configurable.canReach(player, target.pos()) && player.isHolding(configurable::allowsConfigMenu);
    }

    /**
     * Checks if the player can still use the screen.
     *
     * @param player       the player
     * @param configurable the settings shown
     * @return {@code true} to keep the screen open
     */
    boolean isValid(ServerPlayer player, BlockNetConfigurable configurable);
}
