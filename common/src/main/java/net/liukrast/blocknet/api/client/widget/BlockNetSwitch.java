package net.liukrast.blocknet.api.client.widget;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.liukrast.blocknet.client.BlockNetSprites;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * An on and off switch.
 */
public class BlockNetSwitch extends AbstractButton {
    private final BooleanConsumer onChange;
    private boolean on;

    public BlockNetSwitch(Component name, boolean on, BooleanConsumer onChange) {
        super(0, 0, 24, 12, name);
        this.on = on;
        this.onChange = onChange;
    }

    public void setOn(boolean on) {
        this.on = on;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        on = !on;
        onChange.accept(on);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        var sprites = on ? BlockNetSprites.SWITCH_ON : BlockNetSprites.SWITCH_OFF;
        BlockNetSprites.draw(graphics, sprites.get(active, isHoveredOrFocused()), getX(), getY(), width, height);
    }

    @Override
    protected MutableComponent createNarrationMessage() {
        return CommonComponents.optionStatus(getMessage(), on);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
