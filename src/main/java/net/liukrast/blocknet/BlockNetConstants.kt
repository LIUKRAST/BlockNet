package net.liukrast.blocknet

import net.minecraft.core.Registry
import net.minecraft.resources.ResourceLocation

object BlockNetConstants {
    const val MOD_ID = "blocknet"

    fun id(path: String) : ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, path)

    fun <T> getRegistryEntries(registry: Registry<T>): Map<String, T> {
        return registry.entrySet()
            .filter { it.key.location().namespace == MOD_ID }
            .associate { it.key.location().path to it.value }
    }
}