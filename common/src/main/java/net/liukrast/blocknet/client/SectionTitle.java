package net.liukrast.blocknet.client;

import net.liukrast.blocknet.api.client.BlockNetIcon;
import net.liukrast.blocknet.api.client.BlockNetLayout;
import net.liukrast.blocknet.api.client.BlockNetTheme;
import net.liukrast.blocknet.api.client.ResizableEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

/**
 * The title of a tab, above its settings in the overview.
 */
class SectionTitle extends AbstractWidget implements ResizableEntry {
    private static final String SPRITE = "section";

    private final BlockNetLayout.Sections layout;
    private final BlockNetIcon icon;
    private final @Nullable Component modName;
    boolean first;

    SectionTitle(BlockNetLayout.Sections layout, Component title, BlockNetIcon icon, @Nullable Component modName) {
        super(0, 0, 0, layout.height(), title);
        this.layout = layout;
        this.icon = icon;
        this.modName = modName;
        this.active = false;
    }

    @Override
    public int layout(int width) {
        return layout.height() + (first ? 0 : layout.marginTop());
    }

    @Override
    public void setLayoutListener(Runnable listener) {
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        var font = Minecraft.getInstance().font;
        BlockNetTheme theme = BlockNetTheme.current();
        int top = getY() + (first ? 0 : layout.marginTop()), height = layout.height();
        Identifier sprite = theme.optionalSprite(SPRITE);
        if (sprite != null) BlockNetSprites.draw(graphics, sprite, getX(), top, width, height);
        Runnable content = () -> {
            icon.render(graphics, new BlockNetIcon.Context(getX() + layout.iconX(), top + (height - BlockNetIcon.SIZE) / 2, BlockNetIcon.SIZE,
                    partialTick, false, false, true));
            int textX = getX() + layout.textX(), textY = top + (height - 8) / 2;
            graphics.text(font, getMessage(), textX, textY, theme.text(), false);
            int end = textX + font.width(getMessage());
            if (modName != null) {
                graphics.text(font, modName, end + 4, textY, theme.textSecondary(), false);
                end += 4 + font.width(modName);
            }
            if (sprite == null && end + 4 < getRight()) graphics.fill(end + 4, top + height / 2, getRight(), top + height / 2 + 1, theme.textSecondary());
        };
        if (sprite != null) BlockNetSprites.withContentOffset(graphics, SPRITE, content);
        else content.run();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(net.minecraft.client.gui.narration.NarratedElementType.TITLE, getMessage());
    }
}
