package net.liukrast.blocknet.api.client;

import net.liukrast.blocknet.api.client.menu.BlockNetMenu;
import net.liukrast.blocknet.api.setting.BlockNetSetting;
import net.liukrast.blocknet.api.setting.LabeledEnum;
import net.liukrast.blocknet.api.setting.SettingCategory;
import net.liukrast.blocknet.api.setting.SettingType;
import net.liukrast.blocknet.client.BlockNetVisuals;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import org.jetbrains.annotations.ApiStatus;

import java.util.function.Function;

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
     * Registers the menu of a block entity type: footer buttons, extra widgets and custom drawing on its settings screen.
     * It is used for the parts of the block entity too: the factory gets the settings that are opened.
     *
     * @param type    the block entity type
     * @param factory creates a menu each time the screen opens, or returns {@code null} for none
     * @param <T>     the block entity class
     */
    public <T extends BlockEntity> void registerMenu(BlockEntityType<T> type, BlockNetMenu.Factory<? super T> factory) {
        BlockNetVisuals.registerMenu(type, factory);
    }

    /**
     * Shows the enum settings of an enum as a row of icons, one for each value, instead of a menu.
     * The name of each value becomes the tooltip of its icon.
     *
     * @param type  the enum
     * @param icons returns the icon of a value
     * @param <E>   the enum
     */
    public <E extends Enum<E> & LabeledEnum> void registerEnumIcons(Class<E> type, Function<? super E, BlockNetIcon> icons) {
        BlockNetVisuals.registerEnumIcons(type, icons);
    }

    /**
     * Registers the icon of a tab. The icon can draw anything, like a 3D model.
     *
     * @param category the tab
     * @param icon     the icon
     */
    public void registerIcon(SettingCategory category, BlockNetIcon icon) {
        BlockNetVisuals.registerIcon(category, icon);
    }
}
