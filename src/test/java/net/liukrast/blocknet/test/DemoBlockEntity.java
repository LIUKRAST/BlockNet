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

    public enum Shape implements LabeledEnum {
        SQUARE, CIRCLE, TRIANGLE, HEXAGON;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }

        @Override
        public Component getLabel() {
            return Component.literal(name().charAt(0) + getSerializedName().substring(1));
        }
    }

    public enum Material implements LabeledEnum {
        IRON, GOLD, COPPER, DIAMOND, EMERALD, NETHERITE, REDSTONE, LAPIS, QUARTZ, AMETHYST, COAL, GLOWSTONE;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }

        @Override
        public Component getLabel() {
            return Component.literal(name().charAt(0) + getSerializedName().substring(1));
        }
    }

    public static final String LAMP = "lamp";

    private final BlockNetSettings settings = new BlockNetSettings();
    public final Lamp lamp = new Lamp();
    public final ColorSetting color = new ColorSetting(VISUAL, 0x3366CC);
    public boolean open = true;

    public DemoBlockEntity(BlockPos pos, BlockState state) {
        super(DemoBlocks.BLOCK_ENTITY.get(), pos, state);
        if (state.is(DemoBlocks.STRESS)) {
            settings.add("disabled_switch_on", new BooleanSetting(BEHAVIOUR, true) {
                @Override
                public boolean canEdit(Player player) {
                    return false;
                }
            });
            settings.add("disabled_switch_off", new BooleanSetting(BEHAVIOUR, false) {
                @Override
                public boolean canEdit(Player player) {
                    return false;
                }
            });
            settings.add("disabled_slider", new FloatSetting(BEHAVIOUR, 0.4f, 0, 1, 0.01f) {
                @Override
                public boolean canEdit(Player player) {
                    return false;
                }
            });
            settings.add("disabled_menu", new EnumSetting<>(VISUAL, Animation.VANILLA) {
                @Override
                public boolean canEdit(Player player) {
                    return false;
                }
            });
            settings.add("disabled_material", new EnumSetting<>(VISUAL, Material.DIAMOND) {
                @Override
                public boolean canEdit(Player player) {
                    return false;
                }
            });
            settings.add("disabled_dropdown", new EnumSetting<>(VISUAL, Shape.CIRCLE) {
                @Override
                public boolean canEdit(Player player) {
                    return false;
                }
            });
            settings.add("disabled_color_preset", new ColorSetting(VISUAL, ColorSetting.DYE_COLORS.get(1)) {
                @Override
                public boolean canEdit(Player player) {
                    return false;
                }
            });
            settings.add("disabled_color_custom", new ColorSetting(VISUAL, 0x7A2BD0) {
                @Override
                public boolean canEdit(Player player) {
                    return false;
                }
            });
            for (int i = 0; i < 50; i++) {
                settings.add("switch_" + i, new BooleanSetting(BEHAVIOUR, i % 3 == 0));
                settings.add("slider_" + i, new FloatSetting(BEHAVIOUR, i / 50f, 0, 1, 0.01f));
                settings.add("menu_" + i, new EnumSetting<>(VISUAL, Animation.NORMAL));
                settings.add("dropdown_" + i, new EnumSetting<>(VISUAL, Shape.SQUARE));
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
        settings.add("material", new EnumSetting<>(VISUAL, Material.DIAMOND));
        settings.add("primary_color", color);
        settings.add("secondary_color", new ColorSetting(VISUAL, 0xCC6633, java.util.List.of(0xCC6633, 0x33CC66, 0x3366CC, 0xFFFFFF, 0x000000)));
        settings.add("count", new IntSetting(NO_ICON, 5, 0, 64));
    }

    @Override
    public BlockNetSettings getSettings() {
        return settings;
    }

    @Override
    public ResourceLocation getTheme() {
        if (getBlockState().is(DemoBlocks.STRESS)) return DEFAULT_THEME;
        return getBlockState().is(DemoBlocks.GAUGE) ? DemoBlocks.id("gauge") : DemoBlocks.id("ember");
    }

    @Override
    public boolean hasSidebar() {
        return !getBlockState().is(DemoBlocks.GAUGE);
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
        CompoundTag lampTag = new CompoundTag();
        lamp.settings.save(lampTag, registries);
        tag.put("Lamp", lampTag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        settings.load(tag, registries);
        lamp.settings.load(tag.getCompound("Lamp"), registries);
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

    /**
     * A part of the block with its own settings, like one of the gauges of a panel.
     */
    public class Lamp implements BlockNetConfigurable {
        private final BlockNetSettings settings = new BlockNetSettings();

        Lamp() {
            settings.add("glowing", new BooleanSetting(VISUAL, false));
            settings.add("brightness", new IntSetting(VISUAL, 8, 0, 15));
        }

        @Override
        public BlockNetSettings getSettings() {
            return settings;
        }

        @Override
        public Component getTitle() {
            return Component.literal("Demo Lamp");
        }

        @Override
        public boolean hasSidebar() {
            return false;
        }

        @Override
        public void onSettingsChanged() {
            setChanged();
        }
    }
}
