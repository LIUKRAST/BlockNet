package net.liukrast.blocknet.api.setting;

import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/**
 * An enum with a name to show on the screen.
 */
public interface LabeledEnum extends StringRepresentable {
    /**
     * Returns the name of this value.
     *
     * @return the name
     */
    Component getLabel();
}
