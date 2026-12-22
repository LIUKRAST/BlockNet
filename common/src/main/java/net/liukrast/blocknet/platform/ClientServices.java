package net.liukrast.blocknet.platform;

/**
 * Like {@link Services}, but only for the client: a dedicated server must not load this class.
 */
public final class ClientServices {
    public static final ClientPlatformHelper PLATFORM = Services.load(ClientPlatformHelper.class);

    private ClientServices() {}
}
