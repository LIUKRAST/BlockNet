package net.liukrast.blocknet.client;

import net.liukrast.blocknet.api.client.BlockNetTheme;
import net.liukrast.blocknet.api.client.BlockNetIcon;
import net.liukrast.blocknet.api.client.BlockNetLayout;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

class TabButton extends AbstractButton {
    private final BlockNetLayout.Tabs layout;
    private final BlockNetIcon icon;
    private final @Nullable Component modName;
    private final Runnable onSelect;
    boolean selected;

    TabButton(BlockNetLayout.Tabs layout, Component title, BlockNetIcon icon, @Nullable Component modName, Runnable onSelect) {
        super(0, 0, 0, modName == null ? layout.height() : layout.heightWithMod(), title);
        this.layout = layout;
        this.icon = icon;
        this.modName = modName;
        this.onSelect = onSelect;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        onSelect.run();
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        var sprites = selected ? BlockNetSprites.TAB_SELECTED : BlockNetSprites.TAB;
        String sprite = sprites.get(active, isHoveredOrFocused());
        BlockNetSprites.draw(graphics, sprite, getX(), getY(), width, height);
        BlockNetSprites.withContentOffset(graphics, sprite, () -> renderContent(graphics, partialTick));
    }

    private void renderContent(GuiGraphicsExtractor graphics, float partialTick) {
        icon.render(graphics, new BlockNetIcon.Context(getX() + layout.iconX(), getY() + (height - BlockNetIcon.SIZE) / 2, BlockNetIcon.SIZE,
                partialTick, isHoveredOrFocused(), selected, active));
        if (modName == null) {
            text(graphics, message, getY() + (height - 9) / 2 + 1, selected ? BlockNetTheme.current().textSelected() : BlockNetTheme.current().text());
        } else {
            text(graphics, message, getY() + layout.titleY(), selected ? BlockNetTheme.current().textSelected() : BlockNetTheme.current().text());
            text(graphics, modName, getY() + layout.modY(), BlockNetTheme.current().textSecondary());
        }
    }

    private void text(GuiGraphicsExtractor graphics, Component text, int y, int color) {
        var font = Minecraft.getInstance().font;
        int from = getX() + layout.textX(), to = getRight() - layout.textRight();
        if (font.width(text) <= to - from) graphics.text(font, text, from, y, color);
        else BlockNetText.scrolling(graphics, text, from, y, to, y + 9, color);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
