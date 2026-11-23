package net.liukrast.blocknet.screen

import net.swzo.brass.ui.kit.media.BrassIcons

object BlockNetCategoryIcons {
    private val icons = HashMap<String, BrassIcons.Icon>()

    var fallback: BrassIcons.Icon = BrassIcons.NONE

    fun register(category: String, icon: BrassIcons.Icon) {
        icons[category] = icon
    }

    fun iconOf(category: String): BrassIcons.Icon = icons[category] ?: fallback
}