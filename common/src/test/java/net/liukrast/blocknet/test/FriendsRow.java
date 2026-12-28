package net.liukrast.blocknet.test;

import net.liukrast.blocknet.api.client.SettingContext;
import net.liukrast.blocknet.api.client.row.LabeledRow;
import net.liukrast.blocknet.api.client.widget.BlockNetButton;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class FriendsRow extends LabeledRow<List<String>> {
    private final BlockNetButton addButton;
    private final List<BlockNetButton> friends = new ArrayList<>();

    public FriendsRow(SettingContext<List<String>> context) {
        super(context);
        addButton = add(new BlockNetButton(Component.literal("Add"), () -> {
            List<String> next = new ArrayList<>(context.value());
            next.add("Friend " + (next.size() + 1));
            context.setValue(next);
        }));
        refresh();
    }

    @Override
    public void refresh() {
        friends.forEach(this::remove);
        friends.clear();
        for (String name : context.value()) {
            friends.add(add(new BlockNetButton(Component.literal("Remove " + name), () -> {
                List<String> next = new ArrayList<>(context.value());
                next.remove(name);
                context.setValue(next);
            })));
        }
        requestLayout();
    }

    @Override
    protected int layoutControl(int x, int y, int controlWidth) {
        addButton.setRectangle(controlWidth, 16, x, y + 2);
        for (int i = 0; i < friends.size(); i++) {
            friends.get(i).setRectangle(getWidth() - PADDING * 2, 16, getX() + PADDING, y + LINE_HEIGHT + i * 18);
        }
        return friends.size() * 18;
    }
}
