package net.liukrast.blocknet.screen

import gg.essential.elementa.components.UIContainer
import gg.essential.elementa.constraints.CenterConstraint
import gg.essential.elementa.dsl.*
import net.liukrast.blocknet.setting.BlockNetConfigurable
import net.liukrast.blocknet.setting.BlockNetSetting
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.swzo.brass.ui.BrassAppScreen
import net.swzo.brass.ui.Colors
import net.swzo.brass.ui.component.BrassText
import net.swzo.brass.ui.kit.layout.BrassBreakpoint
import net.swzo.brass.ui.kit.layout.BrassDivider
import net.swzo.brass.ui.kit.layout.BrassForm
import net.swzo.brass.ui.kit.layout.BrassPages
import net.swzo.brass.ui.kit.media.BrassIcons
import net.swzo.brass.ui.kit.net.BrassNet
import net.swzo.brass.ui.kit.net.payloadAs
import net.swzo.brass.ui.kit.surface.BrassEmptyState

class BlockNetScreen(title: Component, private val pos: BlockPos, private val configurable: BlockNetConfigurable) : BrassAppScreen(
    title = title.string,
    subtitle = Component.translatable("blocknet.configuration").string,
    maxWidth = 430f,
    maxHeight = 270f,
    backdrop = Colors.withAlpha(Colors.SCRIM, 72),
) {
    private var built = false
    private val elementUpdaters = mutableMapOf<String, MutableList<(BlockNetSetting.Result<Any?>) -> Unit>>()

    init {
        refresh()
    }

    // region Network
    private fun refresh() {
        BrassNet.send(BlockNetActions.query, pos) { result ->
            val snapshot = if(result.ok) result.payloadAs(BlockNetSnapshot::class.java) else null
            if(snapshot == null && !built) {
                built = true
                BrassEmptyState(
                    BrassIcons.WRENCH,
                    Component.translatable("blocknet.cannot_open").string,
                    result.message
                ).constrain {
                    x = 0.pixels(); y = 0.pixels()
                    width = 100.percent(); height = 100.percent()
                } childOf body
            }
            snapshot?.let {
                if(!built) {
                    built = true
                    build(it)
                } else sync(it.values)
            }
        }
    }

    private fun update(key: String, value: Any?) {
        BrassNet.send(BlockNetActions.update, BlockNetUpdate(pos, mapOf(key to value))) {
            refresh()
        }
    }

    private fun sync(data: Map<String, Any?>) {
        val values = valuesOf(data)
        for ((key, value) in data)
            elementUpdaters[key]?.forEach { it(BlockNetSetting.Result(value, values)) }
    }
    // endregion

    // region Building
    private fun build(snapshot: BlockNetSnapshot) {
        val settings = configurable.getSettings()
        val values = valuesOf(snapshot.values)

        val categories: List<String> = settings.values
            .map { it.category }
            .distinct()

        val pages = BrassPages(slide = BrassPages.Slide.VERTICAL)
        pages.page(Component.translatable("blocknet.category.overview").string, BrassIcons.HOME) {
                root -> form(settings, values) childOf root
        }

        for (category in categories) {
            val categorySettings = settings.filterValues { it.category == category }
            pages.page(Component.translatable("blocknet.category.$category").string, BlockNetCategoryIcons.iconOf(category)) { root ->
                form(categorySettings, values) childOf root
            }
        }

        val rail = pages.navRail(pinnedTop = 1).constrain {
            x = 0.pixels(); y = 0.pixels()
            width = BrassBreakpoint.proportional(fraction = 0.26f, min = 92f, max = 124f)
            height = 100.percent()
        } childOf body

        pages.constrain {
            x = basicXConstraint { rail.getRight() + RAIL_GAP }; y = 0.pixels()
            width = basicWidthConstraint { c -> (c.parent.getRight() - rail.getRight() - RAIL_GAP).coerceAtLeast(0f) }
            height = 100.percent()
        } childOf body

        BrassDivider.between(body, rail, pages, span = rail, inset = 0f)
    }

    private fun form(keys: Map<String, BlockNetSetting<*>>, values: BlockNetSetting.Values) : BrassForm {
        val form = BrassForm()
        for((id, setting) in keys) {
            val uiResult = setting.createUiSafe(id, form, values) { v -> update(id, v) }

            if(uiResult is BlockNetSetting.UiResult.Failure) {
                val row = UIContainer().constrain { height = 13f.pixels() }
                BrassText.body(uiResult.reason, Colors.DANGER).constrain {
                    x = 18f.pixels(); y = CenterConstraint()
                }.fitWidth() childOf row
                form.add(row)
            } else if(uiResult is BlockNetSetting.UiResult.Success)
                elementUpdaters.getOrPut(id) { mutableListOf() }.add(uiResult.result)
        }
        return form.constrain { x = 0.pixels(); y = 0.pixels(); width = 100.percent(); height = 100.percent() }
    }
    //endregion

    private fun valuesOf(data: Map<String, Any?>) =
        BlockNetSetting.Values(configurable.getSettings(), data)

    private companion object {
        const val RAIL_GAP = 12f
    }
}