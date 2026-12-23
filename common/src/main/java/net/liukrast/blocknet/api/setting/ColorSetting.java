package net.liukrast.blocknet.api.setting;

import com.mojang.serialization.Codec;
import net.liukrast.blocknet.BlockNetConstants;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;

import java.util.Arrays;
import java.util.List;

/**
 * An RGB color without alpha, shown as a set of preset colors and a button to choose any other color.
 */
public class ColorSetting extends BlockNetSetting<Integer> {
    public static final SettingType<ColorSetting> TYPE = new SettingType<>(BlockNetConstants.id("color"));

    /**
     * The colors of the 16 dyes, the presets used when none are given.
     */
    public static final List<Integer> DYE_COLORS = Arrays.stream(DyeColor.values())
            .map(dye -> CommonColors.TEXTURE_TINT_COLORS.pick(dye) & 0xFFFFFF).toList();

    private final List<Integer> presets;

    /**
     * Creates a setting with the dye colors as presets.
     *
     * @param category     the tab
     * @param defaultValue the RGB color
     */
    public ColorSetting(SettingCategory category, int defaultValue) {
        this(category, defaultValue, DYE_COLORS);
    }

    /**
     * Creates a setting.
     *
     * @param category     the tab
     * @param defaultValue the RGB color
     * @param presets      the RGB colors shown as buttons, in order; can be empty
     */
    public ColorSetting(SettingCategory category, int defaultValue, List<Integer> presets) {
        super(category, defaultValue & 0xFFFFFF);
        this.presets = presets.stream().map(color -> color & 0xFFFFFF).toList();
    }

    /**
     * Returns the colors shown as buttons.
     *
     * @return the RGB colors
     */
    public List<Integer> presets() {
        return presets;
    }

    @Override
    public SettingType<?> type() {
        return TYPE;
    }

    @Override
    public Codec<Integer> codec() {
        return Codec.INT;
    }

    @Override
    public Integer sanitize(Player player, Integer value) {
        return value & 0xFFFFFF;
    }
}
