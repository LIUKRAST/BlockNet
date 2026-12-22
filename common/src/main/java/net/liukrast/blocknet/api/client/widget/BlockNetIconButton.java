package net.liukrast.blocknet.api.client.widget;

import net.liukrast.blocknet.api.client.BlockNetIcon;
import net.liukrast.blocknet.client.BlockNetSprites;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/**
 * A square button that shows an icon, with its name as tooltip.
 */
public class BlockNetIconButton extends AbstractButton {
    /**
     * The space between the border of the button and the icon.
     */
    public static final int MARGIN = 2;

    private final BlockNetIcon icon;
    private final Runnable onPress;
    private boolean selected;
    private int iconMargin = MARGIN;

    /**
     * Creates a button of the normal size.
     *
     * @param name    the name of the icon, shown as tooltip and narrated
     * @param icon    the icon
     * @param onPress called when clicked
     */
    public BlockNetIconButton(Component name, BlockNetIcon icon, Runnable onPress) {
        super(0, 0, BlockNetIcon.SIZE + MARGIN * 2, BlockNetIcon.SIZE + MARGIN * 2, name);
        this.icon = icon;
        this.onPress = onPress;
        setTooltip(Tooltip.create(name));
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public boolean isSelected() {
        return selected;
    }

    /**
     * Sets the space between the border of the button and the icon, {@link #MARGIN} by default.
     *
     * @param iconMargin the space in pixels
     */
    public void setIconMargin(int iconMargin) {
        this.iconMargin = Math.max(0, iconMargin);
    }

    @Override
    public void onPress(InputWithModifiers input) {
        onPress.run();
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        var sprites = selected ? BlockNetSprites.BUTTON_SELECTED : BlockNetSprites.BUTTON;
        boolean hovered = isHoveredOrFocused();
        int size = Math.max(0, Math.min(width, height) - iconMargin * 2);
        BlockNetSprites.drawWithContent(graphics, sprites.get(active, hovered), getX(), getY(), width, height,
                () -> icon.render(graphics, new BlockNetIcon.Context(getX() + (width - size) / 2, getY() + (height - size) / 2, size,
                        partialTick, hovered, selected, active)));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
