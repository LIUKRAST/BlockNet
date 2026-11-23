package net.liukrast.blocknet.datagen.tags

import net.liukrast.blocknet.BlockNetConstants
import net.liukrast.blocknet.registry.BlockNetItems
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.ItemTagsProvider
import net.minecraft.world.level.block.Block
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class BlockNetItemTagsProvider(
    output: PackOutput,
    lookup: CompletableFuture<HolderLookup.Provider>,
    block: CompletableFuture<TagLookup<Block>>,
    helper: ExistingFileHelper
) : ItemTagsProvider(output, lookup, block, BlockNetConstants.MOD_ID, helper) {
    override fun addTags(provider: HolderLookup.Provider) {
        val wrench = tag(Tags.Items.TOOLS_WRENCH)
        wrench.add(BlockNetItems.WRENCH.asItem())
    }
}