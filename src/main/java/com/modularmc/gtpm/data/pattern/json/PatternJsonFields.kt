package com.modularmc.gtpm.data.pattern.json

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap
import it.unimi.dsi.fastutil.objects.Object2ObjectMap
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import it.unimi.dsi.fastutil.objects.ObjectList
import it.unimi.dsi.fastutil.objects.ObjectLists

internal fun JsonElement.fields(path: String, vararg allowed: String): JsonObject {
	require(isJsonObject) { "Expected object at $path" }
	val obj = asJsonObject
	if (allowed.isNotEmpty()) {
		for (key in obj.keySet()) require(key in allowed) { "Unknown field '$key' at $path" }
	}
	return obj
}

internal fun JsonElement.tagged(path: String): Map.Entry<String, JsonElement> {
	val obj = fields(path)
	require(obj.size() == 1) { "Expected a single type key at $path" }
	return obj.entrySet().first()
}

internal fun JsonObject.required(key: String, path: String): JsonElement = get(key) ?: throw IllegalArgumentException("Missing $path.$key")

internal fun JsonElement.text(path: String): String {
	require(isJsonPrimitive && asJsonPrimitive.isString) { "Expected string at $path" }
	return asString
}

internal fun JsonElement.int(path: String): Int {
	require(isJsonPrimitive && asJsonPrimitive.isNumber) { "Expected integer at $path" }
	return asString.toIntOrNull() ?: throw IllegalArgumentException("Expected a 32-bit integer at $path")
}

internal fun JsonElement.bool(path: String): Boolean {
	require(isJsonPrimitive && asJsonPrimitive.isBoolean) { "Expected boolean at $path" }
	return asBoolean
}

internal fun JsonElement.array(path: String, length: Int? = null): JsonArray {
	require(isJsonArray) { "Expected array at $path" }
	require(length == null || asJsonArray.size() == length) { "Expected $length values at $path" }
	return asJsonArray
}

internal inline fun <T> JsonElement?.items(path: String, parse: (JsonElement, String) -> T): ObjectList<T> {
	if (this == null) return ObjectLists.emptyList()
	val items = array(path)
	val result = ObjectArrayList<T>(items.size())
	items.forEachIndexed { index, item -> result.add(parse(item, "$path[$index]")) }
	return result
}

internal inline fun <T> JsonElement?.entries(path: String, parse: (JsonElement, String) -> T): Object2ObjectMap<String, T> {
	if (this == null) return Object2ObjectMaps.emptyMap()
	val obj = fields(path)
	val result = Object2ObjectLinkedOpenHashMap<String, T>(obj.size())
	for ((name, item) in obj.entrySet()) result[name] = parse(item, "$path.$name")
	return result
}

internal fun tagged(type: String, value: JsonElement): JsonObject = JsonObject().apply { add(type, value) }

internal inline fun <T> arrayOfValues(values: Iterable<T>, encode: (T) -> JsonElement) = JsonArray().apply {
	for (value in values) add(encode(value))
}

internal inline fun <T> JsonObject.putList(name: String, values: List<T>, encode: (T) -> JsonElement) {
	if (values.isNotEmpty()) add(name, arrayOfValues(values, encode))
}

internal inline fun <T> JsonObject.putMap(name: String, values: Map<*, T>, encode: (T) -> JsonElement) {
	if (values.isEmpty()) return
	val obj = JsonObject()
	for ((key, value) in values) obj.add(key.toString(), encode(value))
	add(name, obj)
}
