package net.liukrast.blocknet.client;

import net.liukrast.blocknet.api.client.BlockNetIcon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

class TabButton extends AbstractButton {
    private static final int TEXT_X = 22;

    private final BlockNetIcon icon;
    private final @Nullable Component modName;
    private final Runnable onSelect;
    boolean selected;

    TabButton(Component title, BlockNetIcon icon, @Nullable Component modName, Runnable onSelect) {
        super(0, 0, 0, modName == null ? 20 : 26, title);
        this.icon = icon;
        this.modName = modName;
        this.onSelect = onSelect;
    }

    @Override
    public void onPress() {
        onSelect.run();
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        var font = Minecraft.getInstance().font;
        var sprites = selected ? BlockNetSprites.TAB_SELECTED : BlockNetSprites.TAB;
        BlockNetSprites.draw(graphics, sprites.get(active, isHoveredOrFocused()), getX(), getY(), width, height);
        icon.render(graphics, getX() + 3, getY() + (height - BlockNetIcon.SIZE) / 2);
        if (modName == null) {
            text(graphics, getMessage(), getY() + (height - 9) / 2 + 1, selected ? BlockNetSprites.TEXT_SELECTED : BlockNetSprites.TEXT);
        } else {
            text(graphics, getMessage(), getY() + 4, selected ? BlockNetSprites.TEXT_SELECTED : BlockNetSprites.TEXT);
            text(graphics, modName, getY() + 14, BlockNetSprites.TEXT_SECONDARY);
        }
    }

    private void text(GuiGraphics graphics, Component text, int y, int color) {
        var font = Minecraft.getInstance().font;
        int from = getX() + TEXT_X, to = getRight() - 3;
        if (font.width(text) <= to - from) graphics.drawString(font, text, from, y, color);
        else renderScrollingString(graphics, font, text, from, y, to, y + 9, color);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
