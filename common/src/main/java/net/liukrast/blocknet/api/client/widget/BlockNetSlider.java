package net.liukrast.blocknet.api.client.widget;

import net.liukrast.blocknet.client.BlockNetSprites;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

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
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        changing = true;
        start = progress;
        moveToMouse(event.x());
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dragX, double dragY) {
        if (changing) moveToMouse(event.x());
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        if (changing) commit();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!active || !event.isLeft() && !event.isRight()) return false;
        start = progress;
        moveTo(progress + (event.isLeft() ? -step : step));
        commit();
        return true;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        handleCursor(graphics);
        BlockNetSprites.draw(graphics, BlockNetSprites.SLIDER_TRACK, getX(), getY() + (height - TRACK_HEIGHT) / 2, width, TRACK_HEIGHT);
        int knobX = getX() + (int) Math.round(progress * (width - KNOB_WIDTH));
        BlockNetSprites.draw(graphics, BlockNetSprites.SLIDER_KNOB.get(active, changing || isHoveredOrFocused()), knobX, getY(), KNOB_WIDTH, height);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
