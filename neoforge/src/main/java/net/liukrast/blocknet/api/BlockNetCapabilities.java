package net.liukrast.blocknet.api;

import net.liukrast.blocknet.BlockNetConstants;
import net.neoforged.neoforge.capabilities.BlockCapability;

/**
 * The capabilities of BlockNet. Register them in {@code RegisterCapabilitiesEvent}, on both sides.
 */
public final class BlockNetCapabilities {
    private BlockNetCapabilities() {}

    /**
     * The settings of a part of a block, by the name of the part (the context). Use it to give a block more groups of
     * settings, each opened on its own, or to give settings to a block of another mod:
     * <pre>{@code
     * event.registerBlockEntity(BlockNetCapabilities.CONFIGURABLE, MY_PANEL.get(), (panel, part) -> panel.getSlot(part));
     * }</pre>
     * The part with an empty name is the block entity itself: a block entity that implements {@link BlockNetConfigurable}
     * doesn't need to register it. Return the same instance each time, so the screen keeps working while it is open.
     */
    public static final BlockCapability<BlockNetConfigurable, String> CONFIGURABLE =
            BlockCapability.create(BlockNetConstants.id("configurable"), BlockNetConfigurable.class, String.class);
}
