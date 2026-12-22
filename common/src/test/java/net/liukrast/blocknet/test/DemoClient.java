package net.liukrast.blocknet.test;

import net.liukrast.blocknet.api.client.BlockNetIcon;
import net.liukrast.blocknet.api.client.BlockNetIcons;
import net.liukrast.blocknet.api.client.BlockNetVisualsRegistry;
import net.liukrast.blocknet.api.client.menu.BlockNetMenu;
import net.liukrast.blocknet.api.client.menu.MenuContext;
import net.liukrast.blocknet.api.client.menu.MenuFooter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public final class DemoClient {
    static final boolean AUTO_TEST = Boolean.getBoolean("blocknet.autoTest");

    private DemoClient() {}

    public static void registerVisuals(BlockNetVisualsRegistry registry) {
        registry.registerRow(FriendsSetting.TYPE, (setting, context) -> new FriendsRow(context));
        registry.registerRow(KeySetting.TYPE, (setting, context) -> new KeyRow(context));
        registry.registerIcon(DemoBlockEntity.BEHAVIOUR, BlockNetIcon.block(Blocks.PISTON::defaultBlockState));
        registry.registerIcon(DemoBlockEntity.SECURITY, BlockNetIcons.LOCK);
        registry.registerIcon(DemoBlockEntity.OTHER_SECURITY, BlockNetIcon.item(() -> Items.BELL));
        registry.registerIcon(DemoBlockEntity.VISUAL, BlockNetIcons.EYE);
        registry.registerEnumIcons(DemoBlockEntity.Animation.class, value -> switch (value) {
            case NORMAL -> BlockNetIcon.block(Blocks.STONE::defaultBlockState);
            case VANILLA -> BlockNetIcon.block(Blocks.GRASS_BLOCK::defaultBlockState);
            case SLAM -> BlockNetIcon.block(Blocks.ANVIL::defaultBlockState);
        });
        registry.registerMenu(DemoBlocks.BLOCK_ENTITY, (blockEntity, configurable) ->
                configurable == blockEntity && blockEntity.getBlockState().is(DemoBlocks.GAUGE) ? new GaugeMenu() : null);
        registry.registerEnumIcons(DemoBlockEntity.Material.class, value -> BlockNetIcon.item(() -> materialItem(value)));
    }

    /**
     * A menu like the generic gauge of Deployer: buttons in the footer and the block drawn big in a corner.
     */
    private static class GaugeMenu implements BlockNetMenu {
        private MenuContext context;

        @Override
        public void addFooterButtons(MenuFooter footer) {
            footer.add(MenuFooter.Side.LEFT, Component.literal("Connect input"), BlockNetIcon.item(() -> Items.LEAD), () -> {});
            footer.add(MenuFooter.Side.LEFT, Component.literal("Relocate"), BlockNetIcon.item(() -> Items.COMPASS), () -> {});
            footer.add(MenuFooter.Side.RIGHT, Component.literal("Save and close"), BlockNetIcon.item(() -> Items.DYE.pick(net.minecraft.world.item.DyeColor.LIME)), () -> context.close());
            footer.add(MenuFooter.Side.RIGHT, Component.literal("Reset"), BlockNetIcon.item(() -> Items.BARRIER), () -> context.close());
        }

        @Override
        public void init(MenuContext context) {
            this.context = context;
        }

        @Override
        public void renderForeground(GuiGraphicsExtractor graphics, MenuContext context, int mouseX, int mouseY, float partialTick) {
            var block = context.blockEntity().getBlockState().getBlock();
            BlockNetIcon.stack(() -> new ItemStack(block)).render(graphics, new BlockNetIcon.Context(
                    context.panel().right() - 8, context.footer().top() - 56, 64, partialTick, false, false, true));
        }
    }

    private static Item materialItem(DemoBlockEntity.Material material) {
        return switch (material) {
            case IRON -> Items.IRON_INGOT;
            case GOLD -> Items.GOLD_INGOT;
            case COPPER -> Items.COPPER_INGOT;
            case DIAMOND -> Items.DIAMOND;
            case EMERALD -> Items.EMERALD;
            case NETHERITE -> Items.NETHERITE_INGOT;
            case REDSTONE -> Items.REDSTONE;
            case LAPIS -> Items.LAPIS_LAZULI;
            case QUARTZ -> Items.QUARTZ;
            case AMETHYST -> Items.AMETHYST_SHARD;
            case COAL -> Items.COAL;
            case GLOWSTONE -> Items.GLOWSTONE_DUST;
        };
    }
}
