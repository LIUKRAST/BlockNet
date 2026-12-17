package net.liukrast.blocknet.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.liukrast.blocknet.BlockNetConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.gui.GuiSpriteScaling;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public final class BlockNetSprites {
    public static final ResourceLocation
            PANEL = BlockNetConstants.id("panel"),
            ROW = BlockNetConstants.id("row"),
            ARROW_DOWN = BlockNetConstants.id("arrow_down"),
            ARROW_UP = BlockNetConstants.id("arrow_up"),
            SLIDER_TRACK = BlockNetConstants.id("slider_track"),
            SCROLL_TRACK = BlockNetConstants.id("scroll_track"),
            SCROLL_THUMB = BlockNetConstants.id("scroll_thumb");

    public static final WidgetSprites
            TAB = states("tab"),
            TAB_SELECTED = states("tab_selected"),
            BUTTON = states("button"),
            BUTTON_SELECTED = states("button_selected"),
            SWITCH_ON = states("switch_on"),
            SWITCH_OFF = states("switch_off"),
            SLIDER_KNOB = states("slider_knob"),
            FIELD = states("field");

    public static final int
            TEXT = 0xFFFFFFFF,
            TEXT_SELECTED = 0xFFFFFFFF,
            TEXT_SECONDARY = 0xFFA0A0A0,
            TEXT_DISABLED = 0xFF808080,
            HOLD = 0xFFA03030;

    private BlockNetSprites() {}

    private static WidgetSprites states(String name) {
        return new WidgetSprites(BlockNetConstants.id(name), BlockNetConstants.id(name + "_disabled"), BlockNetConstants.id(name + "_hover"));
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
