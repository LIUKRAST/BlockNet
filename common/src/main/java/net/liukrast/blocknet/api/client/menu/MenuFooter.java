package net.liukrast.blocknet.api.client.menu;

import net.liukrast.blocknet.api.client.BlockNetIcon;
import net.liukrast.blocknet.api.client.widget.BlockNetIconButton;
import net.minecraft.network.chat.Component;

/**
 * Adds buttons to the footer of the panel. Buttons are placed from the side towards the middle, in the order they are added.
 */
public interface MenuFooter {
    enum Side { LEFT, RIGHT }

    /**
     * Adds a button.
     *
     * @param side    the side of the footer
     * @param name    the tooltip of the button
     * @param icon    the icon
     * @param onPress called when clicked
     * @return the button
     */
    BlockNetIconButton add(Side side, Component name, BlockNetIcon icon, Runnable onPress);
}
