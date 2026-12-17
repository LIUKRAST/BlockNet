package net.liukrast.blocknet.api.client;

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
}
