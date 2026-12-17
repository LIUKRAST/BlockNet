package net.liukrast.blocknet.api.client.widget;

import net.liukrast.blocknet.api.client.BlockNetTheme;
import net.liukrast.blocknet.client.BlockNetSprites;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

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
    public void onClick(double mouseX, double mouseY, int button) {
        begin(false);
    }

    @Override
    public void onRelease(double mouseX, double mouseY) {
        start = -1;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (!active || !isConfirmKey(key)) return false;
        if (start < 0) begin(true);
        return true;
    }

    @Override
    public boolean keyReleased(int key, int scanCode, int modifiers) {
        if (!keyboard || !isConfirmKey(key)) return false;
        start = -1;
        return true;
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (!focused) start = -1;
    }

    private static boolean isConfirmKey(int key) {
        return key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_SPACE;
    }

    private void begin(boolean keyboard) {
        this.keyboard = keyboard;
        start = Util.getMillis();
    }

    private float progress() {
        return start < 0 ? 0 : Math.min(1, (Util.getMillis() - start) / (float) HOLD_MILLIS);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (start >= 0 && !keyboard && !isHovered()) start = -1;
        float progress = progress();
        String sprite = BlockNetSprites.BUTTON.get(active, isHoveredOrFocused());
        BlockNetSprites.draw(graphics, sprite, getX(), getY(), width, height);
        if (progress > 0) renderProgress(graphics, progress);
        BlockNetSprites.withContentOffset(graphics, sprite, () ->
                renderScrollingString(graphics, Minecraft.getInstance().font, 4, active ? BlockNetTheme.current().text() : BlockNetTheme.current().textDisabled()));
        if (progress < 1) return;
        start = -1;
        Minecraft.getInstance().tell(onConfirm);
    }

    private void renderProgress(GuiGraphics graphics, float progress) {
        ResourceLocation sprite = BlockNetTheme.current().optionalSprite(PROGRESS);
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
