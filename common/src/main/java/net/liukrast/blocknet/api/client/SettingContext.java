package net.liukrast.blocknet.api.client;

import net.liukrast.blocknet.api.setting.SettingType;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * The access of a row to the value it edits.
 *
 * @param <T> the type of the value
 */
public interface SettingContext<T> {
    /**
     * Returns the key of the setting.
     *
     * @return the key
     */
    String key();

    /**
     * Returns the type of the setting, used to find its sprites.
     *
     * @return the type, or {@code null} if unknown
     */
    default @Nullable SettingType<?> type() {
        return null;
    }

    /**
     * Returns the translated title.
     *
     * @return the title
     */
    Component title();

    /**
     * Returns the tooltip of the title.
     *
     * @return the tooltip, or {@code null} if there is none
     */
    default @Nullable Component description() {
        return null;
    }

    /**
     * Returns the value to show.
     *
     * @return the value
     */
    T value();

    /**
     * Shows and saves a new value.
     *
     * @param value the new value
     */
    void setValue(T value);

    /**
     * Checks if the player can change the value.
     *
     * @return {@code true} if changes are allowed
     */
    boolean editable();

    /**
     * Returns the value of another setting of the same block.
     *
     * @param key the key of the other setting
     * @return the value, or {@code null} if missing or hidden from the player
     */
    default @Nullable Object valueOf(String key) {
        return null;
    }
}
