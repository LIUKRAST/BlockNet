package net.liukrast.blocknet.client;

import net.liukrast.blocknet.BlockNetConstants;
import net.liukrast.blocknet.api.client.BlockNetIcon;
import net.liukrast.blocknet.api.client.BlockNetIcons;
import net.liukrast.blocknet.api.client.BlockNetVisualsRegistry;
import net.liukrast.blocknet.api.client.SettingContext;
import net.liukrast.blocknet.api.client.SettingRowFactory;
import net.liukrast.blocknet.api.client.row.ChoiceRow;
import net.liukrast.blocknet.api.client.row.ColorRow;
import net.liukrast.blocknet.api.client.row.IconChoiceRow;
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
import net.liukrast.blocknet.api.BlockNetConfigurable;
import net.liukrast.blocknet.api.client.menu.BlockNetMenu;
import net.liukrast.blocknet.platform.ClientServices;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class BlockNetVisuals {
    private static final Map<SettingType<?>, SettingRowFactory<?, ?>> ROWS = new HashMap<>();
    private static final Map<SettingCategory, BlockNetIcon> ICONS = new HashMap<>();
    private static final Map<Class<?>, Function<?, BlockNetIcon>> ENUM_ICONS = new HashMap<>();
    private static final Map<BlockEntityType<?>, BlockNetMenu.Factory<?>> MENUS = new HashMap<>();

    private BlockNetVisuals() {}

    public static void init() {
        BlockNetVisualsRegistry registry = new BlockNetVisualsRegistry() {};
        registerDefaults(registry);
        ClientServices.PLATFORM.registerVisuals(registry);
    }

    private static void registerDefaults(BlockNetVisualsRegistry registry) {
        registry.registerRow(BooleanSetting.TYPE, (setting, context) -> new SwitchRow(context));
        registry.registerRow(ColorSetting.TYPE, (setting, context) -> new ColorRow(context, setting.presets()));
        registerRow(NumberSetting.TYPE, (SettingRowFactory<?, ?>) BlockNetVisuals.<Integer>sliderFactory());
        registerRow(EnumSetting.TYPE, (SettingRowFactory<?, ?>) BlockNetVisuals.choiceFactory());
    }

    private static <N extends Number> SettingRowFactory<N, NumberSetting<N>> sliderFactory() {
        return SliderRow::new;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static SettingRowFactory<?, ?> choiceFactory() {
        SettingRowFactory factory = (setting, context) -> {
            List<LabeledEnum> values = ((EnumSetting) setting).values();
            Function<LabeledEnum, BlockNetIcon> icons = (Function) ENUM_ICONS.get(((Enum<?>) values.getFirst()).getDeclaringClass());
            return icons != null
                    ? new IconChoiceRow<LabeledEnum>(context, values, LabeledEnum::getLabel, icons)
                    : new ChoiceRow<LabeledEnum>(context, values, LabeledEnum::getLabel);
        };
        return factory;
    }

    public static void registerRow(SettingType<?> type, SettingRowFactory<?, ?> factory) {
        if (ROWS.putIfAbsent(type, factory) != null) throw new IllegalStateException("Setting type " + type.id() + " already has a row");
    }

    public static <E extends Enum<E> & LabeledEnum> void registerEnumIcons(Class<E> type, Function<? super E, BlockNetIcon> icons) {
        ENUM_ICONS.put(type, icons);
    }

    public static <T extends BlockEntity> void registerMenu(BlockEntityType<T> type, BlockNetMenu.Factory<? super T> factory) {
        if (MENUS.putIfAbsent(type, factory) != null) throw new IllegalStateException("Block entity type " + type + " already has a menu");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static @Nullable BlockNetMenu createMenu(BlockEntity blockEntity, BlockNetConfigurable configurable) {
        BlockNetMenu.Factory factory = MENUS.get(blockEntity.getType());
        if (factory == null) return null;
        try {
            return factory.create(blockEntity, configurable);
        } catch (RuntimeException e) {
            BlockNetConstants.LOGGER.error("Can't create the menu of {}", blockEntity.getType(), e);
            return null;
        }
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
