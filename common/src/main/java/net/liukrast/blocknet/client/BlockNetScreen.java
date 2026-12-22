package net.liukrast.blocknet.client;

import net.liukrast.blocknet.api.BlockNetConfigurable;
import net.liukrast.blocknet.api.BlockNetTarget;
import net.liukrast.blocknet.BlockNetConstants;
import net.liukrast.blocknet.api.client.BlockNetIcon;
import net.liukrast.blocknet.api.client.BlockNetIcons;
import net.liukrast.blocknet.api.client.BlockNetLayout;
import net.liukrast.blocknet.api.client.BlockNetTheme;
import net.liukrast.blocknet.api.client.ScrollList;
import net.liukrast.blocknet.api.client.menu.BlockNetMenu;
import net.liukrast.blocknet.api.client.menu.MenuContext;
import net.liukrast.blocknet.api.client.menu.MenuFooter;
import net.liukrast.blocknet.api.client.row.SettingRow;
import net.liukrast.blocknet.api.client.widget.BlockNetIconButton;
import net.liukrast.blocknet.api.setting.SettingCategory;
import net.liukrast.blocknet.platform.Services;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import net.liukrast.blocknet.api.setting.BlockNetSetting;
import java.util.Collection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class BlockNetScreen extends Screen {
    private static final int SCREEN_MARGIN = 10;
    private static final int DEFAULT_FOOTER = 28;

    final SettingsSession session;
    private final @Nullable BlockNetMenu menu;
    private final Context context = new Context();
    private BlockNetTheme theme;
    private @Nullable SettingCategory selected;
    private final Map<SettingCategory, TabButton> tabs = new HashMap<>();
    private final Map<String, SettingRow<?>> rows = new LinkedHashMap<>();
    private final Map<SettingCategory, SectionTitle> sections = new HashMap<>();
    private final List<AbstractWidget> entries = new ArrayList<>();
    private final List<FooterButton> leftButtons = new ArrayList<>(), rightButtons = new ArrayList<>();
    private @Nullable ScrollList tabList;
    private ScrollList list;
    private ScreenRectangle panel, header, body, footer, content;

    public BlockNetScreen(Component title, SettingsSession session, @Nullable BlockNetMenu menu) {
        super(title);
        this.session = session;
        this.menu = menu;
        this.theme = BlockNetTheme.get(session.theme());
    }

    void refreshRows() {
        rows.values().forEach(SettingRow::refresh);
    }

    void rebuild() {
        if (tabList != null) tabList.updateEntries(createTabs());
        if (tabList != null && !tabs.containsKey(selected)) {
            select(null);
            return;
        }
        markSelectedTab();
        Map<String, SettingRow<?>> old = Map.copyOf(rows);
        createRows(old);
        list.updateEntries(entries);
        refreshRows();
    }

    @Override
    protected void init() {
        theme = BlockNetTheme.get(session.theme());
        // The rows are laid out while they are added: they read the layout of the theme
        BlockNetThemes.with(theme, this::initWidgets);
    }

    private void initWidgets() {
        BlockNetLayout layout = theme.layout();
        leftButtons.clear();
        rightButtons.clear();
        if (menu != null) {
            try {
                menu.addFooterButtons(this::addFooterButton);
            } catch (RuntimeException e) {
                BlockNetConstants.LOGGER.error("Menu failed to add its footer buttons", e);
            }
        }

        int panelWidth = Math.min(layout.width(), width - SCREEN_MARGIN * 2);
        int maxHeight = Math.min(layout.maxHeight(), height - SCREEN_MARGIN * 2);
        // Laid out at the highest size first, then made smaller to fit the settings
        placeAreas(layout, panelWidth, maxHeight);

        boolean sidebar = session.hasSidebar();
        BlockNetLayout.Tabs tabLayout = layout.tabs();
        int tabsWidth = sidebar ? Math.min(tabLayout.width(content.width()), content.width()) : 0;
        int listX = content.left() + (sidebar ? Math.min(tabsWidth + tabLayout.gap(), content.width()) : 0);
        tabs.clear();
        sections.clear();
        tabList = null;
        if (sidebar) {
            tabList = addRenderableWidget(new ScrollList(content.left(), content.top(), tabsWidth, content.height(), tabLayout.spacing()));
            tabList.setEntries(createTabs());
        }
        list = addRenderableWidget(new ScrollList(listX, content.top(), content.right() - listX, content.height(), 2));
        SettingCategory wanted = tabs.containsKey(selected) ? selected : null;
        // The overview has all the settings: measured on it, the panel keeps its size when the tab changes
        select(null);
        int contentHeight = Math.max(list.getContentHeight(), tabList != null ? tabList.getContentHeight() : 0);
        int panelHeight = Math.clamp(panel.height() - content.height() + contentHeight, Math.min(layout.minHeight(), maxHeight), maxHeight);
        if (panelHeight != panel.height()) {
            placeAreas(layout, panelWidth, panelHeight);
            if (tabList != null) {
                tabList.setY(content.top());
                tabList.setHeight(content.height());
            }
            list.setY(content.top());
            list.setHeight(content.height());
        }
        if (wanted != null) {
            selected = wanted;
            markSelectedTab();
            createRows(Map.copyOf(rows));
            list.setEntries(entries);
        }
        placeFooterButtons(layout.footer());

        if (menu != null) {
            try {
                menu.init(context);
            } catch (RuntimeException e) {
                BlockNetConstants.LOGGER.error("Menu failed to add its widgets", e);
            }
        }
    }

    /**
     * Places the panel in the middle of the window and splits it in header, body and footer.
     */
    private void placeAreas(BlockNetLayout layout, int panelWidth, int panelHeight) {
        int x = (width - panelWidth) / 2, y = (height - panelHeight) / 2;
        boolean hasButtons = !leftButtons.isEmpty() || !rightButtons.isEmpty();
        int footerHeight = hasButtons ? Math.max(layout.footer().height(), DEFAULT_FOOTER) : layout.footer().height();
        int headerHeight = Math.min(layout.header(), panelHeight);
        footerHeight = Math.min(footerHeight, panelHeight - headerHeight);
        panel = new ScreenRectangle(x, y, panelWidth, panelHeight);
        header = new ScreenRectangle(x, y, panelWidth, headerHeight);
        footer = new ScreenRectangle(x, y + panelHeight - footerHeight, panelWidth, footerHeight);
        body = new ScreenRectangle(x, header.bottom(), panelWidth, footer.top() - header.bottom());
        BlockNetLayout.Insets padding = layout.padding();
        content = new ScreenRectangle(body.left() + padding.left(), body.top() + padding.top(),
                Math.max(0, body.width() - padding.left() - padding.right()), Math.max(0, body.height() - padding.top() - padding.bottom()));
    }

    private BlockNetIconButton addFooterButton(MenuFooter.Side side, Component name, BlockNetIcon icon, Runnable onPress) {
        FooterButton button = new FooterButton(name, icon, onPress);
        (side == MenuFooter.Side.LEFT ? leftButtons : rightButtons).add(button);
        return button;
    }

    private void placeFooterButtons(BlockNetLayout.Footer layout) {
        int size = layout.buttonSize();
        int y = footer.top() + (layout.buttonY() >= 0 ? layout.buttonY() : (footer.height() - size) / 2);
        for (int i = 0; i < leftButtons.size(); i++) {
            place(addRenderableWidget(leftButtons.get(i)), layout, footer.left() + layout.margin() + i * (size + layout.spacing()), y);
        }
        for (int i = 0; i < rightButtons.size(); i++) {
            place(addRenderableWidget(rightButtons.get(i)), layout, footer.right() - layout.marginRight() - size - i * (size + layout.spacing()), y);
        }
    }

    private static void place(FooterButton button, BlockNetLayout.Footer layout, int x, int y) {
        button.setRectangle(layout.buttonSize(), layout.buttonSize(), x, y);
        button.setIconMargin(layout.iconMargin());
    }

    private int footerGroupWidth(int buttons, boolean right) {
        BlockNetLayout.Footer layout = theme.layout().footer();
        return (right ? layout.marginRight() : layout.margin()) + buttons * layout.buttonSize() + (buttons - 1) * layout.spacing() + layout.innerMargin();
    }

    private List<TabButton> createTabs() {
        tabs.clear();
        List<TabButton> buttons = new ArrayList<>();
        buttons.add(createTab(null, Component.translatable("blocknet.overview"), BlockNetIcons.HOME, null));
        modNames(session.visibleSettings().values()).forEach((category, modName) ->
                buttons.add(createTab(category, category.title(), BlockNetVisuals.iconOf(category), modName)));
        return buttons;
    }

    private TabButton createTab(@Nullable SettingCategory category, Component title, BlockNetIcon icon, @Nullable Component modName) {
        TabButton button = new TabButton(theme.layout().tabs(), title, icon, modName, () -> select(category));
        tabs.put(category, button);
        return button;
    }

    private static Component modName(String namespace) {
        return Component.literal(Services.PLATFORM.modName(namespace));
    }

    private void select(@Nullable SettingCategory category) {
        selected = category;
        markSelectedTab();
        createRows(Map.of());
        list.setEntries(entries);
    }

    private void markSelectedTab() {
        tabs.forEach((category, button) -> button.selected = Objects.equals(category, selected));
    }

    private void createRows(Map<String, SettingRow<?>> existing) {
        rows.clear();
        entries.clear();
        Map<String, BlockNetSetting<?>> visible = session.visibleSettings();
        if (selected == null && tabList != null) {
            Map<SettingCategory, Component> modNames = modNames(visible.values());
            for (SettingCategory category : modNames.keySet()) {
                SectionTitle section = sections.computeIfAbsent(category, key -> new SectionTitle(theme.layout().sections(), key.title(),
                        BlockNetVisuals.iconOf(key), modNames.get(key)));
                section.first = entries.isEmpty();
                entries.add(section);
                visible.forEach((key, setting) -> {
                    if (category.equals(setting.category())) addRow(existing, key, setting);
                });
            }
            return;
        }
        visible.forEach((key, setting) -> {
            if (selected == null || selected.equals(setting.category())) addRow(existing, key, setting);
        });
    }

    private void addRow(Map<String, SettingRow<?>> existing, String key, BlockNetSetting<?> setting) {
        SettingRow<?> row = existing.get(key);
        row = row != null ? row : session.createRow(key, setting);
        rows.put(key, row);
        entries.add(row);
    }

    /**
     * Returns the categories in order, each with the name of its mod when another category has the same title.
     */
    private static Map<SettingCategory, @Nullable Component> modNames(Collection<BlockNetSetting<?>> settings) {
        Set<SettingCategory> categories = new LinkedHashSet<>();
        settings.forEach(setting -> categories.add(setting.category()));
        Map<String, Integer> titles = new HashMap<>();
        for (SettingCategory category : categories) titles.merge(category.title().getString(), 1, Integer::sum);
        Map<SettingCategory, @Nullable Component> names = new LinkedHashMap<>();
        for (SettingCategory category : categories) {
            names.put(category, titles.get(category.title().getString()) > 1 ? modName(category.id().getNamespace()) : null);
        }
        return names;
    }

    @Override
    public void tick() {
        if (!session.isValid()) {
            onClose();
            return;
        }
        if (BlockNetTheme.get(session.theme()) != theme) rebuildWidgets();
        if (menu != null) menu.tick(context);
    }

    @Override
    public void onClose() {
        setFocused(null);
        super.onClose();
    }

    @Override
    public void removed() {
        if (menu != null) menu.onClose(context);
        session.closed();
        super.removed();
    }

    @Override
    public void setFocused(@Nullable GuiEventListener listener) {
        if (listener != getFocused()) super.setFocused(listener);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        GuiEventListener before = getFocused();
        boolean handled = super.mouseClicked(event, doubleClick);
        // The click is handled also by a widget that does nothing with it: the old one must lose the focus anyway
        if (before != null && getFocused() == before && !before.isMouseOver(event.x(), event.y())) setFocused(null);
        return handled;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        BlockNetThemes.with(theme, () -> {
            super.extractRenderState(graphics, mouseX, mouseY, partialTick);
            if (menu != null) menu.renderForeground(graphics, context, mouseX, mouseY, partialTick);
        });
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        BlockNetThemes.with(theme, () -> drawBackground(graphics, mouseX, mouseY, partialTick));
        minecraft.gui.hud.extractDeferredSubtitles();
    }

    private void drawBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, theme.backdrop());
        BlockNetSprites.draw(graphics, BlockNetSprites.PANEL, panel.left(), panel.top(), panel.width(), panel.height());
        drawOptional(graphics, "panel_header", header);
        drawOptional(graphics, "panel_body", body);
        int overhang = theme.layout().footer().overhang();
        drawOptional(graphics, "panel_footer", new ScreenRectangle(footer.left(), footer.top(), footer.width() + overhang, footer.height()));
        if (!leftButtons.isEmpty()) {
            drawOptional(graphics, "panel_footer_left", new ScreenRectangle(footer.left(), footer.top(), footerGroupWidth(leftButtons.size(), false), footer.height()));
        }
        if (!rightButtons.isEmpty()) {
            int groupWidth = footerGroupWidth(rightButtons.size(), true);
            drawOptional(graphics, "panel_footer_right", new ScreenRectangle(footer.right() - groupWidth, footer.top(), groupWidth + overhang, footer.height()));
        }
        drawBlock(graphics);
        if (menu == null || menu.showTitle()) drawTitle(graphics);
        if (menu != null) menu.renderBackground(graphics, context, mouseX, mouseY, partialTick);
    }

    /**
     * Draws the block of the menu outside the panel, where the layout of the theme puts it.
     */
    private void drawBlock(GuiGraphicsExtractor graphics) {
        BlockNetLayout.Preview block = theme.layout().block();
        if (block.size() <= 0) return;
        ItemStack stack = new ItemStack(session.blockEntity().getBlockState().getBlock());
        if (stack.isEmpty()) return;
        GuiModels.item(graphics, stack, panel.right() + block.x(), panel.bottom() - block.y() - block.size(), block.size());
    }

    private void drawOptional(GuiGraphicsExtractor graphics, String name, ScreenRectangle area) {
        if (area.width() <= 0 || area.height() <= 0) return;
        Identifier sprite = theme.optionalSprite(name);
        if (sprite != null) BlockNetSprites.draw(graphics, sprite, area.left(), area.top(), area.width(), area.height());
    }

    private void drawTitle(GuiGraphicsExtractor graphics) {
        BlockNetLayout.Title layout = theme.layout().title();
        int titleWidth = font.width(title);
        int x = switch (layout.align()) {
            case LEFT -> panel.left() + layout.x();
            case CENTER -> panel.left() + (panel.width() - titleWidth) / 2;
            case RIGHT -> panel.right() - layout.x() - titleWidth;
        };
        int y = panel.top() + layout.y();
        BlockNetLayout.Insets plate = layout.plate();
        drawOptional(graphics, "panel_title", new ScreenRectangle(x - plate.left(), y - plate.top(),
                titleWidth + plate.left() + plate.right(), font.lineHeight - 1 + plate.top() + plate.bottom()));
        graphics.text(font, title, x, y, theme.title(), layout.shadow());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static class FooterButton extends BlockNetIconButton {
        FooterButton(Component name, BlockNetIcon icon, Runnable onPress) {
            super(name, icon, onPress);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            BlockNetThemes.withFolder("footer", () -> super.extractContents(graphics, mouseX, mouseY, partialTick));
        }
    }

    private class Context implements MenuContext {
        @Override
        public BlockEntity blockEntity() {
            return session.blockEntity();
        }

        @Override
        public BlockNetTarget target() {
            return session.target();
        }

        @Override
        public BlockNetConfigurable configurable() {
            return session.configurable();
        }

        @Override
        public Component title() {
            return BlockNetScreen.this.title;
        }

        @Override
        public BlockNetTheme theme() {
            return theme;
        }

        @Override
        public ScreenRectangle panel() {
            return panel;
        }

        @Override
        public ScreenRectangle header() {
            return header;
        }

        @Override
        public ScreenRectangle body() {
            return body;
        }

        @Override
        public ScreenRectangle footer() {
            return footer;
        }

        @Override
        public ScreenRectangle content() {
            return content;
        }

        @Override
        public <W extends AbstractWidget> W addWidget(W widget) {
            return addRenderableWidget(widget);
        }

        @Override
        public void close() {
            onClose();
        }
    }
}
