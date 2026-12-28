package net.liukrast.blocknet.api.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.util.GsonHelper;

import java.util.Locale;

/**
 * The areas of the panel of a theme, read from the {@code layout} object of the theme file:
 * <pre>{@code
 * "layout": {
 *   "width": 380,
 *   "min_height": 120,
 *   "max_height": 240,
 *   "header": 22,
 *   "padding": { "left": 8, "top": 0, "right": 8, "bottom": 8 },
 *   "title": { "x": 9, "y": 8, "align": "left", "shadow": true, "plate": { "left": 4, "top": 2, "right": 4, "bottom": 2 } },
 *   "footer": { "height": 0, "margin": 6, "margin_right": 6, "inner_margin": 4, "spacing": 2, "button_y": -1, "overhang": 0,
 *               "button_size": 20, "icon_margin": 2 },
 *   "tabs": { "width_percent": 30, "min_width": 70, "max_width": 115, "gap": 0, "spacing": 1, "height": 20,
 *             "height_with_mod": 26, "icon_x": 3, "text_x": 22, "text_right": 3, "title_y": 4, "mod_y": 14 },
 *   "sections": { "height": 16, "margin_top": 4, "icon_x": 0, "text_x": 18 },
 *   "block": { "size": 0, "x": 0, "y": 0 },
 *   "icons": { "button_size": 20, "icon_margin": 2 }
 * }
 * }</pre>
 * Missing fields come from the parent theme.
 * <p>
 * The panel is {@code width} pixels wide. Its height follows the settings: it is as high as they need, but not less
 * than {@code min_height} and not more than {@code max_height}; when they don't fit, the list scrolls. The height is
 * measured on the overview, the page with the most settings, so the panel doesn't change size between tabs. Both sizes
 * are reduced to fit the window. BlockNet 0.2 called the width {@code max_width}: that name is still read.
 * <p>
 * The panel is split from top to bottom in header, body and footer.
 * The settings are placed in the body, inside the padding. {@code padding} can also be one number for all sides.
 * <p>
 * The footer is shown when its height is above 0 or when the menu has footer buttons: then it is at least 28 pixels high.
 * Its buttons start {@code margin} pixels from the left side and {@code margin_right} pixels from the right side
 * ({@code margin} when not given), {@code spacing} pixels apart, and {@code button_y} pixels
 * from its top ({@code -1} centers them). The area of each group of buttons ends {@code inner_margin} pixels after the last one.
 * Footer buttons are {@code button_size} pixels wide and high, with the icon {@code icon_margin} pixels from their border:
 * the icon is scaled to fit.
 * The sprites {@code panel_footer} and {@code panel_footer_right} go {@code overhang} pixels past the right side of the
 * panel, for a shape that sticks out like an arrow; the buttons don't move.
 * {@code align} is {@code left}, {@code center} or {@code right}; {@code x} is ignored when centered.
 * <p>
 * {@code tabs} places the sidebar: it is {@code width_percent} of the content width, between {@code min_width} and
 * {@code max_width}, followed by {@code gap} pixels before the settings. Tabs are {@code spacing} pixels apart and
 * {@code height} pixels high, or {@code height_with_mod} when the name of the mod is shown below the title.
 * The icon starts {@code icon_x} pixels from the left of the tab and the text {@code text_x} pixels; the text ends
 * {@code text_right} pixels before the right side. On one line the text is centered; with the mod name, the title is
 * {@code title_y} pixels from the top and the mod name {@code mod_y} pixels.
 * The sprite {@code panel_title}, if the theme has it, is drawn behind the title: it is as wide as the text plus the
 * {@code plate} space on each side, so it grows with the title.
 * <p>
 * {@code sections} places the titles that split the settings by tab in the overview, shown when the sidebar is.
 * A title is {@code height} pixels high, plus {@code margin_top} pixels of space above it when it is not the first.
 * The icon of the tab starts {@code icon_x} pixels from the left and the text {@code text_x} pixels.
 * The sprite {@code section}, if the theme has it, is drawn behind the title; otherwise a line follows the text.
 * <p>
 * {@code block} draws the block of the menu outside the panel, like the menus of Create: a square of {@code size} pixels
 * ({@code 16} is the size of an item, {@code 0} hides it) whose left side is {@code x} pixels right of the right side of
 * the panel and whose bottom is {@code y} pixels above the bottom of the panel.
 * <p>
 * {@code icons} sizes the buttons of the rows of icons (enum settings shown with icons): they are {@code button_size}
 * pixels wide and high, with the icon {@code icon_margin} pixels from their border. The arrows are as high as them.
 */
public record BlockNetLayout(int width, int minHeight, int maxHeight, int header, Insets padding, Title title, Footer footer, Tabs tabs,
                             Sections sections, Preview block, Icons icons) {
    public static final BlockNetLayout DEFAULT = new BlockNetLayout(380, 120, 240, 22, new Insets(8, 0, 8, 8),
            new Title(9, 8, Align.LEFT, true, new Insets(4, 2, 4, 2)), new Footer(0, 6, 6, 4, 2, -1, 0, 20, 2),
            new Tabs(30, 70, 115, 0, 1, 20, 26, 3, 22, 3, 4, 14), new Sections(16, 4, 0, 18), Preview.NONE, Icons.DEFAULT);

    /**
     * A panel of fixed size, as in BlockNet 0.2.1.
     *
     * @deprecated use the constructor with {@code minHeight}: here the height is always {@code maxHeight}
     */
    @Deprecated(since = "0.2.2")
    public BlockNetLayout(int maxWidth, int maxHeight, int header, Insets padding, Title title, Footer footer, Tabs tabs,
                          Sections sections, Preview block, Icons icons) {
        this(maxWidth, maxHeight, maxHeight, header, padding, title, footer, tabs, sections, block, icons);
    }

    /**
     * A panel of fixed size without the block drawn outside it, as in BlockNet 0.2.0.
     *
     * @deprecated use the constructor with {@code minHeight}: here the height is always {@code maxHeight}
     */
    @Deprecated(since = "0.2.2")
    public BlockNetLayout(int maxWidth, int maxHeight, int header, Insets padding, Title title, Footer footer, Tabs tabs,
                          Sections sections) {
        this(maxWidth, maxHeight, maxHeight, header, padding, title, footer, tabs, sections, Preview.NONE, Icons.DEFAULT);
    }

    /**
     * Returns the width of the panel.
     *
     * @deprecated renamed to {@link #width()}: the panel is always this wide, when the window has room
     */
    @Deprecated(since = "0.2.2")
    public int maxWidth() {
        return width;
    }

    /**
     * The buttons of the rows of icons: {@code buttonSize} pixels wide and high, with the icon {@code iconMargin} pixels
     * from their border.
     */
    public record Icons(int buttonSize, int iconMargin) {
        public static final Icons DEFAULT = new Icons(20, 2);
    }

    /**
     * The block of the menu drawn outside the panel: a square of {@code size} pixels whose left side is {@code x} pixels
     * right of the panel and whose bottom is {@code y} pixels above the bottom of the panel. A size of 0 hides it.
     */
    public record Preview(int size, int x, int y) {
        public static final Preview NONE = new Preview(0, 0, 0);
    }

    /**
     * Space inside an area.
     */
    public record Insets(int left, int top, int right, int bottom) {}

    public enum Align { LEFT, CENTER, RIGHT }

    /**
     * Where the title is drawn, relative to the top left corner of the panel.
     */
    public record Title(int x, int y, Align align, boolean shadow, Insets plate) {}

    /**
     * The area at the bottom of the panel, with the buttons of the menu.
     */
    public record Footer(int height, int margin, int marginRight, int innerMargin, int spacing, int buttonY, int overhang,
                         int buttonSize, int iconMargin) {
        /**
         * A footer that stays inside the panel, with buttons of the normal size, as in BlockNet 0.2.0.
         */
        public Footer(int height, int margin, int marginRight, int innerMargin, int spacing, int buttonY) {
            this(height, margin, marginRight, innerMargin, spacing, buttonY, 0, 20, 2);
        }
    }

    private static Insets insets(JsonObject json, String key, Insets parent) {
        if (!json.has(key)) return parent;
        JsonElement element = json.get(key);
        if (element.isJsonPrimitive()) {
            int all = element.getAsInt();
            return new Insets(all, all, all, all);
        }
        JsonObject object = GsonHelper.convertToJsonObject(element, key);
        return new Insets(GsonHelper.getAsInt(object, "left", parent.left), GsonHelper.getAsInt(object, "top", parent.top),
                GsonHelper.getAsInt(object, "right", parent.right), GsonHelper.getAsInt(object, "bottom", parent.bottom));
    }

    /**
     * The sidebar with the tabs.
     */
    public record Tabs(int widthPercent, int minWidth, int maxWidth, int gap, int spacing, int height, int heightWithMod,
                       int iconX, int textX, int textRight, int titleY, int modY) {
        /**
         * Returns the width of the sidebar.
         *
         * @param contentWidth the width of the content area
         * @return the width
         */
        public int width(int contentWidth) {
            return Math.clamp(contentWidth * widthPercent / 100, minWidth, Math.max(minWidth, maxWidth));
        }
    }

    /**
     * The titles that split the settings by tab in the overview.
     */
    public record Sections(int height, int marginTop, int iconX, int textX) {}

    /**
     * Reads a layout, using a parent for missing fields.
     *
     * @param json   the {@code layout} object
     * @param parent the layout of the parent theme
     * @return the layout
     */
    public static BlockNetLayout parse(JsonObject json, BlockNetLayout parent) {
        Insets padding = insets(json, "padding", parent.padding);
        Title title = parent.title;
        if (json.has("title")) {
            JsonObject object = GsonHelper.getAsJsonObject(json, "title");
            Align align = title.align;
            if (object.has("align")) {
                String name = GsonHelper.getAsString(object, "align");
                try {
                    align = Align.valueOf(name.toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException e) {
                    throw new JsonParseException("Unknown title align '" + name + "'");
                }
            }
            title = new Title(GsonHelper.getAsInt(object, "x", title.x), GsonHelper.getAsInt(object, "y", title.y), align,
                    GsonHelper.getAsBoolean(object, "shadow", title.shadow), insets(object, "plate", title.plate));
        }
        Footer footer = parent.footer;
        if (json.has("footer")) {
            JsonObject object = GsonHelper.getAsJsonObject(json, "footer");
            int margin = GsonHelper.getAsInt(object, "margin", footer.margin);
            int marginRight = GsonHelper.getAsInt(object, "margin_right", object.has("margin") ? margin : footer.marginRight);
            footer = new Footer(GsonHelper.getAsInt(object, "height", footer.height), margin, marginRight,
                    GsonHelper.getAsInt(object, "inner_margin", footer.innerMargin), GsonHelper.getAsInt(object, "spacing", footer.spacing),
                    GsonHelper.getAsInt(object, "button_y", footer.buttonY), GsonHelper.getAsInt(object, "overhang", footer.overhang),
                    GsonHelper.getAsInt(object, "button_size", footer.buttonSize), GsonHelper.getAsInt(object, "icon_margin", footer.iconMargin));
        }
        Tabs tabs = parent.tabs;
        if (json.has("tabs")) {
            JsonObject object = GsonHelper.getAsJsonObject(json, "tabs");
            tabs = new Tabs(GsonHelper.getAsInt(object, "width_percent", tabs.widthPercent), GsonHelper.getAsInt(object, "min_width", tabs.minWidth),
                    GsonHelper.getAsInt(object, "max_width", tabs.maxWidth), GsonHelper.getAsInt(object, "gap", tabs.gap),
                    GsonHelper.getAsInt(object, "spacing", tabs.spacing), GsonHelper.getAsInt(object, "height", tabs.height),
                    GsonHelper.getAsInt(object, "height_with_mod", tabs.heightWithMod), GsonHelper.getAsInt(object, "icon_x", tabs.iconX),
                    GsonHelper.getAsInt(object, "text_x", tabs.textX), GsonHelper.getAsInt(object, "text_right", tabs.textRight),
                    GsonHelper.getAsInt(object, "title_y", tabs.titleY), GsonHelper.getAsInt(object, "mod_y", tabs.modY));
        }
        Sections sections = parent.sections;
        if (json.has("sections")) {
            JsonObject object = GsonHelper.getAsJsonObject(json, "sections");
            sections = new Sections(GsonHelper.getAsInt(object, "height", sections.height), GsonHelper.getAsInt(object, "margin_top", sections.marginTop),
                    GsonHelper.getAsInt(object, "icon_x", sections.iconX), GsonHelper.getAsInt(object, "text_x", sections.textX));
        }
        Preview block = parent.block;
        if (json.has("block")) {
            JsonObject object = GsonHelper.getAsJsonObject(json, "block");
            block = new Preview(GsonHelper.getAsInt(object, "size", block.size), GsonHelper.getAsInt(object, "x", block.x),
                    GsonHelper.getAsInt(object, "y", block.y));
        }
        Icons icons = parent.icons;
        if (json.has("icons")) {
            JsonObject object = GsonHelper.getAsJsonObject(json, "icons");
            icons = new Icons(GsonHelper.getAsInt(object, "button_size", icons.buttonSize), GsonHelper.getAsInt(object, "icon_margin", icons.iconMargin));
        }
        int width = GsonHelper.getAsInt(json, "width", GsonHelper.getAsInt(json, "max_width", parent.width));
        int maxHeight = GsonHelper.getAsInt(json, "max_height", parent.maxHeight);
        int minHeight = Math.min(GsonHelper.getAsInt(json, "min_height", parent.minHeight), maxHeight);
        return new BlockNetLayout(width, minHeight, maxHeight, GsonHelper.getAsInt(json, "header", parent.header), padding, title, footer, tabs, sections, block, icons);
    }
}
