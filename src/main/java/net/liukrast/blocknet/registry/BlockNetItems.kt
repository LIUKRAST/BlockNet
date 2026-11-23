package net.liukrast.blocknet.registry

import net.liukrast.blocknet.BlockNetConstants
import net.minecraft.world.item.Item
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredRegister

object BlockNetItems {
    private val REGISTRY = DeferredRegister.createItems(BlockNetConstants.MOD_ID)

    val WRENCH = REGISTRY.register("wrench") { -> Item(Item.Properties().stacksTo(1)) }

    fun init(bus: IEventBus) {
        REGISTRY.register(bus)
    }
}