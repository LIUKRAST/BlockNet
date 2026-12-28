package net.liukrast.blocknet.api.client.row;

import net.liukrast.blocknet.api.client.SettingContext;

/**
 * A row with a content that opens below the title.
 *
 * @param <T> the type of the value
 */
public abstract class ExpandableRow<T> extends LabeledRow<T> {
    private boolean expanded;

    /**
     * Creates a closed row.
     *
     * @param context the access to the value
     */
    protected ExpandableRow(SettingContext<T> context) {
        super(context);
    }

    /**
     * Checks if the content is open.
     *
     * @return {@code true} if open
     */
    public final boolean isExpanded() {
        return expanded;
    }

    /**
     * Opens or closes the content.
     *
     * @param expanded {@code true} to open it
     */
    public final void setExpanded(boolean expanded) {
        if (this.expanded == expanded) return;
        this.expanded = expanded;
        onExpandedChanged();
        requestLayout();
    }

    /**
     * Adds or removes the widgets of the content.
     */
    protected abstract void onExpandedChanged();

    /**
     * Places the control next to the title.
     *
     * @param x            the left position
     * @param y            the top position
     * @param controlWidth the available width
     */
    protected abstract void layoutHeader(int x, int y, int controlWidth);

    /**
     * Places the content. Called only while it is open.
     *
     * @param x            the left position
     * @param y            the top position
     * @param contentWidth the available width
     * @return the height of the content
     */
    protected abstract int layoutContent(int x, int y, int contentWidth);

    @Override
    protected final int layoutControl(int x, int y, int controlWidth) {
        layoutHeader(x, y, controlWidth);
        if (!expanded) return 0;
        return layoutContent(getX() + PADDING, y + LINE_HEIGHT, getWidth() - PADDING * 2) + PADDING;
    }
}
