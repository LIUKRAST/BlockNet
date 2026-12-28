package net.liukrast.blocknet.api.client;

import net.liukrast.blocknet.BlockNetConstants;
import net.minecraft.resources.ResourceLocation;

/**
 * The icons included in BlockNet.
 */
public final class BlockNetIcons {
    private static final ResourceLocation SHEET = BlockNetConstants.id("textures/gui/icons.png");
    private static final int SHEET_SIZE = 64;

    public static final BlockNetIcon
            HOME = icon(0, 0),
            WRENCH = icon(1, 0),
            LOCK = icon(2, 0),
            EYE = icon(3, 0),
            DEFAULT = icon(0, 1);

    private BlockNetIcons() {}

    private static BlockNetIcon icon(int column, int row) {
        return BlockNetIcon.sheet(SHEET, SHEET_SIZE, column, row);
    }
}
