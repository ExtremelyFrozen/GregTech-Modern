package com.modularmc.gtpm.data.pattern.binary

import com.modularmc.gtpm.api.multiblock.pattern.model.PatternPredicateDefinition

import it.unimi.dsi.fastutil.chars.Char2ObjectLinkedOpenHashMap
import it.unimi.dsi.fastutil.chars.Char2ObjectMap
import it.unimi.dsi.fastutil.chars.Char2ObjectMaps

import java.math.BigDecimal
import java.math.BigInteger

internal fun PatternOutput.predicates(values: Char2ObjectMap<PatternPredicateDefinition>) {
	count(values.size)
	for (entry in values.char2ObjectEntrySet()) {
		writeChar(entry.charKey.code)
		predicate(entry.value)
	}
}

internal fun PatternInput.predicates(): Char2ObjectMap<PatternPredicateDefinition> {
	val size = count()
	if (size == 0) return Char2ObjectMaps.emptyMap()
	require(size <= Char.MAX_VALUE.code + 1) { "Invalid predicate count $size" }
	val result = Char2ObjectLinkedOpenHashMap<PatternPredicateDefinition>(size)
	repeat(size) {
		val token = readChar()
		require(result.put(token, predicate()) == null) { "Duplicate predicate token '$token'" }
	}
	return result
}

internal fun PatternOutput.predicate(value: PatternPredicateDefinition) {
	string(value.serializable().type)
	string(value.name)
	map(value.properties) { property(it) }
	list(value.facts) { string(it) }
}

internal fun PatternInput.predicate(): PatternPredicateDefinition = PatternPredicateDefinition(string(), string(), map { property() }, list { string() }).serializable()

/** The only open-ended part of the AST is an addon's MapCodec input. Retain JavaOps scalar types. */
private enum class Property { STRING, INT, FALSE, TRUE, MAP, LIST, LONG, DOUBLE, FLOAT, BYTE, SHORT, DECIMAL, BIG_INTEGER }

private fun PatternOutput.property(value: Any?): Unit = nested {
	when (value) {
		is String -> {
			tag(Property.STRING)
			string(value)
		}

		is Int -> {
			tag(Property.INT)
			signed(value)
		}

		is Boolean -> tag(if (value) Property.TRUE else Property.FALSE)

		is Map<*, *> -> {
			tag(Property.MAP)
			count(value.size)
			for ((key, child) in value) {
				require(key is String) { "Expected a string predicate property key" }
				string(key)
				property(child)
			}
		}

		is List<*> -> {
			tag(Property.LIST)
			list(value) { property(it) }
		}

		is Long -> {
			tag(Property.LONG)
			writeLong(value)
		}

		is Double -> {
			tag(Property.DOUBLE)
			writeDouble(value)
		}

		is Float -> {
			tag(Property.FLOAT)
			writeFloat(value)
		}

		is Byte -> {
			tag(Property.BYTE)
			writeByte(value.toInt())
		}

		is Short -> {
			tag(Property.SHORT)
			writeShort(value.toInt())
		}

		is BigDecimal -> {
			tag(Property.DECIMAL)
			string(value.toString())
		}

		is BigInteger -> {
			tag(Property.BIG_INTEGER)
			string(value.toString())
		}

		else -> throw IllegalArgumentException("Unsupported predicate property type: ${value?.javaClass?.name}")
	}
}

private fun PatternInput.property(): Any = nested {
	when (tag(Property.entries)) {
		Property.STRING -> string()
		Property.INT -> signed()
		Property.TRUE -> true
		Property.FALSE -> false
		Property.MAP -> map { property() }
		Property.LIST -> list { property() }
		Property.LONG -> readLong()
		Property.DOUBLE -> readDouble()
		Property.FLOAT -> readFloat()
		Property.BYTE -> readByte()
		Property.SHORT -> readShort()
		Property.DECIMAL -> BigDecimal(string())
		Property.BIG_INTEGER -> BigInteger(string())
	}
}
