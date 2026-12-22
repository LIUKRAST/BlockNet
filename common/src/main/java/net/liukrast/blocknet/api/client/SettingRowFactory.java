package net.liukrast.blocknet.api.client;

import net.liukrast.blocknet.api.client.row.SettingRow;
import net.liukrast.blocknet.api.setting.BlockNetSetting;

/**
 * Creates the row of a setting.
 *
 * @param <T> the type of the value
 * @param <S> the setting class
 */
@FunctionalInterface
public interface SettingRowFactory<T, S extends BlockNetSetting<T>> {
    /**
     * Creates a row.
     *
     * @param setting the setting
     * @param context the access to its value
     * @return the row
     */
    SettingRow<T> create(S setting, SettingContext<T> context);
}
