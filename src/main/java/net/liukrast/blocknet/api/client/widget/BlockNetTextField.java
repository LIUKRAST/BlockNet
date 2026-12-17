package net.liukrast.blocknet.api.client.widget;

import net.liukrast.blocknet.client.BlockNetSprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * A text field that saves with Enter or when it loses the focus.
 */
public class BlockNetTextField extends EditBox {
    private static final int MARGIN_X = 4;

    private final Consumer<String> onCommit;

    public BlockNetTextField(Component name, int maxLength, Predicate<String> filter, Consumer<String> onCommit) {
        super(Minecraft.getInstance().font, 0, 0, 60, 14, name);
        this.onCommit = onCommit;
        setMaxLength(maxLength);
        setFilter(filter);
        setBordered(false);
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
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (isFocused() && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            onCommit.accept(getValue());
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        String sprite = BlockNetSprites.FIELD.get(active, isFocused());
        BlockNetSprites.draw(graphics, sprite, getX(), getY(), width, height);
        setEditable(active);
        int offsetY = (height - 8) / 2;
        BlockNetSprites.withContentOffset(graphics, sprite, () -> {
            graphics.pose().pushPose();
            graphics.pose().translate(MARGIN_X, offsetY, 0);
            super.renderWidget(graphics, mouseX - MARGIN_X, mouseY - offsetY, partialTick);
            graphics.pose().popPose();
        });
    }

    @Override
    public int getInnerWidth() {
        return width - MARGIN_X * 2;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        super.onClick(mouseX - MARGIN_X, mouseY);
    }
}
