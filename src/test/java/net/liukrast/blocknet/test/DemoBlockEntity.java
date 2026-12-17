package net.liukrast.blocknet.test;

import net.liukrast.blocknet.api.BlockNetConfigurable;
import net.liukrast.blocknet.api.setting.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class DemoBlockEntity extends BlockEntity implements BlockNetConfigurable {
    public static final SettingCategory BEHAVIOUR = new SettingCategory(DemoBlocks.id("behaviour"));
    public static final SettingCategory SECURITY = new SettingCategory(DemoBlocks.id("security"));
    public static final SettingCategory OTHER_SECURITY = new SettingCategory(ResourceLocation.fromNamespaceAndPath("blocknet_other", "security"));
    public static final SettingCategory VISUAL = new SettingCategory(DemoBlocks.id("visual"));
    public static final SettingCategory NO_ICON = new SettingCategory(DemoBlocks.id("no_icon"));

    public enum Animation implements LabeledEnum {
        NORMAL, VANILLA, SLAM;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }

        @Override
        public Component getLabel() {
            return Component.literal(name().charAt(0) + getSerializedName().substring(1));
        }
    }

    private final BlockNetSettings settings = new BlockNetSettings();
    public final ColorSetting color = new ColorSetting(VISUAL, 0x3366CC);
    public boolean open = true;

    public DemoBlockEntity(BlockPos pos, BlockState state) {
        super(DemoBlocks.BLOCK_ENTITY.get(), pos, state);
        if (state.is(DemoBlocks.STRESS)) {
            for (int i = 0; i < 50; i++) {
                settings.add("switch_" + i, new BooleanSetting(BEHAVIOUR, i % 3 == 0));
                settings.add("slider_" + i, new FloatSetting(BEHAVIOUR, i / 50f, 0, 1, 0.01f));
                settings.add("menu_" + i, new EnumSetting<>(VISUAL, Animation.NORMAL));
                settings.add("color_" + i, new ColorSetting(VISUAL, i * 5000));
            }
            return;
        }
        settings.add("manual", new BooleanSetting(BEHAVIOUR, true));
        settings.add("redstone", new BooleanSetting(BEHAVIOUR, false));
        settings.add("locked", new BooleanSetting(SECURITY, true) {
            @Override
            public boolean canEdit(Player player) {
                return false;
            }
        });
        settings.add("friends", new FriendsSetting(SECURITY));
        settings.add("key", new KeySetting(SECURITY, "1234"));
        settings.add("admin_code", new IntSetting(SECURITY, 42, 0, 100) {
            @Override
            public boolean canView(Player player) {
                return player.getTags().contains("admin");
            }
        });
        settings.add("alarm", new BooleanSetting(OTHER_SECURITY, false));
        settings.add("duration", new FloatSetting(VISUAL, 1, 0, 10, 0.25f));
        settings.add("animation", new EnumSetting<>(VISUAL, Animation.NORMAL));
        settings.add("primary_color", color);
        settings.add("secondary_color", new ColorSetting(VISUAL, 0xCC6633));
        settings.add("count", new IntSetting(NO_ICON, 5, 0, 64));
    }

    @Override
    public BlockNetSettings getSettings() {
        return settings;
    }

    @Override
    public boolean canConfigure(Player player) {
        return open;
    }

    @Override
    public void onSettingsChanged() {
        setChanged();
        level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        settings.save(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        settings.load(tag, registries);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("PrimaryColor", color.get());
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
