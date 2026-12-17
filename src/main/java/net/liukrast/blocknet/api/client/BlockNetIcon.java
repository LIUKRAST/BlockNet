package net.liukrast.blocknet.api.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.function.Supplier;

/**
 * A 16x16 icon.
 */
@FunctionalInterface
public interface BlockNetIcon {
    int SIZE = 16;

    /**
     * Draws the icon.
     *
     * @param graphics the graphics
     * @param x        the left position
     * @param y        the top position
     */
    void render(GuiGraphics graphics, int x, int y);

    /**
     * Creates an icon from a square sheet of 16x16 cells.
     *
     * @param texture     the full path of the texture
     * @param textureSize the side of the sheet in pixels
     * @param column      the column of the icon
     * @param row         the row of the icon
     * @return the icon
     */
    static BlockNetIcon sheet(ResourceLocation texture, int textureSize, int column, int row) {
        return (graphics, x, y) -> graphics.blit(texture, x, y, 0, column * SIZE, row * SIZE, SIZE, SIZE, textureSize, textureSize);
    }

    /**
     * Creates an icon from an item.
     *
     * @param item the item
     * @return the icon
     */
    static BlockNetIcon item(Supplier<? extends ItemLike> item) {
        return (graphics, x, y) -> graphics.renderFakeItem(new ItemStack(item.get()), x, y);
    }
}
