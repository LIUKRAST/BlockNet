package net.liukrast.blocknet.test;

import com.mojang.serialization.Codec;
import net.liukrast.blocknet.api.setting.BlockNetSetting;
import net.liukrast.blocknet.api.setting.SettingCategory;
import net.liukrast.blocknet.api.setting.SettingType;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FriendsSetting extends BlockNetSetting<List<String>> {
    public static final SettingType<FriendsSetting> TYPE = new SettingType<>(DemoBlocks.id("friends"));
    public static final int MAX = 8;

    public FriendsSetting(SettingCategory category) {
        super(category, List.of());
    }

    @Override
    public SettingType<?> type() {
        return TYPE;
    }

    @Override
    public Codec<List<String>> codec() {
        return Codec.STRING.listOf();
    }

    @Override
    public @Nullable List<String> sanitize(Player player, List<String> value) {
        return value.size() > MAX ? null : value;
    }
}
