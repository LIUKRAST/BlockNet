package net.liukrast.blocknet.api.client;

import net.liukrast.blocknet.client.BlockNetThemes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * The look of a settings screen: its sprites and its text colors.
 * <p>
 * Themes are loaded from resource packs. The theme {@code namespace:path} is described by
 * {@code assets/<namespace>/blocknet_themes/<path>.json}:
 * <pre>{@code
 * {
 *   "parent": "blocknet:default",
 *   "colors": {
 *     "text": "#FFFFFF",
 *     "text_selected": "#FFFFFF",
 *     "text_secondary": "#A0A0A0",
 *     "text_disabled": "#808080",
 *     "hold": "#A03030",
 *     "backdrop": "#60000000",
 *     "title": "#FFFFFF"
 *   },
 *   "layout": { ... },
 *   "sprites": {
 *     "button_selected": { "content": { "x": 0, "y": -1 } },
 *     "color/swatch": { "content": { "y": -1 } }
 *   }
 * }
 * }</pre>
 * Every field is optional: missing values come from the parent, which is {@code blocknet:default} when not given.
 * The {@code layout} object places the areas of the panel: see {@link BlockNetLayout}.
 * The {@code sprites} object has settings for the sprites of this theme, by name (with the folder, if any):
 * {@code content} moves what is drawn on the sprite (text, icon, item, arrow), for example up for a button that looks raised.
 * These settings belong to the theme that has the texture: a child theme with its own texture doesn't get them.
 * Colors are {@code #RRGGBB} or {@code #AARRGGBB}.
 * <p>
 * Its sprites are in {@code assets/<namespace>/textures/gui/sprites/blocknet_themes/<path>/}, with the names of the sprites
 * of {@code blocknet:default}. A sprite the theme doesn't have is taken from the parent.
 * Each setting type can have its own sprites in a subfolder, like {@code color/row.png} or {@code enum/button.png}:
 * see {@link #sprite(String)}.
 * <p>
 * The panel is drawn in layers, from the back: {@code panel} on the whole panel, then {@code panel_header},
 * {@code panel_body} and {@code panel_footer} on their areas, then {@code panel_footer_left} and {@code panel_footer_right}
 * behind the groups of footer buttons, then {@code panel_title} behind the title. Only {@code panel} is required: the others are drawn only if a theme in the chain has them.
 * Buttons in the footer search their sprites in the {@code footer/} folder first.
 * <p>
 * A block entity chooses its theme with {@link net.liukrast.blocknet.api.BlockNetConfigurable#getTheme()}.
 */
public final class BlockNetTheme {
    private final ResourceLocation id;
    private final @Nullable BlockNetTheme parent;
    private final BlockNetLayout layout;
    private final Map<String, Offset> offsets;
    private final int text, textSelected, textSecondary, textDisabled, hold, backdrop, title;

    @ApiStatus.Internal
    public BlockNetTheme(ResourceLocation id, @Nullable BlockNetTheme parent, BlockNetLayout layout, Map<String, Offset> offsets,
                         int text, int textSelected, int textSecondary, int textDisabled, int hold, int backdrop, int title) {
        this.id = id;
        this.parent = parent;
        this.layout = layout;
        this.offsets = Map.copyOf(offsets);
        this.title = title;
        this.text = text;
        this.textSelected = textSelected;
        this.textSecondary = textSecondary;
        this.textDisabled = textDisabled;
        this.hold = hold;
        this.backdrop = backdrop;
    }

    /**
     * Returns the theme of the screen being drawn, or the default theme outside of a settings screen.
     *
     * @return the theme
     */
    public static BlockNetTheme current() {
        return BlockNetThemes.current();
    }

    /**
     * Returns a loaded theme.
     *
     * @param id the id of the theme
     * @return the theme, or the default theme if there is none with this id
     */
    public static BlockNetTheme get(ResourceLocation id) {
        return BlockNetThemes.get(id);
    }

    public ResourceLocation id() {
        return id;
    }

    public @Nullable BlockNetTheme parent() {
        return parent;
    }

    /**
     * Returns the sprite with this name, from this theme or from the first parent that has it.
     * Inside a setting row, each theme is first searched in the folder of the setting type, then in its main folder:
     * {@code <type path>/} for BlockNet types (like {@code color/}), {@code <type namespace>/<type path>/} for others.
     *
     * @param name the name of the sprite, like {@code panel} or {@code button_hover}
     * @return the id of the sprite in the GUI atlas
     */
    public ResourceLocation sprite(String name) {
        return resolve(name).sprite;
    }

    /**
     * Returns how much to move what is drawn on a sprite, from the theme that has the sprite.
     *
     * @param name the name of the sprite, searched like {@link #sprite(String)}
     * @return the offset, zero if not set
     */
    public Offset contentOffset(String name) {
        return resolve(name).offset;
    }

    private Resolved resolve(String name) {
        String folder = BlockNetThemes.folder();
        for (BlockNetTheme theme = this; ; theme = theme.parent) {
            if (folder != null) {
                String key = folder + "/" + name;
                ResourceLocation own = theme.location(key);
                if (exists(own)) return new Resolved(own, theme.offsets.getOrDefault(key, Offset.ZERO));
            }
            ResourceLocation shared = theme.location(name);
            if (theme.parent == null || exists(shared)) return new Resolved(shared, theme.offsets.getOrDefault(name, Offset.ZERO));
        }
    }

    private record Resolved(ResourceLocation sprite, Offset offset) {}

    /**
     * A move in pixels.
     */
    public record Offset(int x, int y) {
        public static final Offset ZERO = new Offset(0, 0);
    }

    /**
     * Returns the sprite with this name like {@link #sprite(String)}, but only if a theme of the chain has it.
     *
     * @param name the name of the sprite
     * @return the id of the sprite, or {@code null} if no theme has it
     */
    public @Nullable ResourceLocation optionalSprite(String name) {
        ResourceLocation sprite = sprite(name);
        return exists(sprite) ? sprite : null;
    }

    /**
     * Returns the areas of the panel.
     *
     * @return the layout
     */
    public BlockNetLayout layout() {
        return layout;
    }

    /** The color of the title of the panel. */
    public int title() {
        return title;
    }

    private ResourceLocation location(String name) {
        return id.withPath(path -> "blocknet_themes/" + path + "/" + name);
    }

    private static boolean exists(ResourceLocation sprite) {
        return !Minecraft.getInstance().getGuiSprites().getSprite(sprite).contents().name().equals(MissingTextureAtlasSprite.getLocation());
    }

    /** The color of normal text. */
    public int text() {
        return text;
    }

    /** The color of the text of selected tabs and buttons. */
    public int textSelected() {
        return textSelected;
    }

    /** The color of less important text, like the mod name under a tab. */
    public int textSecondary() {
        return textSecondary;
    }

    /** The color of text that can't be changed. */
    public int textDisabled() {
        return textDisabled;
    }

    /** The color of the progress of hold buttons. */
    public int hold() {
        return hold;
    }

    /** The color drawn over the world behind the panel. */
    public int backdrop() {
        return backdrop;
    }
}
