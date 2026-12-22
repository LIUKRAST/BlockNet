package net.liukrast.blocknet.api.client.row;

import net.liukrast.blocknet.api.client.SettingContext;
import net.liukrast.blocknet.api.client.widget.BlockNetButton;
import net.liukrast.blocknet.client.BlockNetSprites;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * A row with a list of values to choose from.
 *
 * @param <T> the type of the value
 */
public class ChoiceRow<T> extends ExpandableRow<T> {
    private static final int OPTION_HEIGHT = 14;
    private static final int ARROW = 8;

    private final List<T> values;
    private final Function<T, Component> label;
    private final BlockNetButton header;
    private final List<BlockNetButton> options = new ArrayList<>();

    /**
     * Creates a row.
     *
     * @param context the access to the value
     * @param values  the available values
     * @param label   returns the name of a value
     */
    public ChoiceRow(SettingContext<T> context, List<T> values, Function<T, Component> label) {
        super(context);
        this.values = values;
        this.label = label;
        this.header = add(new BlockNetButton(label.apply(context.value()), () -> setExpanded(!isExpanded())));
    }

    @Override
    public void refresh() {
        header.setMessage(label.apply(context.value()));
        for (int i = 0; i < options.size(); i++) options.get(i).setSelected(Objects.equals(values.get(i), context.value()));
    }

    @Override
    protected void onExpandedChanged() {
        options.forEach(this::remove);
        options.clear();
        if (!isExpanded()) return;
        for (T value : values) {
            options.add(add(new BlockNetButton(label.apply(value), () -> {
                setExpanded(false);
                if (!Objects.equals(value, context.value())) context.setValue(value);
            })));
        }
        refresh();
    }

    @Override
    protected void layoutHeader(int x, int y, int controlWidth) {
        header.setRectangle(controlWidth, 16, x, y + 2);
    }

    @Override
    protected int layoutContent(int x, int y, int contentWidth) {
        for (int i = 0; i < options.size(); i++) options.get(i).setRectangle(contentWidth, OPTION_HEIGHT, x, y + i * OPTION_HEIGHT);
        return options.size() * OPTION_HEIGHT;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTick);
        BlockNetSprites.withContentOffset(graphics, header.sprite(), () ->
                BlockNetSprites.draw(graphics, isExpanded() ? BlockNetSprites.ARROW_UP : BlockNetSprites.ARROW_DOWN,
                        header.getRight() - ARROW - 4, header.getY() + (header.getHeight() - ARROW) / 2, ARROW, ARROW));
    }
}
