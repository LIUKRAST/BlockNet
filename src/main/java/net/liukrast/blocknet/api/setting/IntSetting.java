package net.liukrast.blocknet.api.setting;

import com.mojang.serialization.Codec;

/**
 * A whole number shown as a slider.
 */
public class IntSetting extends NumberSetting<Integer> {
    public IntSetting(SettingCategory category, int defaultValue, int min, int max) {
        super(category, defaultValue, min, max, 1);
    }

    @Override
    public Integer fromDouble(double value) {
        return (int) Math.round(value);
    }

    @Override
    public String format(Integer value) {
        return value.toString();
    }

    @Override
    public Codec<Integer> codec() {
        return Codec.INT;
    }
}
