package net.liukrast.blocknet.platform;

import java.util.ServiceLoader;

/**
 * What each loader does in its own way. The implementations are found with {@link ServiceLoader}.
 */
public final class Services {
    public static final PlatformHelper PLATFORM = load(PlatformHelper.class);

    private Services() {}

    public static <T> T load(Class<T> type) {
        return ServiceLoader.load(type, Services.class.getClassLoader()).findFirst()
                .orElseThrow(() -> new IllegalStateException("No implementation of " + type.getName()));
    }
}
