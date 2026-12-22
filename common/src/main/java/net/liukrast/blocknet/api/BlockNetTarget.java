package net.liukrast.blocknet.api;

import io.netty.buffer.ByteBuf;
import net.liukrast.blocknet.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Where a group of settings is: a block entity, and a part of it when it has more groups, like the gauges of a panel.
 * <p>
 * The part with an empty name is the block entity itself, when it implements {@link BlockNetConfigurable}.
 * The other parts are found with the block capability {@code BlockNetCapabilities.CONFIGURABLE} on NeoForge or the API lookup
 * {@code BlockNetLookups.CONFIGURABLE} on Fabric, which also give settings to block entities of other mods.
 *
 * @param pos  the position of the block entity
 * @param part the name of the part, empty for the block entity itself
 */
public record BlockNetTarget(BlockPos pos, String part) {
    /**
     * The longest name of a part.
     */
    public static final int MAX_PART_LENGTH = 64;

    public static final StreamCodec<ByteBuf, BlockNetTarget> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, BlockNetTarget::pos,
            ByteBufCodecs.stringUtf8(MAX_PART_LENGTH), BlockNetTarget::part,
            BlockNetTarget::new);

    public BlockNetTarget {
        pos = pos.immutable();
        if (part.length() > MAX_PART_LENGTH) throw new IllegalArgumentException("Part name longer than " + MAX_PART_LENGTH + ": " + part);
    }

    /**
     * Returns the settings of a block entity itself.
     *
     * @param pos the position of the block entity
     * @return the target
     */
    public static BlockNetTarget of(BlockPos pos) {
        return new BlockNetTarget(pos, "");
    }

    /**
     * Returns the settings of a part of a block entity.
     *
     * @param pos  the position of the block entity
     * @param part the name of the part
     * @return the target
     */
    public static BlockNetTarget of(BlockPos pos, String part) {
        return new BlockNetTarget(pos, part);
    }

    /**
     * Finds the settings, on either side. Doesn't load chunks.
     *
     * @param level the level
     * @return the settings, or {@code null} if there are none here
     */
    public @Nullable BlockNetConfigurable find(Level level) {
        if (!level.isLoaded(pos)) return null;
        BlockNetConfigurable found = Services.PLATFORM.findConfigurable(level, pos, part);
        if (found != null) return found;
        return part.isEmpty() && level.getBlockEntity(pos) instanceof BlockNetConfigurable configurable ? configurable : null;
    }

    /**
     * Returns the block entity of the target.
     *
     * @param level the level
     * @return the block entity, or {@code null} if there is none
     */
    public @Nullable BlockEntity blockEntity(Level level) {
        return level.isLoaded(pos) ? level.getBlockEntity(pos) : null;
    }
}
