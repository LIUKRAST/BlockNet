package net.liukrast.blocknet.datagen

import net.liukrast.blocknet.BlockNetConstants
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.PackOutput
import net.neoforged.neoforge.common.data.LanguageProvider

class BlockNetLanguageProvider(output: PackOutput) : LanguageProvider(output, BlockNetConstants.MOD_ID, "en_us") {
    override fun addTranslations() {
        BlockNetConstants.getRegistryEntries(BuiltInRegistries.ITEM)
            .forEach { (string, item) -> add(item.descriptionId, autoName(string)) }
        add("blocknet.configuration", "configuration")
        add("blocknet.cannot_open", "Unable to receive data")
        add("blocknet.category.overview", "Overview")
    }

    fun autoName(id: String) : String {
        return id.split("_")
            .filter { it.isNotEmpty() }
            .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
    }
}