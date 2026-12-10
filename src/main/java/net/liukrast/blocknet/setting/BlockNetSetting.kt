package net.liukrast.blocknet.setting

import com.mojang.serialization.Codec
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.swzo.brass.ui.kit.layout.BrassForm
import kotlin.reflect.KClass

abstract class BlockNetSetting<T : Any>(
    val category: String,
    val type: KClass<T>,
    val getter: () -> T,
    val setter: (T) -> Unit
) {
    fun get() : T = getter.invoke()
    fun set(value: T) = setter.invoke(value)

    abstract fun ui(context: Context<T>) : (Result<T>) -> Unit
    abstract fun codec() : Codec<T>

    sealed interface UiResult {
        data class Success(val result: (Result<Any?>) -> Unit) : UiResult
        data class Failure(val reason: String) : UiResult
    }

    abstract fun fromNetwork(raw: Any?): T?
    abstract fun toNetwork(value: T): Any?

    open fun canEdit(player: Player): Boolean = true
    open fun prepareSet(player: Player, raw: Any?): (() -> Unit)? = prepareSet(raw)

    fun prepareSet(raw: Any?): (() -> Unit)? {
        val value = fromNetwork(raw) ?: return null
        return { set(value) }
    }

    fun networkValue(): Any? = toNetwork(getter())

    class Values(
        private val settings: Map<String, BlockNetSetting<*>>,
        val raw: Map<String, Any?>
    ) {
        operator fun get(key: String): Any? = settings[key]?.fromNetwork(raw[key])
    }

    class Context<T>(val id: String, val form: BrassForm, val value: T, val values: Values, val updater: (T) -> Unit)
    class Result<T>(val value: T, val values: Values)

    fun getTitle(id: String) : String = Component.translatable("blocknet.setting.${id}").string

    fun createUiSafe(
        id: String,
        form: BrassForm,
        values: Values,
        onUserChange: (Any?) -> Unit
    ): UiResult {
        val rawValue = values.raw[id]
        val initial = fromNetwork(rawValue)
            ?: return UiResult.Failure(
                "$id (${rawValue?.javaClass?.name ?: "null"}) cannot be cast to ${type.qualifiedName}"
            )

        val typedCallback: (Result<T>) -> Unit = try {
            ui(Context(id, form, initial, values) { onUserChange(toNetwork(it)) })
        } catch (e: Exception) {
            return UiResult.Failure("$id's ui failed: ${e.message}")
        }

        return UiResult.Success { incoming ->
            val value = fromNetwork(incoming.value)
            if (value != null) typedCallback(Result(value, incoming.values))
        }
    }
}