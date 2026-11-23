package net.liukrast.blocknet.datagen

import net.liukrast.blocknet.BlockNetConstants
import net.liukrast.blocknet.registry.BlockNetItems
import net.minecraft.data.PackOutput
import net.neoforged.neoforge.client.model.generators.ItemModelProvider
import net.neoforged.neoforge.common.data.ExistingFileHelper

class BlockNetItemModelProvider(
    output: PackOutput,
    helper: ExistingFileHelper
) : ItemModelProvider(output, BlockNetConstants.MOD_ID, helper) {
    override fun registerModels() {
        handheldItem(BlockNetItems.WRENCH.asItem())
    }
}