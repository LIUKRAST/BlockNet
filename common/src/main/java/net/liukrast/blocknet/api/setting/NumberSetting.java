package net.liukrast.blocknet.api.setting;

import net.liukrast.blocknet.BlockNetConstants;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * A number inside a range, shown as a slider.
 *
 * @param <N> the type of the number
 */
public abstract class NumberSetting<N extends Number> extends BlockNetSetting<N> {
    public static final SettingType<NumberSetting<?>> TYPE = new SettingType<>(BlockNetConstants.id("number"));

    private final double min, max, step;

    protected NumberSetting(SettingCategory category, N defaultValue, double min, double max, double step) {
        super(category, defaultValue);
        if (!(min < max) || !(step > 0)) throw new IllegalArgumentException("Invalid range: " + min + " to " + max + ", step " + step);
        this.min = min;
        this.max = max;
        this.step = step;
    }

    /**
     * Converts a number already inside the range.
     *
     * @param value the number
     * @return the converted number
     */
    public abstract N fromDouble(double value);

    /**
     * Formats a value for the screen.
     *
     * @param value the value
     * @return the text
     */
    public abstract String format(N value);

    public final double min() {
        return min;
    }

    public final double max() {
        return max;
    }

    public final double step() {
        return step;
    }

    /**
     * Moves a number to the closest valid step.
     *
     * @param value the number
     * @return the closest valid value
     */
    public final N snap(double value) {
        return fromDouble(Math.clamp(min + Math.round((value - min) / step) * step, min, max));
    }

    @Override
    public SettingType<?> type() {
        return TYPE;
    }

    @Override
    public @Nullable N sanitize(Player player, N value) {
        return Double.isFinite(value.doubleValue()) ? snap(value.doubleValue()) : null;
    }
}
