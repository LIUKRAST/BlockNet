package net.liukrast.blocknet.api.client;

import net.liukrast.blocknet.client.GuiModels;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

/**
 * An icon of a tab or of a value. It can draw anything: a texture, an item, a 3D model, an animation.
 * <p>
 * The icon must fill the square given by {@link Context#x()}, {@link Context#y()} and {@link Context#size()}.
 * For 3D models, move the pose to the center of the square and scale it by {@code size / 16}.
 */
@FunctionalInterface
public interface BlockNetIcon {
    /**
     * The normal side of an icon, in pixels.
     */
    int SIZE = 16;

    /**
     * Draws the icon.
     *
     * @param graphics the graphics
     * @param context  where and how to draw it
     */
    void render(GuiGraphicsExtractor graphics, Context context);

    /**
     * Draws the icon at the normal size, not hovered nor selected.
     *
     * @param graphics the graphics
     * @param x        the left position
     * @param y        the top position
     */
    default void render(GuiGraphicsExtractor graphics, int x, int y) {
        render(graphics, Context.of(x, y));
    }

    /**
     * Where and how an icon is drawn.
     *
     * @param x           the left position
     * @param y           the top position
     * @param size        the side of the square to fill
     * @param partialTick the partial tick, for animations
     * @param hovered     if the mouse is over the widget of the icon
     * @param selected    if the tab or the value is selected
     * @param active      if the widget can be used
     */
    record Context(int x, int y, int size, float partialTick, boolean hovered, boolean selected, boolean active) {
        public static Context of(int x, int y) {
            return new Context(x, y, SIZE, 0, false, false, true);
        }

        /**
         * Returns the horizontal center of the square.
         */
        public float centerX() {
            return x + size / 2f;
        }

        /**
         * Returns the vertical center of the square.
         */
        public float centerY() {
            return y + size / 2f;
        }

        /**
         * Returns the scale from a 16 pixel icon to this size.
         */
        public float scale() {
            return size / (float) SIZE;
        }
    }

    /**
     * Creates an icon from a square sheet of 16x16 cells.
     *
     * @param texture     the full path of the texture
     * @param textureSize the side of the sheet in pixels
     * @param column      the column of the icon
     * @param row         the row of the icon
     * @return the icon
     */
    static BlockNetIcon sheet(Identifier texture, int textureSize, int column, int row) {
        return (graphics, context) -> graphics.blit(RenderPipelines.GUI_TEXTURED, texture, context.x(), context.y(),
                column * SIZE, row * SIZE, context.size(), context.size(), SIZE, SIZE, textureSize, textureSize);
    }

    /**
     * Creates an icon from a sprite of the GUI atlas, in {@code textures/gui/sprites}.
     *
     * @param sprite the id of the sprite
     * @return the icon
     */
    static BlockNetIcon sprite(Identifier sprite) {
        return (graphics, context) -> graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, context.x(), context.y(), context.size(), context.size());
    }

    /**
     * Creates an icon from an item.
     *
     * @param item the item
     * @return the icon
     */
    static BlockNetIcon item(Supplier<? extends ItemLike> item) {
        return stack(() -> new ItemStack(item.get()));
    }

    /**
     * Creates an icon from an item stack.
     *
     * @param stack the stack, asked again on each frame
     * @return the icon
     */
    static BlockNetIcon stack(Supplier<ItemStack> stack) {
        return (graphics, context) -> GuiModels.item(graphics, stack.get(), context.x(), context.y(), context.size());
    }

    /**
     * Creates an icon with a block drawn in 3D, turning while hovered or selected.
     *
     * @param state the block to draw, read each frame
     * @return the icon
     */
    static BlockNetIcon block(Supplier<BlockState> state) {
        return (graphics, context) -> GuiModels.block(graphics, state.get(), context.x(), context.y(), context.size(),
                context.hovered() || context.selected());
    }
}
