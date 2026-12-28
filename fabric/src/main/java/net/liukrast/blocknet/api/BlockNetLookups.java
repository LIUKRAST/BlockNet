package net.liukrast.blocknet.api;

import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.liukrast.blocknet.BlockNetConstants;

public final class BlockNetLookups {
    private BlockNetLookups() {}

    public static final BlockApiLookup<BlockNetConfigurable, String> CONFIGURABLE =
            BlockApiLookup.get(BlockNetConstants.id("configurable"), BlockNetConfigurable.class, String.class);
}
