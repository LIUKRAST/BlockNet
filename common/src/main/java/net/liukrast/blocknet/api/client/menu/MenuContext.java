package net.liukrast.blocknet.api.client.menu;

import net.liukrast.blocknet.api.BlockNetConfigurable;
import net.liukrast.blocknet.api.BlockNetTarget;
import net.liukrast.blocknet.api.client.BlockNetTheme;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * The settings screen, as seen by a {@link BlockNetMenu}.
 */
public interface MenuContext {
    /**
     * Returns the block entity whose settings are shown, or that has the part whose settings are shown.
     */
    BlockEntity blockEntity();

    /**
     * Returns where the settings are: the block entity, and the part when it has more groups of settings.
     */
    BlockNetTarget target();

    /**
     * Returns the settings shown.
     */
    BlockNetConfigurable configurable();

    /**
     * Returns the title of the screen.
     */
    Component title();

    /**
     * Returns the theme of the screen.
     */
    BlockNetTheme theme();

    /**
     * Returns the whole panel.
     */
    ScreenRectangle panel();

    /**
     * Returns the area at the top of the panel. Its height can be 0.
     */
    ScreenRectangle header();

    /**
     * Returns the area between header and footer.
     */
    ScreenRectangle body();

    /**
     * Returns the area at the bottom of the panel. Its height is 0 when there is no footer.
     */
    ScreenRectangle footer();

    /**
     * Returns the part of the body with the tabs and the settings: the body without its padding.
     */
    ScreenRectangle content();

    /**
     * Adds a widget at any position. It is drawn after the panel and the menu background.
     *
     * @param widget the widget
     * @param <W>    the widget class
     * @return the same widget
     */
    <W extends AbstractWidget> W addWidget(W widget);

    /**
     * Closes the screen.
     */
    void close();
}
