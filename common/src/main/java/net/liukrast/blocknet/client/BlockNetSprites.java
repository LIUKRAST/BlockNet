package net.liukrast.blocknet.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.liukrast.blocknet.api.client.BlockNetTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.gui.GuiSpriteScaling;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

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
    public static void drawWithContent(GuiGraphics graphics, String name, int x, int y, int width, int height, Runnable content) {
        draw(graphics, name, x, y, width, height);
        withContentOffset(graphics, name, content);
    }

    /**
     * Draws content moved by the content offset of a sprite of the current theme.
     */
    public static void withContentOffset(GuiGraphics graphics, String name, Runnable content) {
        BlockNetTheme.Offset offset = BlockNetTheme.current().contentOffset(name);
        if (offset.equals(BlockNetTheme.Offset.ZERO)) {
            content.run();
            return;
        }
        graphics.pose().pushPose();
        graphics.pose().translate(offset.x(), offset.y(), 0);
        content.run();
        graphics.pose().popPose();
    }

    /**
     * Draws a sprite of the current theme.
     */
    public static void draw(GuiGraphics graphics, String name, int x, int y, int width, int height) {
        draw(graphics, BlockNetTheme.current().sprite(name), x, y, width, height);
    }

    public static void draw(GuiGraphics graphics, ResourceLocation id, int x, int y, int width, int height) {
        var sprites = Minecraft.getInstance().getGuiSprites();
        TextureAtlasSprite sprite = sprites.getSprite(id);
        if (!(sprites.getSpriteScaling(sprite) instanceof GuiSpriteScaling.NineSlice slice)) {
            graphics.blitSprite(id, x, y, width, height);
            return;
        }
        if (width <= 0 || height <= 0) return;

        var border = slice.border();
        int left = Math.min(border.left(), width / 2), right = Math.min(border.right(), width / 2);
        int top = Math.min(border.top(), height / 2), bottom = Math.min(border.bottom(), height / 2);
        int[] xs = {0, left, width - right, width}, us = {0, left, slice.width() - right, slice.width()};
        int[] ys = {0, top, height - bottom, height}, vs = {0, top, slice.height() - bottom, slice.height()};

        Matrix4f pose = graphics.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                tile(buffer, pose, sprite, slice, x + xs[column], y + ys[row], xs[column + 1] - xs[column], ys[row + 1] - ys[row],
                        us[column], vs[row], us[column + 1] - us[column], vs[row + 1] - vs[row]);
            }
        }
        RenderSystem.setShaderTexture(0, sprite.atlasLocation());
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.enableBlend();
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.disableBlend();
    }

    private static void tile(BufferBuilder buffer, Matrix4f pose, TextureAtlasSprite sprite, GuiSpriteScaling.NineSlice slice,
                             int x, int y, int width, int height, int u, int v, int tileWidth, int tileHeight) {
        if (tileWidth <= 0 || tileHeight <= 0) return;
        for (int dy = 0; dy < height; dy += tileHeight) {
            int h = Math.min(tileHeight, height - dy);
            float v0 = sprite.getV(v / (float) slice.height()), v1 = sprite.getV((v + h) / (float) slice.height());
            for (int dx = 0; dx < width; dx += tileWidth) {
                int w = Math.min(tileWidth, width - dx);
                float u0 = sprite.getU(u / (float) slice.width()), u1 = sprite.getU((u + w) / (float) slice.width());
                int x0 = x + dx, y0 = y + dy;
                buffer.addVertex(pose, x0, y0, 0).setUv(u0, v0);
                buffer.addVertex(pose, x0, y0 + h, 0).setUv(u0, v1);
                buffer.addVertex(pose, x0 + w, y0 + h, 0).setUv(u1, v1);
                buffer.addVertex(pose, x0 + w, y0, 0).setUv(u1, v0);
            }
        }
    }
}
