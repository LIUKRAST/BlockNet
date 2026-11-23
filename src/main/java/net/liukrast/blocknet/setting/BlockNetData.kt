package net.liukrast.blocknet.setting

import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

class BlockNetData {
    private class Entry<T : Any>(
        val setting: BlockNetSetting<T>
    )

    private val entries = LinkedHashMap<String, Entry<*>>()

    fun settings(): Map<String, BlockNetSetting<*>> = entries.mapValues { it.value.setting }

    fun <T : Any> setting(
        key: String,
        default: T,
        factory: (getter: () -> T, setter: (T) -> Unit) -> BlockNetSetting<T>
    ): ReadWriteProperty<Any?, T> {
        require(key !in entries) { "Duplicate key '$key'" }
        val delegate = Delegate(default)
        entries[key] = Entry(
            factory({ delegate.value }, { delegate.value = it }),
        )
        return delegate
    }

    fun save(tag: CompoundTag) {
        for ((key, entry) in entries) {
            saveOne(key, entry, tag)
        }
    }

    fun load(tag: CompoundTag) {
        for ((key, entry) in entries) {
            loadOne(key, entry, tag)
        }
    }

    private fun <T : Any> saveOne(key: String, entry: Entry<T>, tag: CompoundTag) {
        assert(validateKey(key))
        val fKey = toData(key)
        val setting = entry.setting
        setting.codec()
            .encodeStart(NbtOps.INSTANCE, setting.get())
            .resultOrPartial { System.err.println("Error saving '$fKey': $it") }
            .ifPresent { tag.put(fKey, it) }
    }

    private fun <T : Any> loadOne(key: String, entry: Entry<T>, tag: CompoundTag) {
        assert(validateKey(key))
        val fKey = toData(key)
        val setting = entry.setting
        setting.codec()
            .parse(NbtOps.INSTANCE, tag.get(fKey))
            .resultOrPartial { System.err.println("Error loading '$fKey': $it") }
            .ifPresent { setting.set(it) }
    }

    private fun validateKey(key: String): Boolean {
        return key.matches(Regex("^[a-z0-9_]+$"))
    }

    private fun toData(key: String): String {
        return key.split("_")
            .filter { it.isNotEmpty() }
            .joinToString("") { word ->
                word.replaceFirstChar { it.uppercaseChar() }
            }
    }

    private class Delegate<V>(var value: V) : ReadWriteProperty<Any?, V> {
        override fun getValue(thisRef: Any?, property: KProperty<*>): V = value
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: V) {
            this.value = value
        }
    }
}