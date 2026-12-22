package net.liukrast.blocknet.api.client.widget;

import net.liukrast.blocknet.client.BlockNetSprites;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

import java.util.function.IntSupplier;

/**
 * A square button that shows a color. The color fills the whole button and the sprite is drawn over it,
 * so the transparent pixels of the sprite decide where the color is visible.
 */
public class ColorSwatch extends AbstractButton {
    /**
     * The side of a swatch, in pixels.
     */
    public static final int SIZE = 16;

    private final IntSupplier color;
    private final BlockNetSprites.States sprites, selectedSprites;
    private final Runnable onPress;
    private boolean selected;

    /**
     * Creates a swatch.
     *
     * @param name            the tooltip and narration
     * @param color           the RGB color to show, asked on each frame
     * @param sprites         the sprites when not selected
     * @param selectedSprites the sprites when selected
     * @param onPress         called when clicked
     */
    public ColorSwatch(Component name, IntSupplier color, BlockNetSprites.States sprites, BlockNetSprites.States selectedSprites, Runnable onPress) {
        super(0, 0, SIZE, SIZE, name);
        this.color = color;
        this.sprites = sprites;
        this.selectedSprites = selectedSprites;
        this.onPress = onPress;
        setTooltip(Tooltip.create(name));
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        onPress.run();
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(getX(), getY(), getRight(), getBottom(), 0xFF000000 | color.getAsInt());
        var states = selected ? selectedSprites : sprites;
        BlockNetSprites.draw(graphics, states.get(active, isHoveredOrFocused()), getX(), getY(), width, height);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
