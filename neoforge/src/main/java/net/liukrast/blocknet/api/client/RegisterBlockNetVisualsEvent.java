package net.liukrast.blocknet.api.client;

import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import org.jetbrains.annotations.ApiStatus;

/**
 * Registers rows, menus and icons: see {@link BlockNetVisualsRegistry}. Fired on the mod bus, only on the client.
 */
public final class RegisterBlockNetVisualsEvent extends Event implements IModBusEvent, BlockNetVisualsRegistry {
    @ApiStatus.Internal
    public RegisterBlockNetVisualsEvent() {}
}
