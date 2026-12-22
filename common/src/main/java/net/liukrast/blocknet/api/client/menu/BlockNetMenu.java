package net.liukrast.blocknet.api.client.menu;

import net.liukrast.blocknet.api.BlockNetConfigurable;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Changes the settings screen of a block: adds footer buttons, widgets anywhere and custom drawing.
 * Registered for a block entity type with {@link net.liukrast.blocknet.api.client.BlockNetVisualsRegistry#registerMenu}.
 * <p>
 * A new menu is created each time the screen opens. {@link #init} is called again when the screen is resized or the
 * theme changes, after all widgets were removed.
 */
public interface BlockNetMenu {
    /**
     * Creates the menu of a block entity type each time a screen opens.
     *
     * @param <T> the block entity class
     */
    @FunctionalInterface
    interface Factory<T extends BlockEntity> {
        /**
         * Creates a menu.
         *
         * @param blockEntity  the block entity
         * @param configurable the settings shown: the block entity, or one of its parts
         * @return the menu, or {@code null} for none
         */
        @Nullable BlockNetMenu create(T blockEntity, BlockNetConfigurable configurable);
    }

    /**
     * Adds the buttons of the footer. Called before the areas are measured, because the buttons decide if there is a footer.
     *
     * @param footer adds the buttons
     */
    default void addFooterButtons(MenuFooter footer) {}

    /**
     * Adds other widgets. The areas of the panel are known here.
     *
     * @param context the screen
     */
    default void init(MenuContext context) {}

    /**
     * Checks if the title of the block is drawn.
     *
     * @return {@code false} to hide it, for example to show a text field instead
     */
    default boolean showTitle() {
        return true;
    }

    /**
     * Draws over the panel and below the widgets.
     *
     * @param graphics    the graphics
     * @param context     the screen
     * @param mouseX      the mouse position
     * @param mouseY      the mouse position
     * @param partialTick the partial tick
     */
    default void renderBackground(GuiGraphicsExtractor graphics, MenuContext context, int mouseX, int mouseY, float partialTick) {}

    /**
     * Draws over everything, like a big model of the block in a corner.
     *
     * @param graphics    the graphics
     * @param context     the screen
     * @param mouseX      the mouse position
     * @param mouseY      the mouse position
     * @param partialTick the partial tick
     */
    default void renderForeground(GuiGraphicsExtractor graphics, MenuContext context, int mouseX, int mouseY, float partialTick) {}

    /**
     * Called each client tick while the screen is open.
     *
     * @param context the screen
     */
    default void tick(MenuContext context) {}

    /**
     * Called when the screen closes, for any reason.
     *
     * @param context the screen
     */
    default void onClose(MenuContext context) {}
}
