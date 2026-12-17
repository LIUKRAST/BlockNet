package net.liukrast.blocknet;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public final class BlockNetConstants {
    public static final String MOD_ID = "blocknet";
    public static final Logger LOGGER = LogUtils.getLogger();

    private BlockNetConstants() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
