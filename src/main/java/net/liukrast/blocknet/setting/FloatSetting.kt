package net.liukrast.blocknet.setting

import com.mojang.serialization.Codec
import gg.essential.elementa.dsl.constrain
import gg.essential.elementa.dsl.pixels
import net.swzo.brass.ui.kit.input.BrassSlider

open class FloatSetting(
    category: String,
    private val min: Float, private val max: Float, private val step: Float,
    getter: () -> Float,
    setter: (Float) -> Unit
) : BlockNetSetting<Float>(category, Float::class, getter, setter) {

    override fun ui(
        context: Context<Float>
    ): (Result<Float>) -> Unit {
        var pending = context.value
        var dirty = false
        val slider = BrassSlider(min, max, context.value, step, format = {
            if(step >= 1f) it.toInt().toString() else "%.2f".format(it)
        }) { v ->
            pending = v
            dirty = true
        }
        slider.onMouseRelease {
            if(dirty) {
                dirty = false
                context.updater.invoke(pending)
            }
        }
        slider.constrain { height = 20.pixels() }
        context.form.addField(getTitle(context.id), slider)
        return { slider.setSilently(it.value) }
    }

    override fun codec(): Codec<Float> = Codec.FLOAT

    override fun fromNetwork(raw: Any?): Float? = (raw as? Number)?.toFloat()?.coerceIn(min, max)

    override fun toNetwork(value: Float): Any = value
}