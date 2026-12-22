package net.liukrast.blocknet.api;

import net.liukrast.blocknet.api.setting.BlockNetSettings;
import net.liukrast.blocknet.BlockNetConstants;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;

/**
 * A group of settings. A block entity that implements it can be changed with a wrench. Other groups, like the parts of
 * a block or the settings of a block of another mod, are given with the block capability
 * {@code BlockNetCapabilities.CONFIGURABLE} on NeoForge or the API lookup {@code BlockNetLookups.CONFIGURABLE} on Fabric, and
 * opened with {@link BlockNetScreens}.
 */
public interface BlockNetConfigurable {
    /**
     * The distance added to the normal reach of players.
     */
    double EXTRA_REACH = 4;

    /**
     * The items that open the settings by default: the tag {@code c:tools/wrench}, shared by the mods of every loader.
     */
    TagKey<Item> WRENCHES = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "tools/wrench"));

    /**
     * The theme used when a block entity doesn't choose one.
     */
    Identifier DEFAULT_THEME = BlockNetConstants.id("default");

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
     * Checks if a player is close enough. Override it for structures bigger than one block. Called only on the server,
     * when the screen was opened with a wrench or by {@link BlockNetScreens#open(net.minecraft.server.level.ServerPlayer, BlockNetTarget)}:
     * screens opened from far away use their own {@link BlockNetAccess}.
     *
     * @param player the player
     * @param pos    the position of the block entity
     * @return {@code true} if the block can be reached
     */
    default boolean canReach(Player player, BlockPos pos) {
        return player.isWithinBlockInteractionRange(pos, EXTRA_REACH);
    }

    /**
     * Checks if an item opens the settings screen. Called on both sides.
     *
     * @param stack the item held by the player
     * @return {@code true} if the item opens the screen
     */
    default boolean allowsConfigMenu(ItemStack stack) {
        return stack.is(WRENCHES);
    }

    /**
     * Returns the theme of the settings screen, read each frame while it is open. Called only on the client.
     * Themes are loaded from resource packs: see {@code net.liukrast.blocknet.api.client.BlockNetTheme}.
     * An unknown theme falls back to {@link #DEFAULT_THEME}.
     *
     * @return the id of the theme
     */
    default Identifier getTheme() {
        return DEFAULT_THEME;
    }

    /**
     * Returns the title of the settings screen. Called only on the client, when the screen opens.
     *
     * @return the title, or {@code null} for the name of the block entity
     */
    default @Nullable Component getTitle() {
        return null;
    }

    /**
     * Checks if the settings screen shows the sidebar with the tabs. Without it, all settings are in one list.
     * Called only on the client, when the screen is laid out.
     *
     * @return {@code true} to show the sidebar
     */
    default boolean hasSidebar() {
        return true;
    }

    /**
     * Called on the server after a player changes a setting. Save and sync the block entity here.
     * Players with the same settings open see the change without it.
     */
    default void onSettingsChanged() {}
}
