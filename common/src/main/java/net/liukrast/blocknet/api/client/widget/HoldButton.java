package net.liukrast.blocknet.api.client.widget;

import net.liukrast.blocknet.api.client.BlockNetTheme;
import net.liukrast.blocknet.client.BlockNetSprites;
import net.liukrast.blocknet.client.BlockNetText;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * A button to hold for a moment, for actions that should not happen by mistake.
 * <p>
 * While it is held, the sprite {@code hold_progress} of the theme is drawn over the button, as large as the button
 * and cut from the left as far as the progress. Without that sprite, the {@code hold} color fills the button instead.
 */
public class HoldButton extends AbstractWidget {
    private static final long HOLD_MILLIS = 1000;
    private static final String PROGRESS = "hold_progress";

    private final Runnable onConfirm;
    private long start = -1;
    private boolean keyboard;

    /**
     * Creates a button.
     *
     * @param text      the text
     * @param onConfirm called when it was held long enough
     */
    public HoldButton(Component text, Runnable onConfirm) {
        super(0, 0, 60, 16, text);
        this.onConfirm = onConfirm;
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        begin(false);
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        start = -1;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!active || !event.isSelection()) return false;
        if (start < 0) begin(true);
        return true;
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (!keyboard || !event.isSelection()) return false;
        start = -1;
        return true;
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (!focused) start = -1;
    }

    private void begin(boolean keyboard) {
        this.keyboard = keyboard;
        start = Util.getMillis();
    }

    private float progress() {
        return start < 0 ? 0 : Math.min(1, (Util.getMillis() - start) / (float) HOLD_MILLIS);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (start >= 0 && !keyboard && !isHovered()) start = -1;
        handleCursor(graphics);
        float progress = progress();
        String sprite = BlockNetSprites.BUTTON.get(active, isHoveredOrFocused());
        BlockNetSprites.draw(graphics, sprite, getX(), getY(), width, height);
        if (progress > 0) renderProgress(graphics, progress);
        BlockNetSprites.withContentOffset(graphics, sprite, () ->
                BlockNetText.scrolling(graphics, getMessage(), getX() + 4, getY(), getRight() - 4, getBottom(), active ? BlockNetTheme.current().text() : BlockNetTheme.current().textDisabled()));
        if (progress < 1) return;
        start = -1;
        Minecraft.getInstance().schedule(onConfirm);
    }

    private void renderProgress(GuiGraphicsExtractor graphics, float progress) {
        Identifier sprite = BlockNetTheme.current().optionalSprite(PROGRESS);
        if (sprite == null) {
            graphics.fill(getX() + 1, getY() + 1, getX() + 1 + Math.round((width - 2) * progress), getBottom() - 1, BlockNetTheme.current().hold());
            return;
        }
        graphics.enableScissor(getX(), getY(), getX() + Math.round(width * progress), getBottom());
        BlockNetSprites.draw(graphics, sprite, getX(), getY(), width, height);
        graphics.disableScissor();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
