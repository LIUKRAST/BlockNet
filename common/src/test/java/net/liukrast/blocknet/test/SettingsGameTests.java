package net.liukrast.blocknet.test;

import net.liukrast.blocknet.api.setting.*;
import net.liukrast.blocknet.registry.BlockNetItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

public class SettingsGameTests {
    @GameTestGenerator
    public static Collection<TestFunction> tests() {
        return List.of(
                test("saves_and_loads", SettingsGameTests::savesAndLoads),
                test("cleans_numbers", SettingsGameTests::cleansNumbers),
                test("refuses_bad_values", SettingsGameTests::refusesBadValues),
                test("uses_bound_values", SettingsGameTests::usesBoundValues),
                test("hides_values", SettingsGameTests::hidesValues),
                test("crafts_wrench", SettingsGameTests::craftsWrench));
    }

    private static TestFunction test(String name, Consumer<GameTestHelper> function) {
        return new TestFunction("defaultBatch", DemoBlocks.MOD_ID + "." + name, DemoBlocks.id("empty").toString(), 100, 0, true, function);
    }

    private static DemoBlockEntity place(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 0);
        helper.setBlock(pos, DemoBlocks.DEMO);
        return helper.getBlockEntity(pos);
    }

    private static boolean apply(GameTestHelper helper, DemoBlockEntity be, String key, Tag value) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        return be.getSettings().applyFromClient(player, key, value, helper.getLevel().registryAccess());
    }

    private static void check(GameTestHelper helper, Object actual, Object expected) {
        helper.assertTrue(expected.equals(actual), "expected " + expected + ", got " + actual);
    }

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

    public static void usesBoundValues(GameTestHelper helper) {
        int[] stored = {7};
        IntSetting setting = new IntSetting(DemoBlockEntity.VISUAL, 0, 0, 10);
        setting.bind(() -> stored[0], value -> stored[0] = value);
        check(helper, setting.get(), 7);
        setting.set(3);
        check(helper, stored[0], 3);
        helper.succeed();
    }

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

    private static ItemStack craft(GameTestHelper helper, Item handle) {
        ItemStack iron = new ItemStack(Items.IRON_INGOT), empty = ItemStack.EMPTY;
        CraftingInput input = CraftingInput.of(3, 3, List.of(iron, empty, iron, empty, iron, empty, empty, new ItemStack(handle), empty));
        var level = helper.getLevel();
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).map(recipe -> recipe.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    public static void craftsWrench(GameTestHelper helper) {
        check(helper, craft(helper, Items.STICK).getItem(), BlockNetItems.WRENCH.get());
        check(helper, craft(helper, Items.IRON_INGOT).isEmpty(), true);
        CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.getOrThrow(BlockNetItems.TAB);
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(helper.getLevel().enabledFeatures(), false, helper.getLevel().registryAccess()));
        check(helper, tab.contains(new ItemStack(BlockNetItems.WRENCH.get())), true);
        helper.succeed();
    }
}
