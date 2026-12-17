package net.liukrast.blocknet.api.setting;

import com.mojang.serialization.Codec;
import net.liukrast.blocknet.BlockNetConstants;
import net.minecraft.world.entity.player.Player;

/**
 * An RGB color without alpha, shown as a color picker.
 */
public class ColorSetting extends BlockNetSetting<Integer> {
    public static final SettingType<ColorSetting> TYPE = new SettingType<>(BlockNetConstants.id("color"));

    public ColorSetting(SettingCategory category, int defaultValue) {
        super(category, defaultValue & 0xFFFFFF);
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
