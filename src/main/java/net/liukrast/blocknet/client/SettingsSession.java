package net.liukrast.blocknet.client;

import net.liukrast.blocknet.api.BlockNetConfigurable;
import net.liukrast.blocknet.api.client.SettingContext;
import net.liukrast.blocknet.api.client.row.SettingRow;
import net.liukrast.blocknet.api.setting.BlockNetSetting;
import net.liukrast.blocknet.api.setting.BlockNetSettings;
import net.liukrast.blocknet.api.setting.SettingCategory;
import net.liukrast.blocknet.api.setting.SettingType;
import net.liukrast.blocknet.network.BlockNetNetworking;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Nameable;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class SettingsSession {
    private final BlockPos pos;
    private final BlockEntity blockEntity;
    private final BlockNetConfigurable configurable;
    private final Map<String, Object> values = new HashMap<>();
    private final Set<String> editable = new HashSet<>();
    private final Map<String, Integer> waiting = new HashMap<>();
    private int sequence;

    private SettingsSession(BlockPos pos, BlockEntity blockEntity, BlockNetConfigurable configurable) {
        this.pos = pos;
        this.blockEntity = blockEntity;
        this.configurable = configurable;
    }

    boolean isValid() {
        var player = Minecraft.getInstance().player;
        return player != null && !blockEntity.isRemoved() && BlockNetNetworking.canUse(player, configurable);
    }

    BlockEntity blockEntity() {
        return blockEntity;
    }

    boolean hasSidebar() {
        return configurable.hasSidebar();
    }

    ResourceLocation theme() {
        return configurable.getTheme();
    }

    Map<String, BlockNetSetting<?>> visibleSettings() {
        Map<String, BlockNetSetting<?>> visible = new LinkedHashMap<>();
        configurable.getSettings().all().forEach((key, setting) -> {
            if (values.containsKey(key)) visible.put(key, setting);
        });
        return visible;
    }

    <T> SettingRow<T> createRow(String key, BlockNetSetting<T> setting) {
        return BlockNetVisuals.createRow(setting, new Context<>(key, setting));
    }

    private <T> void change(String key, BlockNetSetting<T> setting, T value) {
        Tag tag = BlockNetSettings.encode(key, setting, value, registries()).orElse(null);
        if (tag == null) return;
        values.put(key, value);
        waiting.put(key, ++sequence);
        PacketDistributor.sendToServer(new BlockNetNetworking.Update(pos, key, tag, sequence));
        if (openAt(pos) instanceof BlockNetScreen screen) screen.refreshRows();
    }

    private boolean accept(BlockNetNetworking.State state) {
        Set<String> before = Set.copyOf(values.keySet());
        waiting.values().removeIf(sent -> sent <= state.sequence());
        values.keySet().retainAll(state.values().getAllKeys());
        configurable.getSettings().all().forEach((key, setting) -> {
            Tag value = state.values().get(key);
            if (value == null || waiting.containsKey(key)) return;
            BlockNetSettings.decode(key, setting, value, registries()).ifPresent(decoded -> values.put(key, decoded));
        });
        editable.clear();
        editable.addAll(state.editable());
        return !before.equals(values.keySet());
    }

    private static HolderLookup.Provider registries() {
        return Minecraft.getInstance().player.registryAccess();
    }

    private static @Nullable BlockNetScreen openAt(BlockPos pos) {
        return Minecraft.getInstance().screen instanceof BlockNetScreen screen && screen.session.pos.equals(pos) ? screen : null;
    }

    public static void onState(BlockNetNetworking.State state) {
        if (state.open()) {
            open(state);
            return;
        }
        BlockNetScreen screen = openAt(state.pos());
        if (screen == null) return;
        if (screen.session.accept(state)) screen.rebuild();
        else screen.refreshRows();
    }

    private static void open(BlockNetNetworking.State state) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        BlockEntity blockEntity = minecraft.level.getBlockEntity(state.pos());
        if (!(blockEntity instanceof BlockNetConfigurable configurable)) return;
        Component title = blockEntity instanceof Nameable nameable ? nameable.getDisplayName() : blockEntity.getBlockState().getBlock().getName();
        SettingsSession session = new SettingsSession(state.pos(), blockEntity, configurable);
        session.accept(state);
        minecraft.setScreen(new BlockNetScreen(title, session, BlockNetVisuals.createMenu(blockEntity)));
    }

    public static void onDenied(BlockNetNetworking.Denied payload) {
        if (openAt(payload.pos()) == null) return;
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setScreen(null);
        minecraft.gui.setOverlayMessage(Component.translatable("blocknet.denied"), false);
    }

    private class Context<T> implements SettingContext<T> {
        private final String key;
        private final BlockNetSetting<T> setting;
        private final String translationKey;

        Context(String key, BlockNetSetting<T> setting) {
            this.key = key;
            this.setting = setting;
            this.translationKey = Util.makeDescriptionId("blocknet.setting",
                    ResourceLocation.fromNamespaceAndPath(setting.category().id().getNamespace(), key));
        }

        @Override
        public String key() {
            return key;
        }

        @Override
        public SettingType<?> type() {
            return setting.type();
        }

        @Override
        public Component title() {
            return Component.translatableWithFallback(translationKey, SettingCategory.readable(key));
        }

        @Override
        public @Nullable Component description() {
            String description = translationKey + ".description";
            return I18n.exists(description) ? Component.translatable(description) : null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public T value() {
            return (T) values.get(key);
        }

        @Override
        public void setValue(T value) {
            if (editable()) change(key, setting, value);
        }

        @Override
        public boolean editable() {
            return editable.contains(key);
        }

        @Override
        public @Nullable Object valueOf(String key) {
            return values.get(key);
        }
    }
}
