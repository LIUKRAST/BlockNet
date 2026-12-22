package net.liukrast.blocknet.api.client;

import net.liukrast.blocknet.client.BlockNetSprites;
import net.liukrast.blocknet.client.BlockNetThemes;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * A scrolling list whose elements can have different heights and change them at any time.
 */
public class ScrollList extends AbstractContainerWidget {
    private static final int BAR_WIDTH = 6;
    private static final int BAR_GAP = 3;
    private static final int MIN_THUMB = 12;
    private static final double SCROLL_STEP = 24;
    private static final double SCROLL_SPEED = 25;
    private static final double RESIZE_SPEED = 22;

    private final List<Entry> entries = new ArrayList<>();
    private final List<AbstractWidget> widgets = new ArrayList<>();
    private final int gap;

    private boolean layoutNeeded = true;
    private boolean scrollBar;
    private int contentHeight;
    private double scroll, scrollTarget;
    private boolean draggingBar;
    private double barGrab;
    private long lastFrame;
    private @Nullable Entry reveal;

    private static class Entry {
        final AbstractWidget widget;
        int height;
        double shown = -1;

        Entry(AbstractWidget widget) {
            this.widget = widget;
        }

        int shownHeight() {
            return (int) Math.round(shown);
        }
    }

    /**
     * Creates an empty list.
     *
     * @param x      the left position
     * @param y      the top position
     * @param width  the width, with the scroll bar
     * @param height the height
     * @param gap    the space between elements
     */
    public ScrollList(int x, int y, int width, int height, int gap) {
        super(x, y, width, height, CommonComponents.EMPTY);
        this.gap = gap;
    }

    /**
     * Replaces all the elements and scrolls to the top.
     *
     * @param newEntries the new elements
     */
    public void setEntries(Collection<? extends AbstractWidget> newEntries) {
        setFocused((GuiEventListener) null);
        entries.clear();
        widgets.clear();
        for (AbstractWidget widget : newEntries) {
            entries.add(new Entry(widget));
            widgets.add(widget);
            if (widget instanceof ResizableEntry resizable) resizable.setLayoutListener(() -> layoutNeeded = true);
        }
        scroll = scrollTarget = 0;
        reveal = null;
        layoutNeeded = true;
        update(0);
    }

    /**
     * Changes the elements, keeping the scroll position and the ones already in the list.
     *
     * @param newEntries the new elements
     */
    public void updateEntries(Collection<? extends AbstractWidget> newEntries) {
        Map<AbstractWidget, Entry> old = new IdentityHashMap<>();
        for (Entry entry : entries) old.put(entry.widget, entry);
        entries.clear();
        widgets.clear();
        for (AbstractWidget widget : newEntries) {
            entries.add(old.getOrDefault(widget, new Entry(widget)));
            widgets.add(widget);
            if (widget instanceof ResizableEntry resizable) resizable.setLayoutListener(() -> layoutNeeded = true);
        }
        if (getFocused() != null && !widgets.contains(getFocused())) setFocused((GuiEventListener) null);
        reveal = null;
        layoutNeeded = true;
        update(0);
    }

    @Override
    public List<AbstractWidget> children() {
        return widgets;
    }

    /**
     * Returns the width of the elements: the whole width, less the scroll bar when the elements don't fit.
     *
     * @return the width, without the scroll bar
     */
    public int getEntryWidth() {
        return scrollBar ? width - BAR_WIDTH - BAR_GAP : width;
    }

    /**
     * Returns the height of all the elements, with the gaps, as they are shown now.
     *
     * @return the height of the content, which can be more than the height of the list
     */
    public int getContentHeight() {
        return contentHeight;
    }

    @Override
    public void setHeight(int height) {
        if (height == this.height) return;
        super.setHeight(height);
        // The scroll bar is shown or hidden again
        layoutNeeded = true;
        update(0);
    }

    @Override
    protected int contentHeight() {
        return contentHeight;
    }

    /**
     * Scrolls to a position.
     *
     * @param position the distance from the top
     */
    public void scrollTo(double position) {
        scrollTarget = Mth.clamp(position, 0, maxScroll());
    }

    private void update(double seconds) {
        if (layoutNeeded) {
            layoutNeeded = false;
            // Without the scroll bar first: it only takes space when the elements are higher than the list
            int[] old = new int[entries.size()];
            for (int i = 0; i < old.length; i++) old[i] = entries.get(i).height;
            scrollBar = false;
            if (layout() > height) {
                scrollBar = true;
                layout();
            }
            for (int i = 0; i < old.length; i++) {
                Entry entry = entries.get(i);
                if (entry.shown < 0) entry.shown = entry.height;
                else if (entry.height > old[i]) reveal = entry;
            }
        }

        double total = 0;
        for (Entry entry : entries) {
            entry.shown = approach(entry.shown, entry.height, seconds * RESIZE_SPEED);
            total += entry.shownHeight() + gap;
        }
        contentHeight = Math.max(0, (int) total - gap);

        if (reveal != null) revealStep();
        scrollTarget = Mth.clamp(scrollTarget, 0, maxScroll());
        scroll = Mth.clamp(approach(scroll, scrollTarget, seconds * SCROLL_SPEED), 0, maxScroll());

        int y = getY() - (int) Math.round(scroll);
        for (Entry entry : entries) {
            entry.widget.setPosition(getX(), y);
            y += entry.shownHeight() + gap;
        }
    }

    /**
     * Sizes the elements to the entry width.
     *
     * @return the height of all the elements, with the gaps
     */
    private int layout() {
        int total = 0;
        for (Entry entry : entries) {
            entry.widget.setWidth(getEntryWidth());
            entry.height = entry.widget instanceof ResizableEntry resizable ? resizable.layout(getEntryWidth()) : entry.widget.getHeight();
            entry.widget.setHeight(entry.height);
            total += entry.height + gap;
        }
        return Math.max(0, total - gap);
    }

    private void revealStep() {
        Entry entry = reveal;
        int top = 0;
        for (Entry other : entries) {
            if (other == entry) break;
            top += other.shownHeight() + gap;
        }
        if (top + entry.shownHeight() > scrollTarget + height) scrollTarget = Math.min(top, top + entry.shownHeight() - height);
        if (top < scrollTarget) scrollTarget = top;
        if (entry.shown == entry.height) reveal = null;
    }

    private static double approach(double from, double to, double amount) {
        double next = Mth.lerp(1 - Math.exp(-amount), from, to);
        return Math.abs(next - to) < 0.5 ? to : next;
    }

    private int maxScroll() {
        return Math.max(0, contentHeight - height);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        long now = Util.getNanos();
        update(lastFrame == 0 ? 0 : Math.min(0.1, (now - lastFrame) / 1e9));
        lastFrame = now;

        graphics.enableScissor(getX(), getY(), getX() + getEntryWidth(), getBottom());
        for (Entry entry : entries) {
            int top = entry.widget.getY();
            int bottom = top + entry.shownHeight();
            if (bottom <= getY()) continue;
            if (top >= getBottom()) break;
            boolean clip = entry.shownHeight() < entry.height;
            if (clip) graphics.enableScissor(getX(), top, getX() + getEntryWidth(), bottom);
            String folder = entry.widget instanceof ResizableEntry resizable ? resizable.spriteFolder() : null;
            BlockNetThemes.withFolder(folder, () -> entry.widget.extractRenderState(graphics, mouseX, mouseY, partialTick));
            if (clip) graphics.disableScissor();
        }
        graphics.disableScissor();

        if (maxScroll() > 0) {
            BlockNetSprites.draw(graphics, BlockNetSprites.SCROLL_TRACK, barX(), getY(), BAR_WIDTH, height);
            BlockNetSprites.draw(graphics, BlockNetSprites.SCROLL_THUMB, barX(), thumbY(), BAR_WIDTH, thumbHeight());
        }
    }

    private int barX() {
        return getRight() - BAR_WIDTH;
    }

    private int thumbHeight() {
        return Mth.clamp(height * height / Math.max(1, contentHeight), Math.min(MIN_THUMB, height), height);
    }

    private int thumbY() {
        return getY() + (int) Math.round(scroll / Math.max(1, maxScroll()) * (height - thumbHeight()));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x(), mouseY = event.y();
        if (!isMouseOver(mouseX, mouseY)) return false;
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && maxScroll() > 0 && mouseX >= barX()) {
            boolean onThumb = mouseY >= thumbY() && mouseY < thumbY() + thumbHeight();
            barGrab = onThumb ? mouseY - thumbY() : thumbHeight() / 2.0;
            draggingBar = true;
            setFocused((GuiEventListener) null);
            setDragging(true);
            dragBar(mouseY);
            return true;
        }
        for (Entry entry : entries) {
            int top = entry.widget.getY();
            if (mouseY < top || mouseY >= top + entry.shownHeight()) continue;
            if (!entry.widget.mouseClicked(event, doubleClick)) break;
            setFocused(entry.widget);
            if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) setDragging(true);
            return true;
        }
        setFocused((GuiEventListener) null);
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (draggingBar) {
            dragBar(event.y());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (draggingBar && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            draggingBar = false;
            setDragging(false);
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (!isMouseOver(mouseX, mouseY)) return false;
        if (getChildAt(mouseX, mouseY).filter(child -> child.mouseScrolled(mouseX, mouseY, scrollX, scrollY)).isPresent()) return true;
        reveal = null;
        scrollTo(scrollTarget - scrollY * SCROLL_STEP);
        return true;
    }

    private void dragBar(double mouseY) {
        reveal = null;
        double free = Math.max(1, height - thumbHeight());
        scrollTo((mouseY - barGrab - getY()) / free * maxScroll());
        scroll = scrollTarget;
    }

    @Override
    public void setFocused(@Nullable GuiEventListener listener) {
        if (listener == getFocused()) return;
        super.setFocused(listener);
        if (listener == null || !Minecraft.getInstance().getLastInputType().isKeyboard()) return;
        for (Entry entry : entries) if (entry.widget == listener) reveal = entry;
    }

    @Override
    public void setFocused(boolean focused) {
        if (!focused) setFocused((GuiEventListener) null);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        if (getFocused() instanceof AbstractWidget widget) widget.updateNarration(output.nest());
    }

}
