package net.liukrast.blocknet.client;

import net.liukrast.blocknet.api.client.SettingContext;
import net.liukrast.blocknet.api.client.row.SettingRow;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

class ErrorRow<T> extends SettingRow<T> {
    private final Component error;

    ErrorRow(SettingContext<T> context, Component error) {
        super(context);
        this.error = error;
    }

    @Override
    public int layout(int width) {
        return 20;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(graphics, mouseX, mouseY, partialTick);
        graphics.drawString(Minecraft.getInstance().font, error, getX() + 4, getY() + 6, 0xFFFF5555);
    }
}
