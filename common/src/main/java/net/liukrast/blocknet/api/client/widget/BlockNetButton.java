package net.liukrast.blocknet.api.client.widget;

import net.liukrast.blocknet.api.client.BlockNetTheme;
import net.liukrast.blocknet.client.BlockNetSprites;
import net.minecraft.client.input.InputWithModifiers;
import net.liukrast.blocknet.client.BlockNetText;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/**
 * A button with the BlockNet look.
 */
public class BlockNetButton extends AbstractButton {
    private final Runnable onPress;
    private boolean selected;

    public BlockNetButton(Component text, Runnable onPress) {
        super(0, 0, 60, 16, text);
        this.onPress = onPress;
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
        int color = !active ? BlockNetTheme.current().textDisabled() : selected ? BlockNetTheme.current().textSelected() : BlockNetTheme.current().text();
        BlockNetSprites.drawWithContent(graphics, sprite(), getX(), getY(), width, height,
                () -> BlockNetText.scrolling(graphics, message, getX() + 4, getY(), getRight() - 4, getBottom(), color));
    }

    /**
     * Returns the name of the sprite drawn now, to place other things on the button with its content offset.
     *
     * @return the sprite name
     */
    public String sprite() {
        return (selected ? BlockNetSprites.BUTTON_SELECTED : BlockNetSprites.BUTTON).get(active, isHoveredOrFocused());
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
