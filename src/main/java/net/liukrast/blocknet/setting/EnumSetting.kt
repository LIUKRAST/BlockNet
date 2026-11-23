package net.liukrast.blocknet.setting

import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import net.minecraft.network.chat.Component
import net.minecraft.util.StringRepresentable
import net.swzo.brass.ui.kit.input.BrassDropdown
import kotlin.reflect.KClass

interface LabeledEnum : StringRepresentable {
    val label: Component
}

open class EnumSetting<E>(
    category: String,
    type: KClass<E>,
    getter: () -> E,
    setter: (E) -> Unit,
    val mode: EnumMode = EnumMode.DROPDOWN
) : BlockNetSetting<E>(category, type, getter, setter)
        where E : Enum<E>, E : LabeledEnum {

    val values: List<E> = type.java.enumConstants.toList()

    init {
        require(values.isNotEmpty()) { "EnumSetting ${type.simpleName} has no values" }
    }

    fun nameOf(value: E): String = value.serializedName

    fun valueOf(name: String): E? = values.firstOrNull { it.serializedName == name }

    fun labelOf(value: E): String = value.label.string

    override fun codec(): Codec<E> = Codec.STRING.comapFlatMap(
        { raw ->
            valueOf(raw)
                ?.let { DataResult.success(it) }
                ?: DataResult.error { "Unknown value $raw for ${type.simpleName}" }
        },
        { it.serializedName }
    )

    override fun fromNetwork(raw: Any?): E? = when (raw) {
        is String -> raw.lowercase().let { lower ->
            values.firstOrNull { it.serializedName.lowercase() == lower }
        }
        else -> null
    }

    override fun toNetwork(value: E): Any = value.serializedName.lowercase()

    override fun ui(context: Context<E>): (Result<E>) -> Unit = mode.ui(this, context)
}

interface EnumMode {
    fun <E> ui(
        setting: EnumSetting<E>,
        context: BlockNetSetting.Context<E>
    ): (BlockNetSetting.Result<E>) -> Unit where E : Enum<E>, E : LabeledEnum

    companion object {
        @JvmField
        val DROPDOWN: EnumMode = object : EnumMode {
            override fun <E> ui(
                setting: EnumSetting<E>,
                context: BlockNetSetting.Context<E>
            ): (BlockNetSetting.Result<E>) -> Unit where E : Enum<E>, E : LabeledEnum {
                val dropdown = BrassDropdown(
                    options = setting.values.map { setting.nameOf(it) to setting.labelOf(it) },
                    initial = setting.nameOf(context.value)
                ) { selected -> setting.valueOf(selected)?.let(context.updater) }
                context.form.addField(setting.getTitle(context.id), dropdown)
                return { dropdown.setSilently(setting.nameOf(it.value)) }
            }
        }
    }
}