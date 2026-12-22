package net.liukrast.blocknet.test;

import net.liukrast.blocknet.api.client.SettingContext;
import net.liukrast.blocknet.api.client.row.LabeledRow;
import net.liukrast.blocknet.api.client.widget.BlockNetButton;
import net.minecraft.network.chat.Component;

public class KeyRow extends LabeledRow<String> {
    private final BlockNetButton button;

    public KeyRow(SettingContext<String> context) {
        super(context);
        button = add(new BlockNetButton(Component.empty(), () -> context.setValue(KeySetting.NONE)));
        refresh();
    }

    @Override
    public void refresh() {
        button.setMessage(Component.literal(context.value().isEmpty() ? "No key" : "Unbind key"));
    }

    @Override
    protected int layoutControl(int x, int y, int controlWidth) {
        button.setRectangle(controlWidth, 16, x, y + 2);
        return 0;
    }
}
