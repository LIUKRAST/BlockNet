package net.liukrast.blocknet.api.client.row;

import net.liukrast.blocknet.api.client.BlockNetIcon;
import net.liukrast.blocknet.api.client.BlockNetLayout;
import net.liukrast.blocknet.api.client.BlockNetTheme;
import net.liukrast.blocknet.api.client.SettingContext;
import net.liukrast.blocknet.api.client.widget.BlockNetIconButton;
import net.liukrast.blocknet.client.BlockNetSprites;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * A row with the title in the middle and one icon for each value below it.
 * When the icons don't fit, arrows on the sides move through them.
 *
 * @param <T> the type of the value
 */
public class IconChoiceRow<T> extends SettingRow<T> {
    private static final int PADDING = 4;
    private static final int TITLE_HEIGHT = 9;
    private static final int GAP = 2;
    private static final int ARROW_WIDTH = 12, ARROW = 8;

    private final List<T> values;
    private final List<BlockNetIconButton> buttons = new ArrayList<>();
    private final ArrowButton previous, next;
    private FormattedCharSequence title = FormattedCharSequence.EMPTY;
    private @Nullable Component titleTooltip;
    private int offset, shownCount, startX, iconsY;
    /** The side of the buttons, from the layout of the theme. */
    private int buttonSize = BlockNetLayout.Icons.DEFAULT.buttonSize();
    private @Nullable T shownValue;

    /**
     * Creates a row.
     *
     * @param context the access to the value
     * @param values  the available values
     * @param label   returns the name of a value, shown as tooltip of its icon
     * @param icon    returns the icon of a value
     */
    public IconChoiceRow(SettingContext<T> context, List<T> values, Function<T, Component> label, Function<T, BlockNetIcon> icon) {
        super(context);
        this.values = List.copyOf(values);
        for (T value : this.values) {
            buttons.add(add(new BlockNetIconButton(label.apply(value), icon.apply(value), () -> {
                if (!Objects.equals(value, context.value())) context.setValue(value);
            })));
        }
        previous = add(new ArrowButton(Component.translatable("blocknet.previous"), BlockNetSprites.ARROW_LEFT, -1));
        next = add(new ArrowButton(Component.translatable("blocknet.next"), BlockNetSprites.ARROW_RIGHT, 1));
        shownCount = this.values.size();
        refresh();
    }

    @Override
    public void refresh() {
        T value = context.value();
        for (int i = 0; i < buttons.size(); i++) buttons.get(i).setSelected(Objects.equals(values.get(i), value));
        if (!Objects.equals(value, shownValue)) {
            shownValue = value;
            int index = values.indexOf(value);
            if (index >= 0 && (index < offset || index >= offset + shownCount)) scrollTo(index - shownCount / 2);
        }
    }

    @Override
    public int layout(int width) {
        var font = Minecraft.getInstance().font;
        int available = width - PADDING * 2;
        title = LabeledRow.shorten(font, context.title(), available);
        boolean shortened = font.width(context.title()) > available;
        Component description = context.description();
        titleTooltip = !shortened ? description
                : description == null ? context.title() : context.title().copy().append("\n").append(description);

        BlockNetLayout.Icons icons = BlockNetTheme.current().layout().icons();
        buttonSize = Math.max(1, icons.buttonSize());
        for (BlockNetIconButton button : buttons) {
            button.setSize(buttonSize, buttonSize);
            button.setIconMargin(icons.iconMargin());
        }
        int count = values.size();
        boolean arrows = count * buttonSize + (count - 1) * GAP > available;
        shownCount = arrows ? Math.max(1, (available - (ARROW_WIDTH + GAP) * 2 + GAP) / (buttonSize + GAP)) : count;
        int group = shownCount * buttonSize + (shownCount - 1) * GAP;
        startX = (width - group) / 2;
        iconsY = PADDING + TITLE_HEIGHT + PADDING;

        previous.visible = next.visible = arrows;
        previous.setRectangle(ARROW_WIDTH, buttonSize, getX() + startX - GAP - ARROW_WIDTH, getY() + iconsY);
        next.setRectangle(ARROW_WIDTH, buttonSize, getX() + startX + group + GAP, getY() + iconsY);
        int index = values.indexOf(context.value());
        scrollTo(index >= offset && index < offset + shownCount ? offset : index - shownCount / 2);
        return iconsY + buttonSize + PADDING;
    }

    private void scrollTo(int offset) {
        this.offset = Math.clamp(offset, 0, Math.max(0, values.size() - shownCount));
        for (int i = 0; i < buttons.size(); i++) {
            BlockNetIconButton button = buttons.get(i);
            int slot = i - this.offset;
            button.visible = slot >= 0 && slot < shownCount;
            button.setPosition(getX() + startX + slot * (buttonSize + GAP), getY() + iconsY);
        }
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTick);
        var font = Minecraft.getInstance().font;
        int titleWidth = font.width(title);
        int titleX = getX() + (width - titleWidth) / 2, titleY = getY() + PADDING;
        graphics.text(font, title, titleX, titleY,
                context.editable() ? BlockNetTheme.current().text() : BlockNetTheme.current().textDisabled());
        boolean overTitle = mouseX >= titleX && mouseX < titleX + titleWidth && mouseY >= titleY && mouseY < titleY + TITLE_HEIGHT;
        if (overTitle && titleTooltip != null) graphics.setTooltipForNextFrame(font.split(titleTooltip, 200), mouseX, mouseY);
    }

    private class ArrowButton extends AbstractButton {
        private final String sprite;
        private final int direction;

        ArrowButton(Component name, String sprite, int direction) {
            super(0, 0, ARROW_WIDTH, BlockNetLayout.Icons.DEFAULT.buttonSize(), name);
            this.sprite = sprite;
            this.direction = direction;
        }

        private boolean canMove() {
            int target = offset + direction;
            return target >= 0 && target <= values.size() - shownCount;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            if (canMove()) scrollTo(offset + direction);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            boolean enabled = active && canMove();
            String button = BlockNetSprites.BUTTON.get(enabled, enabled && isHoveredOrFocused());
            BlockNetSprites.draw(graphics, button, getX(), getY(), width, height);
            BlockNetSprites.withContentOffset(graphics, button, () ->
                    BlockNetSprites.draw(graphics, BlockNetTheme.current().sprite(sprite), getX() + (width - ARROW) / 2, getY() + (height - ARROW) / 2,
                            ARROW, ARROW, enabled ? 0xFFFFFFFF : 0x66FFFFFF));
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
