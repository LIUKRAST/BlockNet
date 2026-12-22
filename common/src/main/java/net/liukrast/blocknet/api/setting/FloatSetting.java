package net.liukrast.blocknet.api.setting;

import com.mojang.serialization.Codec;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * A decimal number shown as a slider.
 */
public class FloatSetting extends NumberSetting<Float> {
    private final String format;

    public FloatSetting(SettingCategory category, float defaultValue, float min, float max, float step) {
        super(category, defaultValue, min, max, step);
        int decimals = Math.max(0, new BigDecimal(Float.toString(step)).stripTrailingZeros().scale());
        this.format = "%." + decimals + "f";
    }

    @Override
    public Float fromDouble(double value) {
        return (float) value;
    }

    @Override
    public String format(Float value) {
        return String.format(Locale.ROOT, format, value);
    }

    @Override
    public Codec<Float> codec() {
        return Codec.FLOAT;
    }
}
