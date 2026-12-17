package net.liukrast.blocknet.api.client.row;

import net.liukrast.blocknet.api.client.SettingContext;
import net.liukrast.blocknet.api.client.widget.BlockNetButton;
import net.liukrast.blocknet.api.client.widget.BlockNetTextField;
import net.liukrast.blocknet.api.client.widget.ColorPicker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.CommonComponents;

import java.util.Locale;

/**
 * A row with a color picker.
 */
public class ColorRow extends ExpandableRow<Integer> {
    private static final int PICKER_HEIGHT = 64;
    private static final int FIELD_HEIGHT = 14;

    private final BlockNetButton header;
    private final ColorPicker picker;
    private final BlockNetTextField field;
    private int shown;

    public ColorRow(SettingContext<Integer> context) {
        super(context);
        header = add(new BlockNetButton(CommonComponents.EMPTY, () -> setExpanded(!isExpanded())));
        picker = new ColorPicker(context.title(), this::show, context::setValue);
        field = new BlockNetTextField(context.title(), 7, text -> text.matches("#?[0-9a-fA-F]{0,6}"), this::commitText);
        refresh();
    }

    @Override
    public void refresh() {
        if (picker.isChanging()) return;
        picker.setColor(context.value());
        show(context.value());
    }

    private void show(int color) {
        shown = color;
        if (!field.isFocused()) field.setText(hex(color));
    }

    private void commitText(String text) {
        String digits = text.startsWith("#") ? text.substring(1) : text;
        if (digits.length() == 6) {
            int color = Integer.parseInt(digits, 16);
            if (color != context.value()) context.setValue(color);
        } else field.setText(hex(shown));
    }

    private static String hex(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF);
    }

    @Override
    protected void onExpandedChanged() {
        if (isExpanded()) {
            add(picker);
            add(field);
        } else {
            remove(picker);
            remove(field);
        }
    }

    @Override
    protected void layoutHeader(int x, int y, int controlWidth) {
        header.setRectangle(controlWidth, 16, x, y + 2);
    }

    @Override
    protected int layoutContent(int x, int y, int contentWidth) {
        picker.setRectangle(contentWidth, PICKER_HEIGHT, x, y);
        field.setRectangle(contentWidth, FIELD_HEIGHT, x, y + PICKER_HEIGHT + PADDING);
        return PICKER_HEIGHT + PADDING + FIELD_HEIGHT;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(graphics, mouseX, mouseY, partialTick);
        graphics.fill(header.getX() + 3, header.getY() + 3, header.getRight() - 3, header.getBottom() - 3, 0xFF000000 | shown);
    }
}
