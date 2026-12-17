package net.liukrast.blocknet.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A block made of more parts, whose settings are in another position.
 */
public interface BlockNetBlock {
    /**
     * Returns the position of the block entity with the settings. Called on both sides.
     *
     * @param level the level
     * @param pos   the position of the clicked part
     * @param state the state of the clicked part
     * @return the position of the block entity
     */
    BlockPos getSettingsPos(LevelReader level, BlockPos pos, BlockState state);
}
