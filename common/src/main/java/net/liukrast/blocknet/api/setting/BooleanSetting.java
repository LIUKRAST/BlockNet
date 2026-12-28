package net.liukrast.blocknet.api.setting;

import com.mojang.serialization.Codec;
import net.liukrast.blocknet.BlockNetConstants;

/**
 * A setting shown as a switch.
 */
public class BooleanSetting extends BlockNetSetting<Boolean> {
    public static final SettingType<BooleanSetting> TYPE = new SettingType<>(BlockNetConstants.id("boolean"));

    public BooleanSetting(SettingCategory category, boolean defaultValue) {
        super(category, defaultValue);
    }

    @Override
    public SettingType<?> type() {
        return TYPE;
    }

    @Override
    public Codec<Boolean> codec() {
        return Codec.BOOL;
    }
}
