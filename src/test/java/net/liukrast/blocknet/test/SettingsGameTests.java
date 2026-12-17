package net.liukrast.blocknet.test;

import net.liukrast.blocknet.api.setting.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(DemoBlocks.MOD_ID)
@PrefixGameTestTemplate(false)
public class SettingsGameTests {
    private static DemoBlockEntity place(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 0);
        helper.setBlock(pos, DemoBlocks.DEMO.get());
        return helper.getBlockEntity(pos);
    }

    private static boolean apply(GameTestHelper helper, DemoBlockEntity be, String key, Tag value) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        return be.getSettings().applyFromClient(player, key, value, helper.getLevel().registryAccess());
    }

    private static void check(GameTestHelper helper, Object actual, Object expected) {
        helper.assertTrue(expected.equals(actual), "expected " + expected + ", got " + actual);
    }

    @GameTest(template = "empty")
    public static void savesAndLoads(GameTestHelper helper) {
        DemoBlockEntity be = place(helper);
        var registries = helper.getLevel().registryAccess();
        apply(helper, be, "manual", ByteTag.valueOf(false));
        apply(helper, be, "animation", StringTag.valueOf("slam"));
        ListTag friends = new ListTag();
        friends.add(StringTag.valueOf("A"));
        apply(helper, be, "friends", friends);
        CompoundTag tag = be.saveWithoutMetadata(registries);
        DemoBlockEntity copy = new DemoBlockEntity(be.getBlockPos(), be.getBlockState());
        copy.loadWithComponents(tag, registries);
        check(helper, copy.getSettings().get("manual").get(), false);
        check(helper, copy.getSettings().get("animation").get(), DemoBlockEntity.Animation.SLAM);
        check(helper, copy.getSettings().get("friends").get(), List.of("A"));
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void cleansNumbers(GameTestHelper helper) {
        DemoBlockEntity be = place(helper);
        apply(helper, be, "duration", FloatTag.valueOf(500));
        check(helper, be.getSettings().get("duration").get(), 10f);
        apply(helper, be, "duration", FloatTag.valueOf(1.3f));
        check(helper, be.getSettings().get("duration").get(), 1.25f);
        check(helper, apply(helper, be, "duration", FloatTag.valueOf(Float.NaN)), false);
        check(helper, be.getSettings().get("duration").get(), 1.25f);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void refusesBadValues(GameTestHelper helper) {
        DemoBlockEntity be = place(helper);
        check(helper, apply(helper, be, "locked", ByteTag.valueOf(false)), false);
        check(helper, apply(helper, be, "missing", ByteTag.valueOf(false)), false);
        check(helper, apply(helper, be, "animation", StringTag.valueOf("nope")), false);
        ListTag friends = new ListTag();
        for (int i = 0; i <= FriendsSetting.MAX; i++) friends.add(StringTag.valueOf("F" + i));
        check(helper, apply(helper, be, "friends", friends), false);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void usesBoundValues(GameTestHelper helper) {
        int[] stored = {7};
        IntSetting setting = new IntSetting(DemoBlockEntity.VISUAL, 0, 0, 10);
        setting.bind(() -> stored[0], value -> stored[0] = value);
        check(helper, setting.get(), 7);
        setting.set(3);
        check(helper, stored[0], 3);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void hidesValues(GameTestHelper helper) {
        DemoBlockEntity be = place(helper);
        var registries = helper.getLevel().registryAccess();
        Player guest = helper.makeMockPlayer(GameType.SURVIVAL);
        Player admin = helper.makeMockPlayer(GameType.SURVIVAL);
        admin.addTag("admin");

        CompoundTag forGuest = be.getSettings().valuesFor(guest, registries);
        check(helper, forGuest.contains("admin_code"), false);
        check(helper, forGuest.getString("key"), KeySetting.HIDDEN);
        check(helper, be.getSettings().valuesFor(admin, registries).getInt("admin_code"), 42);

        check(helper, be.getSettings().applyFromClient(guest, "admin_code", IntTag.valueOf(1), registries), false);
        check(helper, be.getSettings().applyFromClient(admin, "admin_code", IntTag.valueOf(1), registries), true);
        check(helper, be.getSettings().applyFromClient(guest, "key", StringTag.valueOf("stolen"), registries), false);
        check(helper, be.getSettings().applyFromClient(guest, "key", StringTag.valueOf(KeySetting.NONE), registries), true);
        check(helper, be.getUpdateTag(registries).getAllKeys(), java.util.Set.of("PrimaryColor"));
        helper.succeed();
    }
}
