package net.liukrast.blocknet.setting

import com.mojang.serialization.Codec
import gg.essential.elementa.dsl.constrain
import gg.essential.elementa.dsl.pixels
import net.swzo.brass.ui.kit.input.BrassColorPicker
import java.awt.Color

open class ColorSetting(
    category: String,
    getter: () -> Int,
    setter: (Int) -> Unit
) : BlockNetSetting<Int>(category, Int::class, getter, setter) {
    override fun ui(context: Context<Int>): (Result<Int>) -> Unit {
        val picker = BrassColorPicker(Color(context.value)) { col ->
            context.updater.invoke(col.rgb and 0xFFFFFF)
        }.constrain { height = 128.pixels() }

        context.form.addField(getTitle(context.id), picker)

        return { res -> picker.setSilently(Color(res.value)) }
    }

    override fun codec(): Codec<Int> = Codec.INT

    override fun fromNetwork(raw: Any?): Int? = (raw as? Number)?.toInt()

    override fun toNetwork(value: Int): Any? = value
}