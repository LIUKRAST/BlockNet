package net.liukrast.blocknet.api.client.row;

import net.liukrast.blocknet.api.client.BlockNetTheme;
import net.liukrast.blocknet.api.client.SettingContext;
import net.liukrast.blocknet.api.client.widget.BlockNetSlider;
import net.liukrast.blocknet.api.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * A row with a slider.
 *
 * @param <N> the type of the number
 */
public class SliderRow<N extends Number> extends LabeledRow<N> {
    private final NumberSetting<N> setting;
    private final BlockNetSlider slider;
    private final int textWidth;
    private String text = "";

    public SliderRow(NumberSetting<N> setting, SettingContext<N> context) {
        super(context);
        this.setting = setting;
        Font font = Minecraft.getInstance().font;
        this.textWidth = Math.max(font.width(setting.format(setting.fromDouble(setting.min()))), font.width(setting.format(setting.fromDouble(setting.max()))));
        this.slider = add(new BlockNetSlider(context.title(), setting.step() / (setting.max() - setting.min()),
                progress -> progressOf(valueAt(progress)),
                progress -> text = setting.format(valueAt(progress)),
                progress -> context.setValue(valueAt(progress))));
        refresh();
    }

    private N valueAt(double progress) {
        return setting.snap(setting.min() + progress * (setting.max() - setting.min()));
    }

    private double progressOf(N value) {
        return (value.doubleValue() - setting.min()) / (setting.max() - setting.min());
    }

    @Override
    public void refresh() {
        if (slider.isChanging()) return;
        slider.setProgress(progressOf(context.value()));
        text = setting.format(context.value());
    }

    @Override
    protected int layoutControl(int x, int y, int controlWidth) {
        slider.setPosition(x, y + (LINE_HEIGHT - slider.getHeight()) / 2);
        slider.setWidth(controlWidth - textWidth - PADDING);
        return 0;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTick);
        Font font = Minecraft.getInstance().font;
        graphics.text(font, text, getRight() - PADDING - font.width(text), getY() + (LINE_HEIGHT - 8) / 2,
                context.editable() ? BlockNetTheme.current().text() : BlockNetTheme.current().textDisabled());
    }
}
