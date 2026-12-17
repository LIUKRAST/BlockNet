package net.liukrast.blocknet.api.client.widget;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.awt.Color;
import java.util.function.IntConsumer;

/**
 * An RGB color picker that saves when released.
 */
public class ColorPicker extends AbstractWidget {
    private static final int HUE_WIDTH = 10;
    private static final int GAP = 4;
    private static final int HUE_STEPS = 6;

    private enum Part { NONE, SQUARE, HUE }

    private final IntConsumer onMove, onCommit;
    private float hue, saturation, brightness;
    private int color;
    private Part dragging = Part.NONE;
    private int start;

    public ColorPicker(Component name, IntConsumer onMove, IntConsumer onCommit) {
        super(0, 0, 100, 64, name);
        this.onMove = onMove;
        this.onCommit = onCommit;
    }

    public boolean isChanging() {
        return dragging != Part.NONE;
    }

    public void setColor(int newColor) {
        newColor &= 0xFFFFFF;
        if (newColor == color) return;
        color = newColor;
        float[] hsb = Color.RGBtoHSB(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, null);
        if (hsb[1] > 0 && hsb[2] > 0) hue = hsb[0];
        if (hsb[2] > 0) saturation = hsb[1];
        brightness = hsb[2];
    }

    private int squareWidth() {
        return width - HUE_WIDTH - GAP;
    }

    private void moveToMouse(double mouseX, double mouseY) {
        float vertical = (float) Mth.clamp((mouseY - getY()) / (height - 1), 0, 1);
        if (dragging == Part.HUE) hue = vertical;
        else {
            saturation = (float) Mth.clamp((mouseX - getX()) / (squareWidth() - 1), 0, 1);
            brightness = 1 - vertical;
        }
        color = rgb(hue, saturation, brightness);
        onMove.accept(color);
    }

    private static int rgb(float hue, float saturation, float brightness) {
        return Color.HSBtoRGB(hue, saturation, brightness) & 0xFFFFFF;
    }

    @Override
    public void onClick(double mouseX, double mouseY, int button) {
        start = color;
        dragging = mouseX >= getX() + squareWidth() + GAP / 2.0 ? Part.HUE : Part.SQUARE;
        moveToMouse(mouseX, mouseY);
    }

    @Override
    protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
        if (isChanging()) moveToMouse(mouseX, mouseY);
    }

    @Override
    public void onRelease(double mouseX, double mouseY) {
        if (!isChanging()) return;
        dragging = Part.NONE;
        if (color != start) onCommit.accept(color);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int square = squareWidth();
        int hueX = getX() + square + GAP;
        graphics.drawManaged(() -> {
            for (int i = 0; i < square; i++) {
                int top = 0xFF000000 | rgb(hue, i / (float) (square - 1), 1);
                graphics.fillGradient(getX() + i, getY(), getX() + i + 1, getBottom(), top, 0xFF000000);
            }
            for (int i = 0; i < HUE_STEPS; i++) {
                int from = 0xFF000000 | rgb(i / (float) HUE_STEPS, 1, 1);
                int to = 0xFF000000 | rgb((i + 1) / (float) HUE_STEPS, 1, 1);
                graphics.fillGradient(hueX, getY() + height * i / HUE_STEPS, hueX + HUE_WIDTH, getY() + height * (i + 1) / HUE_STEPS, from, to);
            }
            int markerX = getX() + Math.round(saturation * (square - 1));
            int markerY = getY() + Math.round((1 - brightness) * (height - 1));
            graphics.renderOutline(markerX - 3, markerY - 3, 7, 7, 0xFF000000);
            graphics.renderOutline(markerX - 2, markerY - 2, 5, 5, 0xFFFFFFFF);
            int hueY = getY() + Math.round(hue * (height - 1));
            graphics.renderOutline(hueX - 2, hueY - 2, HUE_WIDTH + 4, 5, 0xFF000000);
            graphics.renderOutline(hueX - 1, hueY - 1, HUE_WIDTH + 2, 3, 0xFFFFFFFF);
        });
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
