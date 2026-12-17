package net.liukrast.blocknet.client;

import net.liukrast.blocknet.api.client.BlockNetIcon;
import net.liukrast.blocknet.api.client.BlockNetIcons;
import net.liukrast.blocknet.api.client.ScrollList;
import net.liukrast.blocknet.api.client.row.SettingRow;
import net.liukrast.blocknet.api.setting.SettingCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class BlockNetScreen extends Screen {
    private static final int MAX_WIDTH = 380, MAX_HEIGHT = 240;
    private static final int SCREEN_MARGIN = 10;
    private static final int PADDING = 8;
    private static final int HEADER = 22;
    private static final int BACKDROP = 0x60000000;

    final SettingsSession session;
    private @Nullable SettingCategory selected;
    private final Map<SettingCategory, TabButton> tabs = new HashMap<>();
    private final Map<String, SettingRow<?>> rows = new LinkedHashMap<>();
    private ScrollList tabList, list;
    private int panelX, panelY, panelWidth, panelHeight;

    public BlockNetScreen(Component title, SettingsSession session) {
        super(title);
        this.session = session;
    }

    void refreshRows() {
        rows.values().forEach(SettingRow::refresh);
    }

    void rebuild() {
        tabList.updateEntries(createTabs());
        if (!tabs.containsKey(selected)) {
            select(null);
            return;
        }
        markSelectedTab();
        Map<String, SettingRow<?>> old = Map.copyOf(rows);
        createRows(old);
        list.updateEntries(rows.values());
        refreshRows();
    }

    @Override
    protected void init() {
        panelWidth = Math.min(MAX_WIDTH, width - SCREEN_MARGIN * 2);
        panelHeight = Math.min(MAX_HEIGHT, height - SCREEN_MARGIN * 2);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;

        int top = panelY + HEADER;
        int contentHeight = panelHeight - HEADER - PADDING;
        int tabsWidth = Math.clamp(panelWidth * 3 / 10, 70, 115);
        int listX = panelX + PADDING + tabsWidth;

        tabList = addRenderableWidget(new ScrollList(panelX + PADDING, top, tabsWidth, contentHeight, 1));
        tabList.setEntries(createTabs());
        list = addRenderableWidget(new ScrollList(listX, top, panelX + panelWidth - PADDING - listX, contentHeight, 2));
        select(tabs.containsKey(selected) ? selected : null);
    }

    private List<TabButton> createTabs() {
        Set<SettingCategory> categories = new LinkedHashSet<>();
        session.visibleSettings().values().forEach(setting -> categories.add(setting.category()));
        Map<String, Integer> titles = new HashMap<>();
        for (SettingCategory category : categories) titles.merge(category.title().getString(), 1, Integer::sum);

        tabs.clear();
        List<TabButton> buttons = new ArrayList<>();
        buttons.add(createTab(null, Component.translatable("blocknet.overview"), BlockNetIcons.HOME, null));
        for (SettingCategory category : categories) {
            Component title = category.title();
            Component modName = titles.get(title.getString()) > 1 ? modName(category.id().getNamespace()) : null;
            buttons.add(createTab(category, title, BlockNetVisuals.iconOf(category), modName));
        }
        return buttons;
    }

    private TabButton createTab(@Nullable SettingCategory category, Component title, BlockNetIcon icon, @Nullable Component modName) {
        TabButton button = new TabButton(title, icon, modName, () -> select(category));
        tabs.put(category, button);
        return button;
    }

    private static Component modName(String namespace) {
        return Component.literal(ModList.get().getModContainerById(namespace)
                .map(container -> container.getModInfo().getDisplayName()).orElse(namespace));
    }

    private void select(@Nullable SettingCategory category) {
        selected = category;
        markSelectedTab();
        createRows(Map.of());
        list.setEntries(rows.values());
    }

    private void markSelectedTab() {
        tabs.forEach((category, button) -> button.selected = Objects.equals(category, selected));
    }

    private void createRows(Map<String, SettingRow<?>> existing) {
        rows.clear();
        session.visibleSettings().forEach((key, setting) -> {
            if (selected != null && !selected.equals(setting.category())) return;
            SettingRow<?> row = existing.get(key);
            rows.put(key, row != null ? row : session.createRow(key, setting));
        });
    }

    @Override
    public void tick() {
        if (!session.isValid()) onClose();
    }

    @Override
    public void onClose() {
        setFocused(null);
        super.onClose();
    }

    @Override
    public void setFocused(@Nullable GuiEventListener listener) {
        if (listener != getFocused()) super.setFocused(listener);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        GuiEventListener before = getFocused();
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (before != null) setFocused(null);
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, BACKDROP);
        BlockNetSprites.draw(graphics, BlockNetSprites.PANEL, panelX, panelY, panelWidth, panelHeight);
        graphics.drawString(font, title, panelX + PADDING + 1, panelY + 8, BlockNetSprites.TEXT);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
