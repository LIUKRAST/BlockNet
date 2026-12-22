package net.liukrast.blocknet.api.setting;

import net.liukrast.blocknet.BlockNetConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * The settings of a block entity, in display order.
 */
public final class BlockNetSettings {
    @ApiStatus.Internal
    public static final int MAX_KEY_LENGTH = 64;
    private static final Pattern KEY = Pattern.compile("[a-z0-9_]{1," + MAX_KEY_LENGTH + "}");

    private final Map<String, BlockNetSetting<?>> settings = new LinkedHashMap<>();

    /**
     * Adds a setting, translated from {@code blocknet.setting.namespace.key}, with the namespace of its category.
     *
     * @param key     the unique key, with lowercase letters, digits and underscores
     * @param setting the setting
     * @param <S>     the setting class
     * @return the same setting
     */
    public <S extends BlockNetSetting<?>> S add(String key, S setting) {
        if (!KEY.matcher(key).matches()) throw new IllegalArgumentException("Invalid setting key '" + key + "'");
        if (settings.putIfAbsent(key, setting) != null) throw new IllegalArgumentException("Duplicate setting key '" + key + "'");
        return setting;
    }

    /**
     * Returns a setting from its key.
     *
     * @param key the key
     * @return the setting, or {@code null} if missing
     */
    public @Nullable BlockNetSetting<?> get(String key) {
        return settings.get(key);
    }

    /**
     * Returns all the settings by key.
     *
     * @return an unmodifiable map
     */
    public Map<String, BlockNetSetting<?>> all() {
        return Collections.unmodifiableMap(settings);
    }

    /**
     * Saves all the values. Call it in {@code saveAdditional} of the block entity.
     *
     * @param output the output to write to
     */
    public void save(ValueOutput output) {
        settings.forEach((key, setting) -> store(output, key, setting));
    }

    /**
     * Saves only some of the values.
     *
     * @param output   the output to write to
     * @param included the settings to save
     */
    public void save(ValueOutput output, Collection<? extends BlockNetSetting<?>> included) {
        settings.forEach((key, setting) -> {
            if (included.contains(setting)) store(output, key, setting);
        });
    }

    /**
     * Loads all the values. Missing ones are left unchanged. Call it in {@code loadAdditional} of the block entity.
     *
     * @param input the input to read from
     */
    public void load(ValueInput input) {
        settings.forEach((key, setting) -> read(input, key, setting));
    }

    private static <T> void store(ValueOutput output, String key, BlockNetSetting<T> setting) {
        output.store(toNbtKey(key), setting.codec(), setting.get());
    }

    private static <T> void read(ValueInput input, String key, BlockNetSetting<T> setting) {
        input.read(toNbtKey(key), setting.codec()).ifPresent(setting::set);
    }

    /**
     * Saves all the values.
     *
     * @param tag        the tag to write to
     * @param registries the registries
     */
    public void save(CompoundTag tag, HolderLookup.Provider registries) {
        settings.forEach((key, setting) -> encodeStored(key, setting, registries).ifPresent(value -> tag.put(toNbtKey(key), value)));
    }

    /**
     * Saves only some of the values. Use it to send to clients what they need to draw the block.
     *
     * @param tag        the tag to write to
     * @param registries the registries
     * @param included   the settings to save
     */
    public void save(CompoundTag tag, HolderLookup.Provider registries, Collection<? extends BlockNetSetting<?>> included) {
        settings.forEach((key, setting) -> {
            if (included.contains(setting)) encodeStored(key, setting, registries).ifPresent(value -> tag.put(toNbtKey(key), value));
        });
    }

    /**
     * Loads all the values. Missing ones are left unchanged.
     *
     * @param tag        the tag to read from
     * @param registries the registries
     */
    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        settings.forEach((key, setting) -> {
            Tag value = tag.get(toNbtKey(key));
            if (value != null) loadOne(key, setting, value, registries);
        });
    }

    @ApiStatus.Internal
    public CompoundTag valuesFor(Player player, HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        settings.forEach((key, setting) -> {
            if (setting.canView(player)) encodeFor(player, key, setting, registries).ifPresent(value -> tag.put(key, value));
        });
        return tag;
    }

    @ApiStatus.Internal
    public boolean applyFromClient(Player player, String key, Tag value, HolderLookup.Provider registries) {
        BlockNetSetting<?> setting = settings.get(key);
        return setting != null && setting.canView(player) && setting.canEdit(player) && applyOne(player, key, setting, value, registries);
    }

    @ApiStatus.Internal
    public static <T> Optional<T> decode(String key, BlockNetSetting<T> setting, Tag value, HolderLookup.Provider registries) {
        return setting.codec().parse(registries.createSerializationContext(NbtOps.INSTANCE), value)
                .resultOrPartial(error -> BlockNetConstants.LOGGER.warn("Can't read setting '{}': {}", key, error));
    }

    private static <T> boolean applyOne(Player player, String key, BlockNetSetting<T> setting, Tag raw, HolderLookup.Provider registries) {
        T value = decode(key, setting, raw, registries).map(decoded -> setting.sanitize(player, decoded)).orElse(null);
        if (value == null || Objects.equals(value, setting.get())) return false;
        setting.set(value);
        return true;
    }

    private static <T> void loadOne(String key, BlockNetSetting<T> setting, Tag value, HolderLookup.Provider registries) {
        decode(key, setting, value, registries).ifPresent(setting::set);
    }

    private static <T> Optional<Tag> encodeStored(String key, BlockNetSetting<T> setting, HolderLookup.Provider registries) {
        return encode(key, setting, setting.get(), registries);
    }

    private static <T> Optional<Tag> encodeFor(Player player, String key, BlockNetSetting<T> setting, HolderLookup.Provider registries) {
        return encode(key, setting, setting.valueFor(player), registries);
    }

    @ApiStatus.Internal
    public static <T> Optional<Tag> encode(String key, BlockNetSetting<T> setting, T value, HolderLookup.Provider registries) {
        return setting.codec().encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), value)
                .resultOrPartial(error -> BlockNetConstants.LOGGER.error("Can't write setting '{}': {}", key, error));
    }

    private static String toNbtKey(String key) {
        StringBuilder result = new StringBuilder();
        for (String word : key.split("_")) {
            if (!word.isEmpty()) result.append(Character.toUpperCase(word.charAt(0))).append(word, 1, word.length());
        }
        return result.toString();
    }
}
