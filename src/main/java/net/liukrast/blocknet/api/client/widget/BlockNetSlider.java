package net.liukrast.blocknet.api.client.widget;

import net.liukrast.blocknet.client.BlockNetSprites;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleUnaryOperator;

/**
 * A slider from 0 to 1 that saves when released.
 */
public class BlockNetSlider extends AbstractWidget {
    private static final int KNOB_WIDTH = 6;
    private static final int TRACK_HEIGHT = 6;

    private final double step;
    private final DoubleUnaryOperator snap;
    private final DoubleConsumer onMove, onCommit;
    private double progress, start;
    private boolean changing;

    public BlockNetSlider(Component name, double step, DoubleUnaryOperator snap, DoubleConsumer onMove, DoubleConsumer onCommit) {
        super(0, 0, 60, 12, name);
        this.step = step;
        this.snap = snap;
        this.onMove = onMove;
        this.onCommit = onCommit;
    }

    public void setProgress(double progress) {
        this.progress = Mth.clamp(progress, 0, 1);
    }

    public boolean isChanging() {
        return changing;
    }

    private void moveTo(double wanted) {
        double next = snap.applyAsDouble(Mth.clamp(wanted, 0, 1));
        if (next == progress) return;
        progress = next;
        onMove.accept(next);
    }

    private void moveToMouse(double mouseX) {
        moveTo((mouseX - getX() - KNOB_WIDTH / 2.0) / (width - KNOB_WIDTH));
    }

    private void commit() {
        changing = false;
        if (progress != start) onCommit.accept(progress);
    }

    @Override
    public void onClick(double mouseX, double mouseY, int button) {
        changing = true;
        start = progress;
        moveToMouse(mouseX);
    }

    @Override
    protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
        if (changing) moveToMouse(mouseX);
    }

    @Override
    public void onRelease(double mouseX, double mouseY) {
        if (changing) commit();
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (!active || key != GLFW.GLFW_KEY_LEFT && key != GLFW.GLFW_KEY_RIGHT) return false;
        start = progress;
        moveTo(progress + (key == GLFW.GLFW_KEY_LEFT ? -step : step));
        commit();
        return true;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        BlockNetSprites.draw(graphics, BlockNetSprites.SLIDER_TRACK, getX(), getY() + (height - TRACK_HEIGHT) / 2, width, TRACK_HEIGHT);
        int knobX = getX() + (int) Math.round(progress * (width - KNOB_WIDTH));
        BlockNetSprites.draw(graphics, BlockNetSprites.SLIDER_KNOB.get(active, changing || isHoveredOrFocused()), knobX, getY(), KNOB_WIDTH, height);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
