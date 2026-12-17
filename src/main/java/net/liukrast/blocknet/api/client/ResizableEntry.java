package net.liukrast.blocknet.api.client;

import org.jetbrains.annotations.Nullable;

/**
 * An element of a {@link ScrollList} that decides its own height.
 */
public interface ResizableEntry {
    /**
     * Places the content.
     *
     * @param width the available width
     * @return the required height
     */
    int layout(int width);

    /**
     * Sets what to call when the height may have changed.
     *
     * @param listener asks for a new layout
     */
    void setLayoutListener(Runnable listener);

    /**
     * Returns the folder of the theme with the sprites of this entry, searched before the main folder of the theme.
     *
     * @return the folder, or {@code null} to use only the main folder
     */
    default @Nullable String spriteFolder() {
        return null;
    }
}
