package net.liukrast.blocknet.api;

import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.liukrast.blocknet.BlockNetConstants;

/**
 * The API lookups of BlockNet. Register providers in your mod initializer, on both sides.
 */
public final class BlockNetLookups {
    private BlockNetLookups() {}

    /**
     * The settings of a part of a block, by the name of the part (the context). Use it to give a block more groups of
     * settings, each opened on its own, or to give settings to a block of another mod:
     * <pre>{@code
     * BlockNetLookups.CONFIGURABLE.registerForBlockEntity((panel, part) -> panel.getSlot(part), MY_PANEL);
     * }</pre>
     * The part with an empty name is the block entity itself: a block entity that implements {@link BlockNetConfigurable}
     * doesn't need to register it. Return the same instance each time, so the screen keeps working while it is open.
     */
    public static final BlockApiLookup<BlockNetConfigurable, String> CONFIGURABLE =
            BlockApiLookup.get(BlockNetConstants.id("configurable"), BlockNetConfigurable.class, String.class);
}
