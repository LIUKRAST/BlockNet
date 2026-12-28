package net.liukrast.blocknet.api.setting;

import net.minecraft.resources.ResourceLocation;

/**
 * The kind of a setting, used to find its row on the client.
 *
 * @param <S> the setting class
 * @param id  the unique id of the type
 */
public record SettingType<S extends BlockNetSetting<?>>(ResourceLocation id) {}
