package net.liukrast.blocknet.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.liukrast.blocknet.BlockNetConstants;
import net.liukrast.blocknet.api.BlockNetConfigurable;
import net.liukrast.blocknet.api.client.BlockNetLayout;
import net.liukrast.blocknet.api.client.BlockNetTheme;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class BlockNetThemes extends SimpleJsonResourceReloadListener<JsonElement> {
    public static final Identifier LISTENER_ID = BlockNetConstants.id("themes");
    public static final BlockNetThemes INSTANCE = new BlockNetThemes();
    private static final Identifier DEFAULT_ID = BlockNetConfigurable.DEFAULT_THEME;
    private static final BlockNetTheme FALLBACK = new BlockNetTheme(DEFAULT_ID, null, BlockNetLayout.DEFAULT, Map.of(),
            0xFFFFFFFF, 0xFFFFFFFF, 0xFFA0A0A0, 0xFF808080, 0xFFA03030, 0x60000000, 0xFFFFFFFF);

    private static Map<Identifier, BlockNetTheme> themes = Map.of(DEFAULT_ID, FALLBACK);
    private static final Set<Identifier> warned = new HashSet<>();
    private static BlockNetTheme current = FALLBACK;
    private static @Nullable String folder;

    private BlockNetThemes() {
        super(ExtraCodecs.JSON, FileToIdConverter.json("blocknet_themes"));
    }

    public static BlockNetTheme current() {
        return current;
    }

    public static BlockNetTheme get(Identifier id) {
        BlockNetTheme theme = themes.get(id);
        if (theme != null) return theme;
        if (warned.add(id)) BlockNetConstants.LOGGER.warn("Unknown BlockNet theme '{}', using the default one", id);
        return themes.get(DEFAULT_ID);
    }

    public static @Nullable String folder() {
        return folder;
    }

    /**
     * Draws with the sprites of a folder of the theme first, then restores the previous folder.
     */
    public static void withFolder(@Nullable String folder, Runnable action) {
        String before = BlockNetThemes.folder;
        BlockNetThemes.folder = folder;
        try {
            action.run();
        } finally {
            BlockNetThemes.folder = before;
        }
    }

    /**
     * Draws with a theme, then restores the previous one.
     */
    public static void with(BlockNetTheme theme, Runnable action) {
        BlockNetTheme before = current;
        current = theme;
        try {
            action.run();
        } finally {
            current = before;
        }
    }

    @Override
    protected void apply(Map<Identifier, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        Map<Identifier, BlockNetTheme> loaded = new HashMap<>();
        for (Identifier id : files.keySet()) load(id, files, loaded, new LinkedHashSet<>());
        loaded.putIfAbsent(DEFAULT_ID, FALLBACK);
        themes = Map.copyOf(loaded);
        warned.clear();
        current = themes.get(DEFAULT_ID);
        BlockNetConstants.LOGGER.debug("Loaded {} BlockNet themes", themes.size());
    }

    private static @Nullable BlockNetTheme load(Identifier id, Map<Identifier, JsonElement> files,
                                                Map<Identifier, BlockNetTheme> loaded, Set<Identifier> loading) {
        BlockNetTheme done = loaded.get(id);
        if (done != null) return done;
        if (id.equals(DEFAULT_ID) && !files.containsKey(id)) return FALLBACK;
        if (!loading.add(id)) {
            BlockNetConstants.LOGGER.error("BlockNet theme '{}' is its own parent: {}", id, loading);
            return null;
        }
        try {
            JsonObject json = GsonHelper.convertToJsonObject(files.get(id), "theme");
            BlockNetTheme parent = null;
            if (!id.equals(DEFAULT_ID)) {
                Identifier parentId = json.has("parent")
                        ? Identifier.parse(GsonHelper.getAsString(json, "parent")) : DEFAULT_ID;
                if (!parentId.equals(DEFAULT_ID) && !files.containsKey(parentId))
                    throw new JsonParseException("Unknown parent '" + parentId + "'");
                parent = load(parentId, files, loaded, loading);
                if (parent == null) return null;
            }
            BlockNetTheme base = parent != null ? parent : FALLBACK;
            JsonObject colors = GsonHelper.getAsJsonObject(json, "colors", new JsonObject());
            BlockNetLayout layout = json.has("layout")
                    ? BlockNetLayout.parse(GsonHelper.getAsJsonObject(json, "layout"), base.layout()) : base.layout();
            Map<String, BlockNetTheme.Offset> offsets = new HashMap<>();
            JsonObject sprites = GsonHelper.getAsJsonObject(json, "sprites", new JsonObject());
            for (var entry : sprites.entrySet()) {
                JsonObject sprite = GsonHelper.convertToJsonObject(entry.getValue(), entry.getKey());
                JsonObject content = GsonHelper.getAsJsonObject(sprite, "content", new JsonObject());
                offsets.put(entry.getKey(), new BlockNetTheme.Offset(GsonHelper.getAsInt(content, "x", 0), GsonHelper.getAsInt(content, "y", 0)));
            }
            BlockNetTheme theme = new BlockNetTheme(id, parent, layout, offsets,
                    color(colors, "text", base.text()),
                    color(colors, "text_selected", base.textSelected()),
                    color(colors, "text_secondary", base.textSecondary()),
                    color(colors, "text_disabled", base.textDisabled()),
                    color(colors, "hold", base.hold()),
                    color(colors, "backdrop", base.backdrop()),
                    color(colors, "title", base.title()));
            loaded.put(id, theme);
            return theme;
        } catch (RuntimeException e) {
            BlockNetConstants.LOGGER.error("Can't load BlockNet theme '{}'", id, e);
            return null;
        } finally {
            loading.remove(id);
        }
    }

    private static int color(JsonObject colors, String key, int fallback) {
        if (!colors.has(key)) return fallback;
        JsonElement element = colors.get(key);
        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) return element.getAsInt();
        String text = GsonHelper.convertToString(element, key);
        String hex = text.startsWith("#") ? text.substring(1) : text;
        if (hex.length() != 6 && hex.length() != 8) throw new JsonParseException("Color '" + key + "' must be #RRGGBB or #AARRGGBB, not " + text);
        int value = (int) Long.parseLong(hex, 16);
        return hex.length() == 6 ? 0xFF000000 | value : value;
    }
}
