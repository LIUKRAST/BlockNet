package net.liukrast.blocknet.api;

import net.liukrast.blocknet.api.setting.BlockNetSettings;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.Tags;

/**
 * A block entity whose settings can be changed with a wrench.
 */
public interface BlockNetConfigurable {
    /**
     * The distance added to the normal reach of players.
     */
    double EXTRA_REACH = 4;

    /**
     * Returns the settings of this block entity.
     *
     * @return the settings, always the same instance
     */
    BlockNetSettings getSettings();

    /**
     * Checks if a player can change the settings. Called only on the server.
     *
     * @param player the player
     * @return {@code true} if changes are allowed
     */
    default boolean canConfigure(Player player) {
        return true;
    }

    /**
     * Checks if a player can open the settings. Called only on the server.
     *
     * @param player the player
     * @return {@code true} if the screen can be opened
     */
    default boolean canOpenScreen(Player player) {
        return canConfigure(player);
    }

    /**
     * Checks if a player is close enough. Override it for structures bigger than one block. Called on both sides.
     *
     * @param player the player
     * @return {@code true} if the block can be reached
     */
    default boolean canReach(Player player) {
        return this instanceof BlockEntity blockEntity && player.canInteractWithBlock(blockEntity.getBlockPos(), EXTRA_REACH);
    }

    /**
     * Checks if an item opens the settings screen. Called on both sides.
     *
     * @param stack the item held by the player
     * @return {@code true} if the item opens the screen
     */
    default boolean allowsConfigMenu(ItemStack stack) {
        return stack.is(Tags.Items.TOOLS_WRENCH);
    }

    /**
     * Called on the server after a player changes a setting. Save and sync the block entity here.
     */
    default void onSettingsChanged() {}
}
