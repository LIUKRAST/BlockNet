package net.liukrast.blocknet.api.client.widget;

import net.liukrast.blocknet.client.BlockNetSprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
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
    public void onPress() {
        onPress.run();
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        var sprites = selected ? BlockNetSprites.BUTTON_SELECTED : BlockNetSprites.BUTTON;
        BlockNetSprites.draw(graphics, sprites.get(active, isHoveredOrFocused()), getX(), getY(), width, height);
        int color = !active ? BlockNetSprites.TEXT_DISABLED : selected ? BlockNetSprites.TEXT_SELECTED : BlockNetSprites.TEXT;
        renderScrollingString(graphics, Minecraft.getInstance().font, 4, color);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
