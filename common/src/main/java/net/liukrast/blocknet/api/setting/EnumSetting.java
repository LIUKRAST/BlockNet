package net.liukrast.blocknet.api.setting;

import com.mojang.serialization.Codec;
import net.liukrast.blocknet.BlockNetConstants;
import net.minecraft.util.StringRepresentable;

import java.util.List;

/**
 * A choice between the values of an enum.
 *
 * @param <E> the enum
 */
public class EnumSetting<E extends Enum<E> & LabeledEnum> extends BlockNetSetting<E> {
    public static final SettingType<EnumSetting<?>> TYPE = new SettingType<>(BlockNetConstants.id("enum"));

    private final List<E> values;
    private final Codec<E> codec;

    public EnumSetting(SettingCategory category, E defaultValue) {
        super(category, defaultValue);
        Class<E> type = defaultValue.getDeclaringClass();
        this.values = List.of(type.getEnumConstants());
        this.codec = StringRepresentable.fromEnum(type::getEnumConstants);
    }

    public List<E> values() {
        return values;
    }

    @Override
    public SettingType<?> type() {
        return TYPE;
    }

    @Override
    public Codec<E> codec() {
        return codec;
    }
}
