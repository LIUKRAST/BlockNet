package net.liukrast.blocknet.api.client.row;

import net.liukrast.blocknet.BlockNetConstants;
import net.liukrast.blocknet.api.client.ResizableEntry;
import net.liukrast.blocknet.api.client.SettingContext;
import net.liukrast.blocknet.api.setting.SettingType;
import net.liukrast.blocknet.client.BlockNetSprites;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Edits one setting, with any widget and any height.
 *
 * @param <T> the type of the value
 */
public abstract class SettingRow<T> extends AbstractContainerWidget implements ResizableEntry {
    protected final SettingContext<T> context;
    private final List<AbstractWidget> children = new ArrayList<>();
    private Runnable layoutListener = () -> {};

    /**
     * Creates a row.
     *
     * @param context the access to the value
     */
    protected SettingRow(SettingContext<T> context) {
        super(0, 0, 0, 0, context.title());
        this.context = context;
    }

    /**
     * Updates the widgets. Called when any setting of the block changes.
     */
    public void refresh() {}

    @Override
    public abstract int layout(int width);

    /**
     * Asks for a new layout. Call it when the height may have changed.
     */
    protected final void requestLayout() {
        layoutListener.run();
    }

    /**
     * Adds a widget.
     *
     * @param widget the widget
     * @param <W>    the widget class
     * @return the same widget
     */
    protected final <W extends AbstractWidget> W add(W widget) {
        children.add(widget);
        return widget;
    }

    /**
     * Removes a widget.
     *
     * @param widget the widget
     */
    protected final void remove(AbstractWidget widget) {
        if (getFocused() == widget) setFocused((GuiEventListener) null);
        children.remove(widget);
    }

    /**
     * Uses the sprites of the folder of the setting type first: {@code color/} for {@link net.liukrast.blocknet.api.setting.ColorSetting},
     * {@code <namespace>/<path>/} for types of other mods.
     */
    @Override
    public @Nullable String spriteFolder() {
        SettingType<?> type = context.type();
        if (type == null) return null;
        var id = type.id();
        return id.getNamespace().equals(BlockNetConstants.MOD_ID) ? id.getPath() : id.getNamespace() + "/" + id.getPath();
    }

    @Override
    public final void setLayoutListener(Runnable listener) {
        layoutListener = listener;
    }

    @Override
    public final List<AbstractWidget> children() {
        return Collections.unmodifiableList(children);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        BlockNetSprites.draw(graphics, BlockNetSprites.ROW, getX(), getY(), width, height);
        boolean editable = context.editable();
        for (AbstractWidget child : children) {
            child.active = editable;
            child.extractRenderState(graphics, mouseX, mouseY, partialTick);
        }
    }

    @Override
    protected int contentHeight() {
        return height;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        // Not the superclass, which takes every scroll: the list around this row must get it
        return getChildAt(mouseX, mouseY).filter(child -> child.mouseScrolled(mouseX, mouseY, scrollX, scrollY)).isPresent();
    }

    @Override
    public void setX(int x) {
        int offset = x - getX();
        super.setX(x);
        if (offset != 0) for (AbstractWidget child : children) child.setX(child.getX() + offset);
    }

    @Override
    public void setY(int y) {
        int offset = y - getY();
        super.setY(y);
        if (offset != 0) for (AbstractWidget child : children) child.setY(child.getY() + offset);
    }

    @Override
    public void setFocused(boolean focused) {
        if (!focused) setFocused((GuiEventListener) null);
    }

    @Override
    public void setFocused(@Nullable GuiEventListener listener) {
        if (listener == getFocused()) return;
        super.setFocused(listener);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, context.title());
        if (getFocused() instanceof AbstractWidget widget) widget.updateNarration(output.nest());
    }
}
