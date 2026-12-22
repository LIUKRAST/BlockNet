package net.liukrast.blocknet.api.client.widget;

import net.liukrast.blocknet.client.BlockNetSprites;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * A text field that saves with Enter or when it loses the focus.
 */
public class BlockNetTextField extends EditBox {
    private static final int MARGIN_X = 4;

    private final Consumer<String> onCommit;
    private final Predicate<String> filter;
    private boolean editable = true;

    public BlockNetTextField(Component name, int maxLength, Predicate<String> filter, Consumer<String> onCommit) {
        super(Minecraft.getInstance().font, 0, 0, 60, 14, name);
        this.onCommit = onCommit;
        setMaxLength(maxLength);
        this.filter = filter;
        setBordered(false);
    }

    /**
     * Writes a text only if the filter accepts the result. Deleting is always allowed.
     */
    @Override
    public void insertText(String input) {
        String before = getValue();
        int cursor = getCursorPosition();
        super.insertText(input);
        if (!input.isEmpty() && !filter.test(getValue())) {
            setValue(before);
            moveCursorTo(cursor, false);
        }
    }

    public void setText(String text) {
        setValue(text);
        moveCursorToStart(false);
    }

    @Override
    public void setFocused(boolean focused) {
        boolean lost = isFocused() && !focused;
        super.setFocused(focused);
        if (lost) onCommit.accept(getValue());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (isFocused() && event.isConfirmation()) {
            onCommit.accept(getValue());
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        String sprite = BlockNetSprites.FIELD.get(active, isFocused());
        BlockNetSprites.draw(graphics, sprite, getX(), getY(), width, height);
        if (active != editable) {
            editable = active;
            setEditable(active);
        }
        int offsetY = (height - 8) / 2;
        BlockNetSprites.withContentOffset(graphics, sprite, () -> {
            graphics.pose().pushMatrix();
            graphics.pose().translate(MARGIN_X, offsetY);
            super.extractWidgetRenderState(graphics, mouseX - MARGIN_X, mouseY - offsetY, partialTick);
            graphics.pose().popMatrix();
        });
    }

    @Override
    public int getInnerWidth() {
        return width - MARGIN_X * 2;
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        super.onClick(new MouseButtonEvent(event.x() - MARGIN_X, event.y(), event.buttonInfo()), doubleClick);
    }
}
