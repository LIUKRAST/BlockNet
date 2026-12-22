package net.liukrast.blocknet.api.client;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

/**
 * Registers rows, menus and icons: see {@link BlockNetVisualsRegistry}. Add a listener in your client initializer.
 */
@FunctionalInterface
public interface RegisterBlockNetVisualsCallback {
    Event<RegisterBlockNetVisualsCallback> EVENT = EventFactory.createArrayBacked(RegisterBlockNetVisualsCallback.class,
            listeners -> registry -> {
                for (RegisterBlockNetVisualsCallback listener : listeners) listener.register(registry);
            });

    void register(BlockNetVisualsRegistry registry);
}
