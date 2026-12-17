package net.liukrast.blocknet.api.setting;

import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.text.WordUtils;
import org.jetbrains.annotations.ApiStatus;

/**
 * A tab of the settings screen, translated from {@code blocknet.category.namespace.path}.
 *
 * @param id the unique id of the tab
 */
public record SettingCategory(ResourceLocation id) {
    /**
     * Returns the translated title.
     *
     * @return the title
     */
    public Component title() {
        return Component.translatableWithFallback(Util.makeDescriptionId("blocknet.category", id), readable(id.getPath()));
    }

    @ApiStatus.Internal
    public static String readable(String key) {
        return WordUtils.capitalizeFully(key.replace('_', ' ').replace('/', ' '));
    }
}
