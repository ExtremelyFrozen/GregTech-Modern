package com.modularmc.gtpm.data.pattern.json

import com.modularmc.gtpm.api.multiblock.pattern.model.PatternPredicateDefinition

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import it.unimi.dsi.fastutil.chars.Char2ObjectLinkedOpenHashMap
import it.unimi.dsi.fastutil.chars.Char2ObjectMap
import it.unimi.dsi.fastutil.chars.Char2ObjectMaps
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap
import it.unimi.dsi.fastutil.objects.Object2ObjectMap
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps
import it.unimi.dsi.fastutil.objects.ObjectList
import it.unimi.dsi.fastutil.objects.ObjectLists

/** Only the built-in shorthand is translated here. Addon payloads are the original MapCodec fields. */
internal object PatternPredicateJson {
	private val singleFields = mapOf("block" to "ids", "frame" to "materials", "fluids" to "fluids", "block_tag" to "tag", "fluid_tag" to "tag", "rotor_holder" to "tier", "controller" to "machine", "parameter" to "parameter")
	private val limits = mapOf("min" to "minCount", "max" to "maxCount", "layerMin" to "minCountByLayer", "layerMax" to "maxCountByLayer", "preview" to "previewCount")
	private val limitKeys = limits.entries.associate { (key, value) -> value to key }

	fun predicates(element: JsonElement?, path: String): Char2ObjectMap<PatternPredicateDefinition> {
		if (element == null) return Char2ObjectMaps.emptyMap()
		val obj = element.fields(path)
		val result = Char2ObjectLinkedOpenHashMap<PatternPredicateDefinition>(obj.size())
		for ((token, item) in obj.entrySet()) {
			require(token.length == 1) { "Expected one predicate character at $path.$token" }
			result[token[0]] = decode(item, "$path.$token")
		}
		return result
	}

	fun decode(element: JsonElement, path: String): PatternPredicateDefinition {
		val meta = if (element.isJsonObject && element.asJsonObject.has("is")) element.fields(path, "is", "name", "facts") else null
		val tag = meta?.get("is") ?: element
		val name = meta?.get("name")?.text("$path.name").orEmpty()
		val facts = facts(meta?.get("facts"), "$path.facts")
		if (tag.isJsonPrimitive) return PatternPredicateDefinition(typeId(tag.text(path)), name, Object2ObjectMaps.emptyMap(), facts).serializable()
		val (key, value) = tag.tagged(path)
		val props = properties(key, value, "$path.$key")
		return PatternPredicateDefinition(typeId(key), name, props, facts).serializable()
	}

	private fun typeId(key: String): String = when (key) {
		"concat" -> "gtpm:concatenated"
		"limit" -> "gtpm:restricted"
		"parameter" -> key
		else -> if (':' in key) key else "gtpm:$key"
	}

	private fun facts(element: JsonElement?, path: String): ObjectList<String> = when {
		element == null -> ObjectLists.emptyList()
		element.isJsonPrimitive -> ObjectLists.singleton(element.text(path))
		else -> element.items(path, JsonElement::text)
	}

	private fun properties(key: String, value: JsonElement, path: String): Object2ObjectMap<String, Any> {
		val field = singleFields[key]
		if (field != null && !value.isJsonObject) return Object2ObjectMaps.singleton(field, raw(value, path))
		return when (key) {
			"concat" -> Object2ObjectMaps.singleton("predicates", value.items(path, ::nested))
			"data_hatch_or" -> Object2ObjectMaps.singleton("alternative", nested(value, path))
			"all_of" -> Object2ObjectMaps.singleton("items", value.items(path, ::nested))
			"not" -> Object2ObjectMaps.singleton("item", nested(value, path))
			"one_of", "any_of" -> alternatives(value, path)
			"limit" -> rule(value, path, false)
			"part" -> if (value.isJsonArray) Object2ObjectMaps.singleton("parts", value.items(path) { item, at -> rule(item, at, true) }) else rule(value, path, true)
			else -> value.entries(path, ::raw)
		}
	}

	/** Nested StructurePredicate.CODEC dispatch expects a fully qualified type inside the JavaOps map. */
	private fun nested(element: JsonElement, path: String): Object2ObjectMap<String, Any> {
		val definition = decode(element, path)
		val result = Object2ObjectLinkedOpenHashMap(definition.properties)
		result["type"] = definition.type
		if (definition.name.isNotEmpty()) result["name"] = definition.name
		if (definition.facts.isNotEmpty()) result["facts"] = definition.facts
		return result
	}

	private fun alternatives(value: JsonElement, path: String): Object2ObjectMap<String, Any> {
		val data = value.fields(path, "choices", "selection", "priority")
		val out = Object2ObjectLinkedOpenHashMap<String, Any>()
		out["alternatives"] = data.required("choices", path).items("$path.choices") { item, at ->
			val choice = item.fields(at, "id", "test", "facts")
			val entry = Object2ObjectLinkedOpenHashMap<String, Any>()
			entry["id"] = choice.required("id", at).text("$at.id")
			entry["predicate"] = nested(choice.required("test", at), "$at.test")
			choice["facts"]?.let { entry["facts"] = facts(it, "$at.facts") }
			entry
		}
		data["selection"]?.let { out["selection"] = it.text("$path.selection") }
		data["priority"]?.let { out["priority"] = it.items("$path.priority", JsonElement::text) }
		return out
	}

	private fun rule(value: JsonElement, path: String, part: Boolean): Object2ObjectMap<String, Any> {
		if (part && value.isJsonPrimitive) return Object2ObjectMaps.singleton("abilities", value.text(path))
		val rule = value.fields(path)
		val out = Object2ObjectLinkedOpenHashMap<String, Any>(rule.size() + 1)
		for ((name, item) in rule.entrySet()) {
			when {
				part && name == "ability" -> out["abilities"] = raw(item, "$path.ability")

				!part && name == "of" -> out["predicate"] = nested(item, "$path.of")

				name == "count" -> {
					require(!rule.has("min") && !rule.has("max")) { "Conflicting count bounds at $path" }
					val count = raw(item, "$path.count")
					out["minCount"] = count
					out["maxCount"] = count
				}

				name in limits -> out[limits.getValue(name)] = raw(item, "$path.$name")

				(part && name in partFields) || (!part && name == "tooltips") -> out[name] = raw(item, "$path.$name")

				else -> throw IllegalArgumentException("Unknown rule field '$name' at $path")
			}
		}
		val required = if (part) "abilities" else "predicate"
		require(required in out) { "Missing $required at $path" }
		return out
	}

	private val partFields = setOf("io", "tiers", "allowedTiers", "facing")

	private fun raw(value: JsonElement, path: String): Any = when {
		value.isJsonArray -> value.items(path, ::raw)
		value.isJsonObject -> value.entries(path, ::raw)
		value.isJsonNull -> throw IllegalArgumentException("Null predicate property at $path")
		value.asJsonPrimitive.isBoolean -> value.asBoolean
		value.asJsonPrimitive.isNumber -> value.asString.let { it.toIntOrNull() ?: it.toLongOrNull() ?: it.toBigDecimal() }
		else -> value.asString
	}

	fun encode(definition: PatternPredicateDefinition): JsonElement {
		val type = definition.serializable().type.removePrefix("gtpm:")
		val props = definition.properties
		val field = singleFields[type]
		val test = when {
			props.isEmpty() -> JsonPrimitive(type)
			field != null && props.size == 1 && field in props -> tagged(type, json(props.getValue(field)))
			type == "concatenated" -> tagged("concat", arrayOfValues(props["predicates"] as List<*>, ::nestedJson))
			type == "data_hatch_or" -> tagged(type, nestedJson(props["alternative"]))
			type == "all_of" -> tagged(type, arrayOfValues(props["items"] as List<*>, ::nestedJson))
			type == "not" -> tagged(type, nestedJson(props["item"]))
			type == "one_of" || type == "any_of" -> tagged(type, alternativesJson(props))
			type == "restricted" -> tagged("limit", ruleJson(props))
			type == "part" && "parts" in props -> tagged(type, arrayOfValues(props["parts"] as List<*>) { ruleJson(it as Map<*, *>) })
			type == "part" -> tagged(type, ruleJson(props))
			else -> tagged(type, json(props))
		}
		if (definition.name.isEmpty() && definition.facts.isEmpty()) return test
		return tagged("is", test).apply {
			if (definition.name.isNotEmpty()) addProperty("name", definition.name)
			if (definition.facts.isNotEmpty()) add("facts", factsJson(definition.facts))
		}
	}

	private fun factsJson(facts: List<*>): JsonElement = if (facts.size == 1) json(facts.first()) else json(facts)

	private fun nestedJson(value: Any?): JsonElement {
		require(value is Map<*, *>) { "Expected a nested predicate" }
		val properties = Object2ObjectLinkedOpenHashMap<String, Any>()
		for ((key, field) in value) {
			if (key != "type" && key != "name" && key != "facts") properties[key as String] = requireNotNull(field)
		}
		val facts = (value["facts"] as? List<*>)?.map { it as String }.orEmpty()
		return encode(PatternPredicateDefinition(value["type"] as String, value["name"] as? String ?: "", properties, facts))
	}

	private fun alternativesJson(props: Map<String, Any>) = JsonObject().apply {
		add(
			"choices",
			arrayOfValues(props["alternatives"] as List<*>) { item ->
				val choice = item as Map<*, *>
				JsonObject().apply {
					addProperty("id", choice["id"] as String)
					add("test", nestedJson(choice["predicate"]))
					(choice["facts"] as? List<*>)?.let { add("facts", factsJson(it)) }
				}
			},
		)
		props["selection"]?.let { add("selection", json(it)) }
		props["priority"]?.let { add("priority", json(it)) }
	}

	private fun ruleJson(props: Map<*, *>): JsonElement {
		if (props.size == 1 && props["abilities"] is String) return json(props["abilities"])
		val exact = props["minCount"] != null && props["minCount"] == props["maxCount"]
		return JsonObject().apply {
			for ((key, value) in props) {
				require(key is String)
				when {
					key == "abilities" -> add("ability", json(value))
					key == "predicate" -> add("of", nestedJson(value))
					exact && key == "minCount" -> add("count", json(value))
					!exact || key != "maxCount" -> add(limitKeys[key] ?: key, json(value))
				}
			}
		}
	}

	private fun json(value: Any?): JsonElement = when (value) {
		is String -> JsonPrimitive(value)
		is Number -> JsonPrimitive(value)
		is Boolean -> JsonPrimitive(value)
		is Map<*, *> -> JsonObject().apply { for ((name, item) in value) add(name as String, json(item)) }
		is List<*> -> arrayOfValues(value, ::json)
		else -> throw IllegalArgumentException("Unsupported predicate property type: ${value?.javaClass?.name}")
	}
}
