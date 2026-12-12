package com.modularmc.gtpm.data.pattern.binary

import com.modularmc.gtpm.data.pattern.PatternFiles

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap
import it.unimi.dsi.fastutil.objects.Object2ObjectMap
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import it.unimi.dsi.fastutil.objects.ObjectList
import it.unimi.dsi.fastutil.objects.ObjectLists

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException

private const val MAX_DEPTH = 96
private const val MAX_ENTRIES = 1 shl 20
private const val MAX_STRINGS = 1 shl 16

/** Bounds allocations before growth, including encodes of Java-created definitions. */
private class PayloadBuffer : ByteArrayOutputStream(1024) {
	override fun write(b: Int) {
		checkSize(1)
		super.write(b)
	}

	override fun write(b: ByteArray, off: Int, len: Int) {
		checkSize(len)
		super.write(b, off, len)
	}

	private fun checkSize(length: Int) {
		if (length > PatternFiles.MAX_BYTES - count) throw IOException("Structure payload exceeds ${PatternFiles.MAX_BYTES} bytes")
	}
}

internal class PatternOutput : DataOutputStream(PayloadBuffer()) {
	private val strings = Object2IntOpenHashMap<String>().apply { defaultReturnValue(-1) }
	private var depth = 0
	private var remainingEntries = MAX_ENTRIES

	fun bytes(): ByteArray = (out as PayloadBuffer).toByteArray()

	fun signed(value: Int) = varInt((value shl 1) xor (value shr 31))

	private fun varInt(value: Int) {
		var bits = value
		while (bits and 0x7F.inv() != 0) {
			writeByte(bits or 0x80)
			bits = bits ushr 7
		}
		writeByte(bits)
	}

	fun count(size: Int) {
		require(size in 0..remainingEntries) { "Too many structure entries: $size" }
		remainingEntries -= size
		varInt(size)
	}

	/** Low bit set means a reference to an earlier UTF-8 literal in this definition. */
	fun string(value: String) {
		val index = strings.getInt(value)
		if (index >= 0) {
			varInt((index shl 1) or 1)
			return
		}
		require(value.length <= PatternFiles.MAX_BYTES) { "Structure string too long" }
		val bytes = value.encodeToByteArray(throwOnInvalidSequence = true)
		varInt(bytes.size shl 1)
		write(bytes)
		if (strings.size < MAX_STRINGS) strings.put(value, strings.size)
	}

	fun tag(value: Enum<*>) = writeByte(value.ordinal)

	inline fun <T> list(values: List<T>, write: (T) -> Unit) {
		count(values.size)
		for (value in values) write(value)
	}

	inline fun <T> map(values: Map<String, T>, write: (T) -> Unit) {
		count(values.size)
		for ((key, value) in values) {
			string(key)
			write(value)
		}
	}

	inline fun nested(write: () -> Unit) {
		require(++depth <= MAX_DEPTH) { "Structure nesting exceeds $MAX_DEPTH" }
		write()
		depth--
	}
}

internal class PatternInput(private val payload: ByteArray) : DataInputStream(ByteArrayInputStream(payload)) {
	private val strings = ObjectArrayList<String>()
	private var depth = 0
	private var remainingEntries = MAX_ENTRIES

	fun signed(): Int {
		val bits = varInt()
		return (bits ushr 1) xor -(bits and 1)
	}

	private fun varInt(): Int {
		var result = 0
		for (shift in 0..28 step 7) {
			val byte = readUnsignedByte()
			require(shift != 28 || byte <= 15) { "Overflowing structure varint" }
			result = result or ((byte and 0x7F) shl shift)
			if (byte < 128) {
				require(shift == 0 || byte != 0) { "Overlong structure varint" }
				return result
			}
		}
		throw IOException("Invalid structure varint")
	}

	fun count(): Int {
		val size = varInt()
		require(size in 0..minOf(remainingEntries, available())) { "Invalid structure entry count $size" }
		remainingEntries -= size
		return size
	}

	fun string(): String {
		val header = varInt()
		val size = header ushr 1
		if (header and 1 != 0) {
			require(size < strings.size) { "Unknown structure string reference $size" }
			return strings[size]
		}
		val remaining = available()
		require(size <= remaining) { "Invalid structure string length $size" }
		val start = payload.size - remaining
		val value = payload.decodeToString(start, start + size, throwOnInvalidSequence = true)
		skipNBytes(size.toLong())
		if (strings.size < MAX_STRINGS) strings.add(value)
		return value
	}

	fun flags(mask: Int): Int = readUnsignedByte().also { require(it and mask == it) { "Invalid structure flags $it (mask $mask)" } }
	fun flag(): Boolean = flags(1) != 0

	fun <T : Enum<T>> tag(entries: List<T>): T {
		val index = readUnsignedByte()
		return entries.getOrNull(index) ?: throw IOException("Unknown ${entries.first().declaringJavaClass.simpleName} tag $index")
	}

	inline fun <T> list(read: () -> T): ObjectList<T> {
		val size = count()
		if (size == 0) return ObjectLists.emptyList()
		val result = ObjectArrayList<T>(size)
		repeat(size) { result.add(read()) }
		return result
	}

	inline fun <T : Any> map(read: () -> T): Object2ObjectMap<String, T> {
		val size = count()
		if (size == 0) return Object2ObjectMaps.emptyMap()
		val result = Object2ObjectLinkedOpenHashMap<String, T>(minOf(256, size))
		repeat(size) {
			val key = string()
			require(result.put(key, read()) == null) { "Duplicate structure field '$key'" }
		}
		return result
	}

	inline fun <T> nested(read: () -> T): T {
		require(++depth <= MAX_DEPTH) { "Structure nesting exceeds $MAX_DEPTH" }
		val value = read()
		depth--
		return value
	}
}
