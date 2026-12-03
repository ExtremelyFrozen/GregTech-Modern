package com.modularmc.gtpm.api.sync_system

import com.modularmc.gtpm.api.sync_system.serialization.CollectionCodecs

import net.minecraft.core.HolderLookup
import net.minecraft.nbt.NbtOps

import com.mojang.serialization.Codec
import com.mojang.serialization.Dynamic
import org.jetbrains.annotations.ApiStatus

import java.lang.invoke.VarHandle

@ApiStatus.Internal
object FieldSyncHandler {
	@JvmStatic
	fun serializeFieldData(registries: HolderLookup.Provider, holder: Any, field: FieldSyncData, writeClientFields: Boolean, fullSync: Boolean, readOnly: Boolean = false): Dynamic<*>? {
		val value = field.handle.get(holder) ?: return null
		val ops = registries.createSerializationContext(NbtOps.INSTANCE)
		return Dynamic(ops, codec(registries, holder, field, value, writeClientFields, fullSync, readOnly = readOnly).encodeStart(ops, value).getOrThrow())
	}

	@JvmStatic
	fun decodeDetachedServerCandidate(registries: HolderLookup.Provider, field: FieldSyncData, savedValue: Dynamic<*>?): Any? = decode(registries, ordinaryCodec(field), savedValue)

	@JvmStatic
	fun encodeDetachedServerCandidate(registries: HolderLookup.Provider, holder: Any, field: FieldSyncData): Dynamic<*>? {
		val value = field.handle.get(holder) ?: return null
		val ops = registries.createSerializationContext(NbtOps.INSTANCE)
		return Dynamic(ops, ordinaryCodec(field).encodeStart(ops, value).getOrThrow())
	}

	@JvmOverloads
	@JvmStatic
	fun deserializeFieldData(registries: HolderLookup.Provider, holder: Any, field: FieldSyncData, savedValue: Dynamic<*>?, readingClientFields: Boolean, parseExplicitNull: Boolean = false, fullSync: Boolean = false, notifyUnchangedOnFullSync: Boolean = true) {
		val current = field.handle.get(holder)
		val result = if (savedValue == null) {
			null
		} else {
			decode(
				registries,
				codec(registries, holder, field, current, readingClientFields, fullSync, parseExplicitNull, notifyUnchangedOnFullSync),
				savedValue,
			)
		}
		applyValue(holder, field, result)
	}

	/** Updates mutable container contents so field consumers keep their existing references. */
	@JvmStatic
	fun applyValue(holder: Any, field: FieldSyncData, value: Any?) {
		val current = field.handle.get(holder)
		if (value === current) return
		if (current is Array<*> && value is Array<*> && !field.handle.isAccessModeSupported(VarHandle.AccessMode.SET)) {
			require(current.size == value.size) {
				"Sync: expected ${current.size} elements for ${field.fieldName}, got ${value.size}"
			}
			// Tanks and slots may keep a reference to the array created with the machine.
			System.arraycopy(value, 0, current, 0, current.size)
			return
		}
		if (current != null && value != null && CollectionCodecs.update(current, value)) return
		field.handle.set(holder, value)
	}

	@Suppress("UNCHECKED_CAST")
	private fun codec(registries: HolderLookup.Provider, holder: Any, field: FieldSyncData, current: Any?, clientSync: Boolean, fullSync: Boolean, parseExplicitNull: Boolean = false, notifyUnchangedOnFullSync: Boolean = true, readOnly: Boolean = false): Codec<Any> {
		val contextual = field.contextualCodec as ContextualFieldCodec<Any>?
		return contextual?.codec(ContextualFieldCodec.Context(holder, field.type, current, field.fieldName, clientSync, fullSync, registries, parseExplicitNull, notifyUnchangedOnFullSync, readOnly))
			?: ordinaryCodec(field)
	}

	@Suppress("UNCHECKED_CAST")
	private fun ordinaryCodec(field: FieldSyncData): Codec<Any> = field.codec as Codec<Any>? ?: throw IllegalArgumentException("Sync: missing Codec for ${field.fieldName}: ${field.type}")

	private fun <T> decode(registries: HolderLookup.Provider, codec: Codec<T>, value: Dynamic<*>?): T? {
		val ops = registries.createSerializationContext(NbtOps.INSTANCE)
		return value?.convert(ops)?.let { codec.parse(ops, it.value).getOrThrow() }
	}
}
