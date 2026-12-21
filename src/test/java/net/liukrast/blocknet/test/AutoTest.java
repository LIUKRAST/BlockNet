package net.liukrast.blocknet.test;

import java.util.concurrent.atomic.AtomicBoolean;
import net.liukrast.blocknet.api.setting.BlockNetSetting;
import net.liukrast.blocknet.api.setting.BlockNetSettings;
import net.liukrast.blocknet.network.BlockNetNetworking;
import net.neoforged.neoforge.network.PacketDistributor;
import net.liukrast.blocknet.api.BlockNetScreens;
import net.liukrast.blocknet.api.BlockNetTarget;
import com.mojang.logging.LogUtils;
import net.liukrast.blocknet.api.client.ScrollList;
import net.liukrast.blocknet.api.client.row.SettingRow;
import net.liukrast.blocknet.api.client.widget.BlockNetTextField;
import net.liukrast.blocknet.api.client.widget.ColorPicker;
import net.liukrast.blocknet.client.BlockNetScreen;
import net.liukrast.blocknet.registry.BlockNetItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

final class AutoTest {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Minecraft MC = Minecraft.getInstance();
    private static final int WAIT = 12;

    private static final Queue<Runnable> steps = new ArrayDeque<>();
    private static final List<Long> frames = new ArrayList<>();
    private static boolean worldRequested, measuring;
    private static long frameStart;
    private static int wait = 60, failures;
    private static BlockPos demo, stress, gauge, far;
    private static final AtomicBoolean remoteLinked = new AtomicBoolean(true);

    static void start() {
        NeoForge.EVENT_BUS.addListener(AutoTest::tick);
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Render.Pre event) -> frameStart = System.nanoTime());
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Render.Post event) -> {
            if (measuring) frames.add(System.nanoTime() - frameStart);
        });
    }

    private static void tick(ClientTickEvent.Post event) {
        if (MC.getOverlay() != null || --wait > 0) return;
        if (!worldRequested) {
            worldRequested = true;
            wait = 40;
            MC.options.pauseOnLostFocus = false;
            MC.createWorldOpenFlows().createFreshLevel("auto_" + System.currentTimeMillis(),
                    new LevelSettings("auto", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT),
                    new WorldOptions(1, false, false),
                    registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                    null);
            script();
            return;
        }
        if (MC.player == null || MC.level == null) return;
        wait = WAIT;
        Runnable step = steps.poll();
        if (step == null) {
            LOGGER.info("AUTOTEST finished with {} failures", failures);
            MC.stop();
            return;
        }
        try {
            step.run();
        } catch (RuntimeException e) {
            failures++;
            LOGGER.error("AUTOTEST FAIL step crashed", e);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void script() {
        step(() -> {
            demo = MC.player.blockPosition().offset(2, 0, 0);
            stress = MC.player.blockPosition().offset(0, 0, 2);
            gauge = MC.player.blockPosition().offset(-2, 0, 0);
            far = MC.player.blockPosition().offset(40, 0, 0);
            var server = MC.getSingleplayerServer();
            server.execute(() -> {
                server.overworld().setBlockAndUpdate(demo, DemoBlocks.DEMO.get().defaultBlockState());
                server.overworld().setBlockAndUpdate(stress, DemoBlocks.STRESS.get().defaultBlockState());
                server.overworld().setBlockAndUpdate(gauge, DemoBlocks.GAUGE.get().defaultBlockState());
                server.overworld().setBlockAndUpdate(far, DemoBlocks.DEMO.get().defaultBlockState());
                server.getPlayerList().getPlayers().getFirst().setItemInHand(InteractionHand.MAIN_HAND, BlockNetItems.WRENCH.toStack());
            });
        });
        step(() -> use(demo));
        step(() -> {
            check("screen opened", MC.screen instanceof BlockNetScreen, true);
            shot("1_overview");
            click("Manual", 0);
        });
        step(() -> {
            check("switch saved", server("manual"), false);
            click("Security", 0);
        });
        step(() -> {
            check("hidden setting has no row", row("Admin Code") == null, true);
            check("values not in the block entity", client("manual"), true);
            click("Admins only", 0);
            click("Add", 0);
        });
        step(() -> click("Add", 0));
        step(() -> {
            check("locked refused", server("locked"), true);
            check("custom row saved", server("friends"), List.of("Friend 1", "Friend 2"));
            shot("2_custom_row");
            click("Unbind key", 0);
        });
        step(() -> {
            check("key removed", server("key"), "");
            check("button updated", button("No key"), true);
            onServer(() -> MC.getSingleplayerServer().getPlayerList().getPlayers().getFirst().addTag("admin"));
            click("No key", 0);
            click("Add", 0);
        });
        step(() -> {
            check("setting appears when allowed", row("Admin Code") != null, true);
            shot("2_admin");
            click("Visual", 0);
        });
        step(() -> click("Normal", 0));
        step(() -> {
            shot("3_menu_open");
            click("Slam", 0);
        });
        step(() -> {
            check("menu saved", server("animation"), DemoBlockEntity.Animation.SLAM);
            shot("3_visual");
            click(child(row("Primary Color"), "Custom color"), 0.5, 0.5);
        });
        step(() -> {
            shot("4_color_open");
            click(child(row("Primary Color"), ColorPicker.class), 0.5, 0.5);
        });
        step(() -> {
            check("graphic data synced by the block", client("primary_color"), server("primary_color"));
            check("color changed", Objects.equals(server("primary_color"), 0x3366CC), false);
            AbstractWidget field = child(row("Primary Color"), BlockNetTextField.class);
            click(field, 0.9, 0.5);
            for (int i = 0; i < 8; i++) MC.screen.keyPressed(GLFW.GLFW_KEY_BACKSPACE, 0, 0);
            for (char c : "#FF8800".toCharArray()) MC.screen.charTyped(c, 0);
            shot("5_text");
            MC.screen.keyPressed(GLFW.GLFW_KEY_ENTER, 0, 0);
        });
        step(() -> {
            check("text saved", server("primary_color"), 0xFF8800);
            AbstractWidget list = list();
            MC.screen.mouseScrolled(list.getX() + 20, list.getY() + 20, 0, 40);
        });
        step(() -> {
            AbstractWidget slider = (AbstractWidget) row("Animation Duration").children().getFirst();
            double y = slider.getY() + 6;
            MC.screen.mouseClicked(slider.getX() + 3, y, 0);
            MC.screen.mouseDragged(slider.getRight() + 50, y, 0, 1, 0);
            check("slider waits for the release", server("duration"), 1f);
            MC.screen.mouseReleased(slider.getRight() + 50, y, 0);
        });
        step(() -> {
            check("slider saved", server("duration"), 10f);
            onServer(() -> {
                var be = (DemoBlockEntity) MC.getSingleplayerServer().overworld().getBlockEntity(demo);
                be.open = false;
            });
        });
        step(() -> {
            check("losing the permission closes the screen", MC.screen == null, true);
            // A change for a screen the server didn't open is refused
            var setting = ((DemoBlockEntity) MC.level.getBlockEntity(demo)).getSettings().get("animation");
            PacketDistributor.sendToServer(new BlockNetNetworking.Update(12345, "animation",
                    BlockNetSettings.<Object>encode("animation", (BlockNetSetting<Object>) setting, DemoBlockEntity.Animation.VANILLA, MC.level.registryAccess()).orElseThrow(), 1));
        });
        step(() -> {
            check("change without a screen not saved", server("animation"), DemoBlockEntity.Animation.SLAM);
            use(stress);
        });
        step(() -> measuring = true);
        step(() -> {});
        step(() -> {});
        step(() -> {
            report("200 settings, still");
            shot("6_stress");
            AbstractWidget list = list();
            MC.screen.mouseScrolled(list.getX() + 20, list.getY() + 20, 0, -40);
        });
        step(() -> {
            report("200 settings, scrolling");
            shot("7_scrolled");
            MC.screen.onClose();
            use(gauge);
        });
        step(() -> {
            check("gauge opened", MC.screen instanceof BlockNetScreen, true);
            shot("9_gauge");
            click("Save and close", 0);
        });
        step(() -> {
            check("footer button closes", MC.screen == null, true);
            check("closing forgets the screen on the server", serverOpen(), null);
            boolean[] opened = new boolean[2];
            onServer(() -> {
                var player = MC.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
                var lamp = BlockNetTarget.of(far, DemoBlockEntity.LAMP);
                opened[0] = BlockNetScreens.open(player, lamp);
                opened[1] = BlockNetScreens.open(player, lamp, (p, settings) -> remoteLinked.get());
            });
            check("far part out of reach", opened[0], false);
            check("far part opened from remote", opened[1], true);
        });
        step(() -> {
            check("part screen opened", MC.screen instanceof BlockNetScreen && MC.screen.getTitle().getString().equals("Demo Lamp"), true);
            check("part shows only its settings", row("Manual") == null && row("Glowing") != null, true);
            shot("10_remote_part");
            click("Glowing", 0);
        });
        step(() -> {
            check("part setting saved", lamp(far, "glowing"), true);
            check("block settings untouched", farSetting("manual"), true);
            remoteLinked.set(false);
        });
        step(() -> {
            check("lost remote access closes the screen", MC.screen == null, true);
            check("lost remote access forgets the screen", serverOpen(), null);
            MC.options.guiScale().set(0);
            MC.getWindow().setWindowed(640, 480);
        });
        step(() -> {
            MC.resizeDisplay();
            onServer(() -> ((DemoBlockEntity) MC.getSingleplayerServer().overworld().getBlockEntity(demo)).open = true);
            use(demo);
        });
        step(() -> shot("8_small_window"));
    }

    private static void step(Runnable runnable) {
        steps.add(runnable);
    }

    private static void use(BlockPos pos) {
        MC.gameMode.useItemOn(MC.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    private static void onServer(Runnable runnable) {
        MC.getSingleplayerServer().executeBlocking(runnable);
    }

    private static Object server(String key) {
        Object[] result = new Object[1];
        onServer(() -> result[0] = ((DemoBlockEntity) MC.getSingleplayerServer().overworld().getBlockEntity(demo)).getSettings().get(key).get());
        return result[0];
    }

    private static Object lamp(BlockPos pos, String key) {
        Object[] result = new Object[1];
        onServer(() -> result[0] = ((DemoBlockEntity) MC.getSingleplayerServer().overworld().getBlockEntity(pos)).lamp.getSettings().get(key).get());
        return result[0];
    }

    private static Object farSetting(String key) {
        Object[] result = new Object[1];
        onServer(() -> result[0] = ((DemoBlockEntity) MC.getSingleplayerServer().overworld().getBlockEntity(far)).getSettings().get(key).get());
        return result[0];
    }

    private static Object serverOpen() {
        Object[] result = new Object[1];
        onServer(() -> result[0] = BlockNetScreens.getOpen(MC.getSingleplayerServer().getPlayerList().getPlayers().getFirst()));
        return result[0];
    }

    private static Object client(String key) {
        return ((DemoBlockEntity) MC.level.getBlockEntity(demo)).getSettings().get(key).get();
    }

    private static boolean button(String text) {
        List<AbstractWidget> found = new ArrayList<>();
        find(MC.screen, text, found);
        return !found.isEmpty();
    }

    private static void check(String name, Object actual, Object expected) {
        if (Objects.equals(actual, expected)) LOGGER.info("AUTOTEST ok {}", name);
        else {
            failures++;
            LOGGER.error("AUTOTEST FAIL {}: expected {}, got {}", name, expected, actual);
        }
    }

    private static void report(String name) {
        long[] sorted = frames.stream().mapToLong(Long::longValue).sorted().toArray();
        frames.clear();
        LOGGER.info("AUTOTEST time {}: {} frames, median {} us, average {} us, 99% {} us", name, sorted.length, sorted[sorted.length / 2] / 1000,
                (long) Arrays.stream(sorted).average().orElse(0) / 1000, sorted[sorted.length * 99 / 100] / 1000);
    }

    private static void shot(String name) {
        Screenshot.grab(MC.gameDirectory, name + ".png", MC.getMainRenderTarget(), message -> {});
    }

    private static void click(String text, int index) {
        List<AbstractWidget> found = new ArrayList<>();
        find(MC.screen, text, found);
        if (found.size() <= index) throw new IllegalStateException("No widget called " + text);
        click(found.get(index), 0.5, 0.5);
    }

    private static void click(AbstractWidget widget, double x, double y) {
        double mouseX = widget.getX() + widget.getWidth() * x, mouseY = widget.getY() + widget.getHeight() * y;
        MC.screen.mouseClicked(mouseX, mouseY, 0);
        if (MC.screen != null) MC.screen.mouseReleased(mouseX, mouseY, 0);
    }

    private static AbstractWidget list() {
        AbstractWidget list = null;
        for (GuiEventListener child : MC.screen.children()) if (child instanceof ScrollList scroll) list = scroll;
        if (list == null) throw new IllegalStateException("No list");
        return list;
    }

    private static AbstractWidget child(SettingRow<?> row, String text) {
        for (var widget : row.children()) if (widget.getMessage().getString().equals(text)) return widget;
        throw new IllegalStateException("No widget called " + text);
    }

    private static AbstractWidget child(SettingRow<?> row, Class<?> type) {
        for (var widget : row.children()) if (type.isInstance(widget)) return widget;
        throw new IllegalStateException("No widget of type " + type.getSimpleName());
    }

    private static SettingRow<?> row(String title) {
        for (AbstractWidget widget : all(MC.screen)) {
            if (widget instanceof SettingRow<?> row && row.getMessage().getString().equals(title)) return row;
        }
        return null;
    }

    private static List<AbstractWidget> all(ContainerEventHandler parent) {
        List<AbstractWidget> result = new ArrayList<>();
        for (GuiEventListener child : parent.children()) {
            if (child instanceof AbstractWidget widget) result.add(widget);
            if (child instanceof ContainerEventHandler container) result.addAll(all(container));
        }
        return result;
    }

    private static void find(ContainerEventHandler parent, String text, List<AbstractWidget> found) {
        for (AbstractWidget widget : all(parent)) {
            if (!(widget instanceof ContainerEventHandler) && widget.getMessage().getString().equals(text)) found.add(widget);
        }
    }
}
