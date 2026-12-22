package net.liukrast.blocknet.client;

import net.liukrast.blocknet.api.client.BlockNetTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;

public final class BlockNetSprites {
    public static final String
            PANEL = "panel",
            ROW = "row",
            ARROW_DOWN = "arrow_down",
            ARROW_UP = "arrow_up",
            ARROW_LEFT = "arrow_left",
            ARROW_RIGHT = "arrow_right",
            SLIDER_TRACK = "slider_track",
            SCROLL_TRACK = "scroll_track",
            SCROLL_THUMB = "scroll_thumb";

    public static final States
            TAB = new States("tab"),
            TAB_SELECTED = new States("tab_selected"),
            BUTTON = new States("button"),
            BUTTON_SELECTED = new States("button_selected"),
            SWITCH_ON = new States("switch_on"),
            SWITCH_OFF = new States("switch_off"),
            SLIDER_KNOB = new States("slider_knob"),
            FIELD = new States("field"),
            SWATCH = new States("swatch"),
            SWATCH_SELECTED = new States("swatch_selected"),
            SWATCH_CUSTOM = new States("swatch_custom"),
            SWATCH_CUSTOM_SELECTED = new States("swatch_custom_selected");

    private BlockNetSprites() {}

    /**
     * The sprite names of a widget: normal, disabled and hovered.
     */
    public record States(String enabled, String disabled, String hovered) {
        States(String name) {
            this(name, name + "_disabled", name + "_hover");
        }

        public String get(boolean active, boolean hovered) {
            return !active ? disabled : hovered ? this.hovered : enabled;
        }
    }

    /**
     * Draws a sprite of the current theme, then its content moved by the content offset of the sprite.
     */
    public static void drawWithContent(GuiGraphicsExtractor graphics, String name, int x, int y, int width, int height, Runnable content) {
        draw(graphics, name, x, y, width, height);
        withContentOffset(graphics, name, content);
    }

    /**
     * Draws content moved by the content offset of a sprite of the current theme.
     */
    public static void withContentOffset(GuiGraphicsExtractor graphics, String name, Runnable content) {
        BlockNetTheme.Offset offset = BlockNetTheme.current().contentOffset(name);
        if (offset.equals(BlockNetTheme.Offset.ZERO)) {
            content.run();
            return;
        }
        graphics.pose().pushMatrix();
        graphics.pose().translate(offset.x(), offset.y());
        content.run();
        graphics.pose().popMatrix();
    }

    /**
     * Draws a sprite of the current theme.
     */
    public static void draw(GuiGraphicsExtractor graphics, String name, int x, int y, int width, int height) {
        draw(graphics, BlockNetTheme.current().sprite(name), x, y, width, height);
    }

    public static void draw(GuiGraphicsExtractor graphics, Identifier id, int x, int y, int width, int height) {
        draw(graphics, id, x, y, width, height, -1);
    }

    /**
     * Draws a sprite multiplied by an ARGB color.
     */
    public static void draw(GuiGraphicsExtractor graphics, Identifier id, int x, int y, int width, int height, int color) {
        if (width > 0 && height > 0) graphics.blitSprite(RenderPipelines.GUI_TEXTURED, id, x, y, width, height, color);
    }

    /**
     * Returns a sprite of the GUI atlas, or the missing one.
     */
    public static TextureAtlasSprite atlasSprite(Identifier id) {
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.GUI).getSprite(id);
    }
}
