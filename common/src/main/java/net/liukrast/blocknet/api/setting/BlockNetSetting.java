package net.liukrast.blocknet.api.setting;

import com.mojang.serialization.Codec;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * A value that players can change. Loaded on both sides, so it must not use client classes.
 *
 * @param <T> the type of the value
 */
public abstract class BlockNetSetting<T> {
    private final SettingCategory category;
    private Supplier<T> getter;
    private Consumer<T> setter;
    private T value;

    /**
     * Creates a setting.
     *
     * @param category     the tab that shows it
     * @param defaultValue the initial value
     */
    protected BlockNetSetting(SettingCategory category, T defaultValue) {
        this.category = Objects.requireNonNull(category);
        this.value = Objects.requireNonNull(defaultValue);
        this.getter = () -> this.value;
        this.setter = newValue -> this.value = newValue;
    }

    /**
     * Returns the type, used to find the row of this setting.
     *
     * @return the type
     */
    public abstract SettingType<?> type();

    /**
     * Returns the codec used to save and send the value.
     *
     * @return the codec
     */
    public abstract Codec<T> codec();

    /**
     * Stores the value outside of this setting.
     *
     * @param getter reads the value
     * @param setter writes the value
     */
    public final void bind(Supplier<T> getter, Consumer<T> setter) {
        this.getter = Objects.requireNonNull(getter);
        this.setter = Objects.requireNonNull(setter);
    }

    /**
     * Returns the current value.
     *
     * @return the value
     */
    public final T get() {
        return getter.get();
    }

    /**
     * Changes the value.
     *
     * @param value the new value
     */
    public final void set(T value) {
        setter.accept(value);
    }

    /**
     * Returns the tab that shows this setting.
     *
     * @return the category
     */
    public final SettingCategory category() {
        return category;
    }

    /**
     * Checks if a player can see this setting. If not, its value is never sent to that player and it can't be changed.
     * Called only on the server.
     *
     * @param player the player
     * @return {@code true} if the setting is visible
     */
    public boolean canView(Player player) {
        return true;
    }

    /**
     * Returns the value sent to a player. Override it to hide a part of the real one. Called only on the server.
     *
     * @param player the player
     * @return the value to send
     */
    public T valueFor(Player player) {
        return get();
    }

    /**
     * Checks if a player can change this setting. Called only on the server.
     *
     * @param player the player
     * @return {@code true} if changes are allowed
     */
    public boolean canEdit(Player player) {
        return true;
    }

    /**
     * Checks a value sent by a client, before it is stored on the server.
     *
     * @param player the player who sent it
     * @param value  the requested value
     * @return the value to store, or {@code null} to refuse it
     */
    public @Nullable T sanitize(Player player, T value) {
        return value;
    }
}
