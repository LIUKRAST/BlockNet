package net.liukrast.blocknet.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;

/**
 * Draws items and blocks of any size. The GUI draws the models of the items on a texture first, one for each identity, in
 * cells of 16 GUI pixels: bigger models are marked as oversized, which gives them a texture of their size.
 */
public final class GuiModels {
    private static final int CELL = 16;
    private static final long SEED = 42;
    private static final BlockDisplayContext BLOCK_CONTEXT = BlockDisplayContext.create();

    private GuiModels() {}

    /**
     * Draws a model centered on the origin, where 1 is the side of the drawn square.
     */
    @FunctionalInterface
    private interface Model {
        void submit(PoseStack pose, SubmitNodeCollector collector, int light, int overlay, int outline);
    }

    public static void item(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int size) {
        if (stack.isEmpty() || size <= 0) return;
        if (size <= CELL) {
            if (size == CELL) {
                graphics.fakeItem(stack, x, y);
                return;
            }
            var pose = graphics.pose();
            pose.pushMatrix();
            pose.translate(x, y);
            pose.scale(size / (float) CELL, size / (float) CELL);
            graphics.fakeItem(stack, 0, 0);
            pose.popMatrix();
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        TrackingItemStackRenderState item = new TrackingItemStackRenderState();
        minecraft.getItemModelResolver().updateForTopItem(item, stack, ItemDisplayContext.GUI, minecraft.level, null, 0);
        if (item.isEmpty()) return;
        TrackingItemStackRenderState state = new TrackingItemStackRenderState();
        state.appendModelIdentityElement(item.getModelIdentity());
        if (item.isAnimated()) state.setAnimated();
        draw(graphics, state, item::submit, item.usesBlockLight(), x, y, size);
    }

    /**
     * Draws a block in 3D.
     *
     * @param spinning {@code true} to turn it around
     */
    public static void block(GuiGraphicsExtractor graphics, BlockState block, int x, int y, int size, boolean spinning) {
        if (size <= 0) return;
        BlockModelRenderState model = new BlockModelRenderState();
        Minecraft.getInstance().getModelManager().getBlockModelSet().get(block).update(model, block, BLOCK_CONTEXT, SEED);
        if (model.isEmpty()) return;
        float spin = spinning ? (Util.getMillis() % 3600) / 10f : 0;
        TrackingItemStackRenderState state = new TrackingItemStackRenderState();
        state.appendModelIdentityElement(block);
        state.appendModelIdentityElement(spinning);
        // Drawn again on each frame, always in the same place of the texture
        if (spinning) state.setAnimated();
        draw(graphics, state, (pose, collector, light, overlay, outline) -> {
            pose.pushPose();
            pose.scale(10f / CELL, 10f / CELL, 10f / CELL);
            pose.rotateDegrees(Axis.XP, 30);
            pose.rotateDegrees(Axis.YP, 225 + spin);
            pose.translate(-0.5f, -0.5f, -0.5f);
            model.submit(pose, collector, light, overlay, outline);
            pose.popPose();
        }, true, x, y, size);
    }

    private static void draw(GuiGraphicsExtractor graphics, TrackingItemStackRenderState state, Model model, boolean blockLight,
                             int x, int y, int size) {
        boolean oversized = size > CELL;
        float modelScale = oversized ? size / (float) CELL : 1;
        state.appendModelIdentityElement(GuiModels.class);
        state.appendModelIdentityElement(modelScale);
        state.setOversizedInGui(oversized);
        ItemStackRenderState.LayerRenderState layer = state.newLayer();
        layer.setUsesBlockLight(blockLight);
        layer.setupSpecialModel(new Renderer(model, modelScale), null);
        // The layers are moved by half a block
        float min = 0.5f - modelScale / 2, max = 0.5f + modelScale / 2;
        Vector3fc[] extents = {new Vector3f(min, min, min), new Vector3f(max, max, max)};
        layer.setExtents(() -> extents);

        Matrix3x2f pose = new Matrix3x2f(graphics.pose()).translate(x, y);
        if (oversized) pose.translate((size - CELL) / 2f, (size - CELL) / 2f);
        else pose.scale(size / (float) CELL, size / (float) CELL);
        var scissor = graphics.textRenderer().defaultParameters().scissor();
        Minecraft.getInstance().gameRenderer.gameRenderState().guiRenderState.addItem(new GuiItemRenderState(pose, state, 0, 0, scissor));
    }

    private record Renderer(Model model, float scale) implements SpecialModelRenderer<Void> {
        @Override
        public void submit(@Nullable Void argument, PoseStack pose, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
            pose.pushPose();
            pose.translate(0.5f, 0.5f, 0.5f);
            pose.scale(scale, scale, scale);
            model.submit(pose, collector, light, overlay, outline);
            pose.popPose();
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {}

        @Override
        public @Nullable Void extractArgument(ItemStack stack) {
            return null;
        }
    }
}
