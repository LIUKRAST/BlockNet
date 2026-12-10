package net.liukrast.blocknet

import net.liukrast.blocknet.datagen.BlockNetItemModelProvider
import net.liukrast.blocknet.datagen.BlockNetLanguageProvider
import net.liukrast.blocknet.datagen.tags.BlockNetItemTagsProvider
import net.liukrast.blocknet.registry.BlockNetItems
import net.liukrast.blocknet.setting.BlockNetConfigurable
import net.minecraft.data.tags.TagsProvider
import net.minecraft.world.ItemInteractionResult
import net.neoforged.bus.api.IEventBus
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.data.event.GatherDataEvent
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent
import java.util.concurrent.CompletableFuture

@Mod(BlockNetConstants.MOD_ID)
class BlockNet(bus: IEventBus) {
    init {
        BlockNetItems.init(bus)
        bus.register(this)
        NeoForge.EVENT_BUS.addListener(this::useItemOn)
    }

    @SubscribeEvent
    private fun gatherData(event : GatherDataEvent) {
        val generator = event.generator
        val output = generator.packOutput
        val helper = event.existingFileHelper
        val provider = event.lookupProvider
        generator.addProvider(event.includeClient(), BlockNetItemModelProvider(output, helper))
        generator.addProvider(event.includeClient(), BlockNetLanguageProvider(output))
        generator.addProvider(event.includeServer(), BlockNetItemTagsProvider(output, provider, CompletableFuture.completedFuture(TagsProvider.TagLookup.empty()), helper))
    }

    private fun useItemOn(event : UseItemOnBlockEvent) {
        val level = event.level
        if(level.isClientSide) return
        val player = event.player ?: return
        val pos = event.pos

        val be = level.getBlockEntity(pos)
        if(be !is BlockNetConfigurable) return
        if(!player.isHolding(be::allowsConfigMenu)) return
        if(!be.canOpenScreen(player)) return
        event.cancelWithResult(ItemInteractionResult.CONSUME)
    }
}