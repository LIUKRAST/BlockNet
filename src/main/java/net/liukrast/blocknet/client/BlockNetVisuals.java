package net.liukrast.blocknet.client;

import net.liukrast.blocknet.BlockNetConstants;
import net.liukrast.blocknet.api.client.BlockNetIcon;
import net.liukrast.blocknet.api.client.BlockNetIcons;
import net.liukrast.blocknet.api.client.RegisterBlockNetVisualsEvent;
import net.liukrast.blocknet.api.client.SettingContext;
import net.liukrast.blocknet.api.client.SettingRowFactory;
import net.liukrast.blocknet.api.client.row.ChoiceRow;
import net.liukrast.blocknet.api.client.row.ColorRow;
import net.liukrast.blocknet.api.client.row.SettingRow;
import net.liukrast.blocknet.api.client.row.SliderRow;
import net.liukrast.blocknet.api.client.row.SwitchRow;
import net.liukrast.blocknet.api.setting.BlockNetSetting;
import net.liukrast.blocknet.api.setting.BooleanSetting;
import net.liukrast.blocknet.api.setting.ColorSetting;
import net.liukrast.blocknet.api.setting.EnumSetting;
import net.liukrast.blocknet.api.setting.LabeledEnum;
import net.liukrast.blocknet.api.setting.NumberSetting;
import net.liukrast.blocknet.api.setting.SettingCategory;
import net.liukrast.blocknet.api.setting.SettingType;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModLoader;

import java.util.HashMap;
import java.util.Map;

public final class BlockNetVisuals {
    private static final Map<SettingType<?>, SettingRowFactory<?, ?>> ROWS = new HashMap<>();
    private static final Map<SettingCategory, BlockNetIcon> ICONS = new HashMap<>();

    private BlockNetVisuals() {}

    public static void init() {
        ModLoader.postEvent(new RegisterBlockNetVisualsEvent());
    }

    public static void registerDefaults(RegisterBlockNetVisualsEvent event) {
        event.registerRow(BooleanSetting.TYPE, (setting, context) -> new SwitchRow(context));
        event.registerRow(ColorSetting.TYPE, (setting, context) -> new ColorRow(context));
        registerRow(NumberSetting.TYPE, (SettingRowFactory<?, ?>) BlockNetVisuals.<Integer>sliderFactory());
        registerRow(EnumSetting.TYPE, (SettingRowFactory<?, ?>) BlockNetVisuals.choiceFactory());
    }

    private static <N extends Number> SettingRowFactory<N, NumberSetting<N>> sliderFactory() {
        return SliderRow::new;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static SettingRowFactory<?, ?> choiceFactory() {
        SettingRowFactory factory = (setting, context) ->
                new ChoiceRow<LabeledEnum>(context, ((EnumSetting) setting).values(), LabeledEnum::getLabel);
        return factory;
    }

    public static void registerRow(SettingType<?> type, SettingRowFactory<?, ?> factory) {
        if (ROWS.putIfAbsent(type, factory) != null) throw new IllegalStateException("Setting type " + type.id() + " already has a row");
    }

    public static void registerIcon(SettingCategory category, BlockNetIcon icon) {
        ICONS.put(category, icon);
    }

    static BlockNetIcon iconOf(SettingCategory category) {
        return ICONS.getOrDefault(category, BlockNetIcons.DEFAULT);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static <T> SettingRow<T> createRow(BlockNetSetting<T> setting, SettingContext<T> context) {
        SettingRowFactory factory = ROWS.get(setting.type());
        if (factory != null) {
            try {
                return (SettingRow<T>) factory.create(setting, context);
            } catch (RuntimeException e) {
                BlockNetConstants.LOGGER.error("Can't create the row of setting '{}'", context.key(), e);
            }
        } else BlockNetConstants.LOGGER.error("Setting type {} has no registered row", setting.type().id());
        return new ErrorRow<>(context, Component.translatable("blocknet.no_row", context.key()));
    }
}
