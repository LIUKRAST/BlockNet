package net.liukrast.blocknet.api.client.row;

import net.liukrast.blocknet.api.client.BlockNetTheme;
import net.liukrast.blocknet.api.client.SettingContext;
import net.liukrast.blocknet.api.client.widget.BlockNetTextField;
import net.liukrast.blocknet.api.client.widget.ColorPicker;
import net.liukrast.blocknet.api.client.widget.ColorSwatch;
import net.liukrast.blocknet.client.BlockNetSprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A row with the title, then a square button for each preset color and a last one for a custom color.
 * The custom button opens a picker for any color.
 */
public class ColorRow extends SettingRow<Integer> {
    private static final int PADDING = 4;
    private static final int TITLE_LINE = 16;
    private static final int GAP = 2;
    private static final int PICKER_HEIGHT = 64;
    private static final int FIELD_HEIGHT = 14;

    private final List<Integer> presets;
    private final List<ColorSwatch> swatches = new ArrayList<>();
    private final ColorSwatch customSwatch;
    private final ColorPicker picker;
    private final BlockNetTextField field;
    private FormattedCharSequence title = FormattedCharSequence.EMPTY;
    private @Nullable Component titleTooltip;
    private boolean expanded;
    private int custom, shown;

    /**
     * Creates a row.
     *
     * @param context the access to the value
     * @param presets the RGB colors shown as buttons
     */
    public ColorRow(SettingContext<Integer> context, List<Integer> presets) {
        super(context);
        this.presets = List.copyOf(presets);
        for (int color : this.presets) {
            swatches.add(add(new ColorSwatch(Component.literal(hex(color)), () -> color,
                    BlockNetSprites.SWATCH, BlockNetSprites.SWATCH_SELECTED, () -> choosePreset(color))));
        }
        customSwatch = add(new ColorSwatch(Component.translatable("blocknet.custom_color"), () -> custom,
                BlockNetSprites.SWATCH_CUSTOM, BlockNetSprites.SWATCH_CUSTOM_SELECTED, this::pressCustom));
        picker = new ColorPicker(context.title(), this::show, context::setValue);
        field = new BlockNetTextField(context.title(), 7, text -> text.matches("#?[0-9a-fA-F]{0,6}"), this::commitText);
        custom = context.value();
        refresh();
    }

    private void choosePreset(int color) {
        setExpanded(false);
        if (color != context.value()) context.setValue(color);
    }

    private void pressCustom() {
        if (!expanded && custom != context.value()) context.setValue(custom);
        setExpanded(!expanded);
    }

    private boolean isCustom() {
        return !presets.contains(context.value());
    }

    @Override
    public void refresh() {
        int value = context.value();
        if (!presets.contains(value) && !picker.isChanging()) custom = value;
        for (int i = 0; i < swatches.size(); i++) swatches.get(i).setSelected(presets.get(i) == value);
        customSwatch.setSelected(isCustom());
        if (picker.isChanging()) return;
        picker.setColor(value);
        show(value);
    }

    private void show(int color) {
        shown = color;
        if (picker.isChanging()) custom = color;
        if (!field.isFocused()) field.setText(hex(color));
    }

    private void commitText(String text) {
        String digits = text.startsWith("#") ? text.substring(1) : text;
        if (digits.length() == 6) {
            int color = Integer.parseInt(digits, 16);
            custom = color;
            if (color != context.value()) context.setValue(color);
        } else field.setText(hex(shown));
    }

    private static String hex(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF);
    }

    /**
     * Checks if the picker is open.
     *
     * @return {@code true} if open
     */
    public boolean isExpanded() {
        return expanded;
    }

    /**
     * Opens or closes the picker.
     *
     * @param expanded {@code true} to open it
     */
    public void setExpanded(boolean expanded) {
        if (this.expanded == expanded) return;
        this.expanded = expanded;
        if (expanded) {
            picker.setColor(custom);
            add(picker);
            add(field);
        } else {
            remove(picker);
            remove(field);
        }
        requestLayout();
    }

    @Override
    public int layout(int width) {
        var font = Minecraft.getInstance().font;
        int available = width - PADDING * 2;
        title = LabeledRow.shorten(font, context.title(), available);
        Component description = context.description();
        titleTooltip = font.width(context.title()) <= available ? description
                : description == null ? context.title() : context.title().copy().append("\n").append(description);

        int perLine = Math.max(1, (available + GAP) / (ColorSwatch.SIZE + GAP));
        int x = getX() + PADDING, y = getY() + TITLE_LINE;
        List<ColorSwatch> all = new ArrayList<>(swatches);
        all.add(customSwatch);
        for (int i = 0; i < all.size(); i++) {
            all.get(i).setPosition(x + i % perLine * (ColorSwatch.SIZE + GAP), y + i / perLine * (ColorSwatch.SIZE + GAP));
        }
        int lines = (all.size() + perLine - 1) / perLine;
        int bottom = TITLE_LINE + lines * (ColorSwatch.SIZE + GAP) - GAP + PADDING;
        if (!expanded) return bottom;

        picker.setRectangle(available, PICKER_HEIGHT, x, getY() + bottom);
        field.setRectangle(available, FIELD_HEIGHT, x, getY() + bottom + PICKER_HEIGHT + PADDING);
        return bottom + PICKER_HEIGHT + PADDING + FIELD_HEIGHT + PADDING;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(graphics, mouseX, mouseY, partialTick);
        var font = Minecraft.getInstance().font;
        int titleX = getX() + PADDING, titleY = getY() + (TITLE_LINE - 8) / 2 + 1;
        graphics.drawString(font, title, titleX, titleY,
                context.editable() ? BlockNetTheme.current().text() : BlockNetTheme.current().textDisabled());
        boolean overTitle = mouseX >= titleX && mouseX < titleX + font.width(title) && mouseY >= titleY && mouseY < titleY + 9;
        if (overTitle && titleTooltip != null && Minecraft.getInstance().screen != null)
            Minecraft.getInstance().screen.setTooltipForNextRenderPass(font.split(titleTooltip, 200));
    }
}
