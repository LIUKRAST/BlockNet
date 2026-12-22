package net.liukrast.blocknet.api.client.row;

import net.liukrast.blocknet.api.client.BlockNetTheme;
import net.liukrast.blocknet.api.client.SettingContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

/**
 * A row with the title on the left and a control on the right.
 *
 * @param <T> the type of the value
 */
public abstract class LabeledRow<T> extends SettingRow<T> {
    public static final int LINE_HEIGHT = 20;
    protected static final int PADDING = 4;

    private FormattedCharSequence label = FormattedCharSequence.EMPTY;

    /**
     * Creates a row.
     *
     * @param context the access to the value
     */
    protected LabeledRow(SettingContext<T> context) {
        super(context);
    }

    /**
     * Places the control.
     *
     * @param x            the left position of the control
     * @param y            the top position of the row
     * @param controlWidth the available width
     * @return the height needed below the first line
     */
    protected abstract int layoutControl(int x, int y, int controlWidth);

    @Override
    public final int layout(int width) {
        int labelWidth = width / 2 - PADDING;
        var font = Minecraft.getInstance().font;
        label = shorten(font, context.title(), labelWidth - PADDING);
        updateTooltip(font.width(context.title()) > labelWidth - PADDING);
        int extra = layoutControl(getX() + labelWidth + PADDING, getY(), width - labelWidth - PADDING * 2);
        return LINE_HEIGHT + extra;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.text(Minecraft.getInstance().font, label, getX() + PADDING, getY() + (LINE_HEIGHT - 8) / 2,
                context.editable() ? BlockNetTheme.current().text() : BlockNetTheme.current().textDisabled());
    }

    private void updateTooltip(boolean shortened) {
        Component description = context.description();
        if (!shortened) setTooltip(description == null ? null : Tooltip.create(description));
        else setTooltip(Tooltip.create(description == null ? context.title() : context.title().copy().append("\n").append(description)));
    }

    protected static FormattedCharSequence shorten(Font font, FormattedText text, int width) {
        if (font.width(text) > width) {
            text = FormattedText.composite(font.substrByWidth(text, width - font.width(CommonComponents.ELLIPSIS)), CommonComponents.ELLIPSIS);
        }
        return Language.getInstance().getVisualOrder(text);
    }
}
