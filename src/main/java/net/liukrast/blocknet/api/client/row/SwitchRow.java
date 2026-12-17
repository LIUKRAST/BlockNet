package net.liukrast.blocknet.api.client.row;

import net.liukrast.blocknet.api.client.SettingContext;
import net.liukrast.blocknet.api.client.widget.BlockNetSwitch;

/**
 * A row with a switch.
 */
public class SwitchRow extends LabeledRow<Boolean> {
    private final BlockNetSwitch control;

    public SwitchRow(SettingContext<Boolean> context) {
        super(context);
        control = add(new BlockNetSwitch(context.title(), context.value(), context::setValue));
    }

    @Override
    public void refresh() {
        control.setOn(context.value());
    }

    @Override
    protected int layoutControl(int x, int y, int controlWidth) {
        control.setPosition(x + controlWidth - control.getWidth(), y + (LINE_HEIGHT - control.getHeight()) / 2);
        return 0;
    }
}
