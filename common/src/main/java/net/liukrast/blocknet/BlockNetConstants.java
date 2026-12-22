package net.liukrast.blocknet;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

public final class BlockNetConstants {
    public static final String MOD_ID = "blocknet";
    public static final Logger LOGGER = LogUtils.getLogger();

    private BlockNetConstants() {}

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
