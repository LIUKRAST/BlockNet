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
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public final class SettingsGameTests {
    public static final Map<String, Consumer<GameTestHelper>> ALL = Map.of(
            "saves_and_loads", SettingsGameTests::savesAndLoads,
            "cleans_numbers", SettingsGameTests::cleansNumbers,
            "refuses_bad_values", SettingsGameTests::refusesBadValues,
            "uses_bound_values", SettingsGameTests::usesBoundValues,
            "hides_values", SettingsGameTests::hidesValues,
            "crafts_wrench", SettingsGameTests::craftsWrench);

    private SettingsGameTests() {}

    private static DemoBlockEntity place(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 0);
        helper.setBlock(pos, DemoBlocks.DEMO);
        return helper.getBlockEntity(pos, DemoBlockEntity.class);
    }

    private static boolean apply(GameTestHelper helper, DemoBlockEntity be, String key, Tag value) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        return be.getSettings().applyFromClient(player, key, value, helper.getLevel().registryAccess());
    }

    private static void check(GameTestHelper helper, Object actual, Object expected) {
        helper.assertTrue(expected.equals(actual), "expected " + expected + ", got " + actual);
    }

    private static void savesAndLoads(GameTestHelper helper) {
        DemoBlockEntity be = place(helper);
        var registries = helper.getLevel().registryAccess();
        apply(helper, be, "manual", ByteTag.valueOf(false));
        apply(helper, be, "animation", StringTag.valueOf("slam"));
        ListTag friends = new ListTag();
        friends.add(StringTag.valueOf("A"));
        apply(helper, be, "friends", friends);
        CompoundTag tag = be.saveWithoutMetadata(registries);
        DemoBlockEntity copy = new DemoBlockEntity(be.getBlockPos(), be.getBlockState());
        copy.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registries, tag));
        check(helper, copy.getSettings().get("manual").get(), false);
        check(helper, copy.getSettings().get("animation").get(), DemoBlockEntity.Animation.SLAM);
        check(helper, copy.getSettings().get("friends").get(), List.of("A"));
        helper.succeed();
    }

    private static void cleansNumbers(GameTestHelper helper) {
        DemoBlockEntity be = place(helper);
        apply(helper, be, "duration", FloatTag.valueOf(500));
        check(helper, be.getSettings().get("duration").get(), 10f);
        apply(helper, be, "duration", FloatTag.valueOf(1.3f));
        check(helper, be.getSettings().get("duration").get(), 1.25f);
        check(helper, apply(helper, be, "duration", FloatTag.valueOf(Float.NaN)), false);
        check(helper, be.getSettings().get("duration").get(), 1.25f);
        helper.succeed();
    }

    private static void refusesBadValues(GameTestHelper helper) {
        DemoBlockEntity be = place(helper);
        check(helper, apply(helper, be, "locked", ByteTag.valueOf(false)), false);
        check(helper, apply(helper, be, "missing", ByteTag.valueOf(false)), false);
        check(helper, apply(helper, be, "animation", StringTag.valueOf("nope")), false);
        ListTag friends = new ListTag();
        for (int i = 0; i <= FriendsSetting.MAX; i++) friends.add(StringTag.valueOf("F" + i));
        check(helper, apply(helper, be, "friends", friends), false);
        helper.succeed();
    }

    private static void usesBoundValues(GameTestHelper helper) {
        int[] stored = {7};
        IntSetting setting = new IntSetting(DemoBlockEntity.VISUAL, 0, 0, 10);
        setting.bind(() -> stored[0], value -> stored[0] = value);
        check(helper, setting.get(), 7);
        setting.set(3);
        check(helper, stored[0], 3);
        helper.succeed();
    }

    private static void hidesValues(GameTestHelper helper) {
        DemoBlockEntity be = place(helper);
        var registries = helper.getLevel().registryAccess();
        Player guest = helper.makeMockPlayer(GameType.SURVIVAL);
        Player admin = helper.makeMockPlayer(GameType.SURVIVAL);
        admin.addTag("admin");

        CompoundTag forGuest = be.getSettings().valuesFor(guest, registries);
        check(helper, forGuest.contains("admin_code"), false);
        check(helper, forGuest.getStringOr("key", ""), KeySetting.HIDDEN);
        check(helper, be.getSettings().valuesFor(admin, registries).getIntOr("admin_code", 0), 42);

        check(helper, be.getSettings().applyFromClient(guest, "admin_code", IntTag.valueOf(1), registries), false);
        check(helper, be.getSettings().applyFromClient(admin, "admin_code", IntTag.valueOf(1), registries), true);
        check(helper, be.getSettings().applyFromClient(guest, "key", StringTag.valueOf("stolen"), registries), false);
        check(helper, be.getSettings().applyFromClient(guest, "key", StringTag.valueOf(KeySetting.NONE), registries), true);
        check(helper, be.getUpdateTag(registries).keySet(), java.util.Set.of("PrimaryColor"));
        helper.succeed();
    }

    private static ItemStack craft(GameTestHelper helper, Item handle) {
        ItemStack iron = new ItemStack(Items.IRON_INGOT), empty = ItemStack.EMPTY;
        CraftingInput input = CraftingInput.of(3, 3, List.of(iron, empty, iron, empty, iron, empty, empty, new ItemStack(handle), empty));
        var level = helper.getLevel();
        return level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level).map(recipe -> recipe.value().assemble(input)).orElse(ItemStack.EMPTY);
    }

    private static void craftsWrench(GameTestHelper helper) {
        check(helper, craft(helper, Items.STICK).getItem(), BlockNetItems.WRENCH.get());
        check(helper, craft(helper, Items.IRON_INGOT).isEmpty(), true);
        CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValueOrThrow(BlockNetItems.TAB);
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(helper.getLevel().enabledFeatures(), false, helper.getLevel().registryAccess()));
        check(helper, tab.contains(new ItemStack(BlockNetItems.WRENCH.get())), true);
        helper.succeed();
    }
}
