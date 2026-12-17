package net.liukrast.blocknet.api.client;

import net.liukrast.blocknet.api.setting.BlockNetSetting;
import net.liukrast.blocknet.api.setting.SettingCategory;
import net.liukrast.blocknet.api.setting.SettingType;
import net.liukrast.blocknet.client.BlockNetVisuals;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import org.jetbrains.annotations.ApiStatus;

/**
 * Registers rows and tab icons. Fired on the mod bus, only on the client.
 */
public final class RegisterBlockNetVisualsEvent extends Event implements IModBusEvent {
    @ApiStatus.Internal
    public RegisterBlockNetVisualsEvent() {}

    /**
     * Registers the row of a setting type.
     *
     * @param type    the type
     * @param factory creates the row
     * @param <T>     the type of the value
     * @param <S>     the setting class
     */
    public <T, S extends BlockNetSetting<T>> void registerRow(SettingType<S> type, SettingRowFactory<T, S> factory) {
        BlockNetVisuals.registerRow(type, factory);
    }

    /**
     * Registers the icon of a tab.
     *
     * @param category the tab
     * @param icon     the icon
     */
    public void registerIcon(SettingCategory category, BlockNetIcon icon) {
        BlockNetVisuals.registerIcon(category, icon);
    }
}
