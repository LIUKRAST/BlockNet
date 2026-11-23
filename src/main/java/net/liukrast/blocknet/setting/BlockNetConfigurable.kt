package net.liukrast.blocknet.setting

import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.common.Tags

interface BlockNetConfigurable {
    fun getSettings() : Map<String, BlockNetSetting<*>>

    fun allowsConfigMenu(stack: ItemStack) : Boolean {
        return stack.`is`(Tags.Items.TOOLS_WRENCH)
    }

    fun setSettings(map: Map<String, Any?>): Boolean {
        val settings = getSettings()
        val pending = ArrayList<() -> Unit>()
        for ((key, raw) in map) {
            val setting = settings[key] ?: continue
            pending += setting.prepareSet(raw) ?: return false
        }
        pending.forEach { it() }
        onSettingsChanged()
        return true
    }

    fun onSettingsChanged() {}
}