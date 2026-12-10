package net.liukrast.blocknet.setting

import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.common.Tags

interface BlockNetConfigurable {
    fun canConfigure(player: Player): Boolean = true
    fun canOpenScreen(player: Player): Boolean = canConfigure(player)
    fun getSettings() : Map<String, BlockNetSetting<*>>

    fun allowsConfigMenu(stack: ItemStack) : Boolean {
        return stack.`is`(Tags.Items.TOOLS_WRENCH)
    }

    fun setSettings(player: Player, map: Map<String, Any?>): Boolean {
        val settings = getSettings()
        val pending = ArrayList<() -> Unit>()
        for ((key, raw) in map) {
            val setting = settings[key] ?: continue
            if(!setting.canEdit(player)) return false
            pending += setting.prepareSet(player, raw) ?: return false
        }
        pending.forEach { it() }
        onSettingsChanged()
        return true
    }

    fun onSettingsChanged() {}
}