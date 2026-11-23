package net.liukrast.blocknet.setting

import com.mojang.serialization.Codec
import gg.essential.elementa.components.UIContainer
import gg.essential.elementa.constraints.CenterConstraint
import gg.essential.elementa.dsl.childOf
import gg.essential.elementa.dsl.constrain
import gg.essential.elementa.dsl.pixels
import net.swzo.brass.ui.Colors
import net.swzo.brass.ui.component.BrassText
import net.swzo.brass.ui.kit.base.proxiedBy
import net.swzo.brass.ui.kit.input.BrassCheckbox
import kotlin.reflect.cast

open class BooleanSetting(
    category: String,
    getter: () -> Boolean,
    setter: (Boolean) -> Unit
) : BlockNetSetting<Boolean>(
    category,
    Boolean::class,
    getter,
    setter
) {
    override fun ui(context: Context<Boolean>) : (Result<Boolean>) -> Unit {
        val box = BrassCheckbox(initial = context.value) { v -> context.updater.invoke(v) }
        val row = UIContainer().constrain { height = 13f.pixels() }
        box.constrain { x = 0.pixels(); y = CenterConstraint(); width = 13f.pixels(); height = 13f.pixels() } childOf row
        val caption = BrassText.body(getTitle(context.id), Colors.UI_TEXT_DARK).constrain {
            x = 18f.pixels(); y = CenterConstraint()
        }.fitWidth() childOf row
        box.proxiedBy(caption)
        context.form.add(row)
        return { res -> box.setSilently(res.value) }
    }

    override fun codec(): Codec<Boolean> = Codec.BOOL

    override fun fromNetwork(raw: Any?): Boolean? = if(type.isInstance(raw)) type.cast(raw) else null

    override fun toNetwork(value: Boolean): Any = value
}