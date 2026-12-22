package net.liukrast.blocknet.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

public final class BlockNetText {
    private BlockNetText() {}

    /**
     * Draws a text in the middle of an area, moving it back and forth when it is too long, like the vanilla buttons.
     * The vanilla method can't be used: it takes the color only from the style of the text.
     */
    public static void scrolling(GuiGraphicsExtractor graphics, Component text, int left, int top, int right, int bottom, int color) {
        var font = Minecraft.getInstance().font;
        int textWidth = font.width(text), available = right - left;
        int y = (top + bottom - font.lineHeight) / 2 + 1;
        if (textWidth <= available) {
            graphics.text(font, text, left + (available - textWidth) / 2, y, color);
            return;
        }
        int hidden = textWidth - available;
        double period = Math.max(hidden * 0.5, 3);
        double progress = Math.sin(Math.PI / 2 * Math.cos(Math.PI * 2 * (Util.getMillis() / 1000.0) / period)) / 2 + 0.5;
        graphics.enableScissor(left, top, right, bottom);
        graphics.text(font, text, left - (int) Mth.lerp(progress, 0, hidden), y, color);
        graphics.disableScissor();
    }
}
