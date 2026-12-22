package net.liukrast.blocknet.test;

import com.mojang.serialization.Codec;
import net.liukrast.blocknet.api.setting.BlockNetSetting;
import net.liukrast.blocknet.api.setting.SettingCategory;
import net.liukrast.blocknet.api.setting.SettingType;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public class KeySetting extends BlockNetSetting<String> {
    public static final SettingType<KeySetting> TYPE = new SettingType<>(DemoBlocks.id("key"));
    public static final String NONE = "";
    public static final String HIDDEN = "hidden";

    public KeySetting(SettingCategory category, String defaultValue) {
        super(category, defaultValue);
    }

    @Override
    public SettingType<?> type() {
        return TYPE;
    }

    @Override
    public Codec<String> codec() {
        return Codec.STRING;
    }

    @Override
    public String valueFor(Player player) {
        return get().isEmpty() ? NONE : HIDDEN;
    }

    @Override
    public @Nullable String sanitize(Player player, String value) {
        return value.isEmpty() ? NONE : null;
    }
}
