package com.modularmc.gtpm.data.pattern.json

import com.modularmc.gtpm.api.multiblock.pattern.model.*
import com.modularmc.gtpm.api.multiblock.pattern.model.PatternNode.Argument
import com.modularmc.gtpm.api.multiblock.pattern.model.PatternNode.Repeat.Count
import com.modularmc.gtpm.api.multiblock.pattern.model.module.PatternModule
import com.modularmc.gtpm.api.multiblock.pattern.model.module.PatternModuleSlot

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import it.unimi.dsi.fastutil.objects.ObjectLists

internal object PatternNodeJson {
	fun decode(element: JsonElement, path: String): PatternNode {
		if (element.isJsonArray) return PatternNode.Sequence(PatternDirection.FRONT, element.items(path, ::decode))
		val (tag, payload) = element.tagged(path)
		val at = "$path.$tag"
		return when (tag) {
			"fixed" -> PatternNode.Fixed(payload.items(at) { layer, index -> layer.items(index, JsonElement::text) })

			// A sequence of units has one descriptor per slice. A single multi-layer Fixed has only one.
			"slices" -> PatternNode.Sequence(
				PatternDirection.FRONT,
				payload.items<PatternNode>(at) { layer, index -> PatternNode.Fixed(ObjectLists.singleton(layer.items(index, JsonElement::text))) },
			)

			"repeat" -> repeat(payload, at)

			"use" -> reference(payload, at)

			"choice" -> {
				val obj = payload.fields(at, "id", "choices", "priority")
				val alternatives = obj.required("choices", at).items("$at.choices") { item, key ->
					val (id, node) = item.tagged(key)
					PatternNode.Choice.Alternative(id, decode(node, "$key.$id"))
				}
				PatternNode.Choice(obj.required("id", at).text("$at.id"), alternatives, obj["priority"].items("$at.priority", JsonElement::text))
			}

			"placed" -> {
				val obj = payload.fields(at, "body", "at")
				PatternNode.Placed(decode(obj.required("body", at), "$at.body"), obj.required("at", at).offset("$at.at"))
			}

			"assembly" -> {
				val obj = payload.fields(at, "root", "slots")
				PatternNode.Assembly(reference(obj.required("root", at), "$at.root"), obj["slots"].items("$at.slots", ::slot))
			}

			else -> {
				val axis = PatternDirection.entries.firstOrNull { it.name.equals(tag, true) } ?: throw IllegalArgumentException("Unknown pattern node '$tag' at $path")
				PatternNode.Sequence(axis, payload.items(at, ::decode))
			}
		}
	}

	fun encode(node: PatternNode): JsonElement = when (node) {
		is PatternNode.Fixed -> tagged("fixed", arrayOfValues(node.layers) { layer -> arrayOfValues(layer, ::JsonPrimitive) })

		is PatternNode.Sequence -> when {
			node.axis != PatternDirection.FRONT -> tagged(node.axis.name.lowercase(), arrayOfValues(node.children, ::encode))

			node.children.isNotEmpty() && node.children.all { it is PatternNode.Fixed && it.layers.size == 1 } ->
				tagged("slices", arrayOfValues(node.children) { arrayOfValues((it as PatternNode.Fixed).layers.first(), ::JsonPrimitive) })

			else -> arrayOfValues(node.children, ::encode)
		}

		is PatternNode.Repeat -> tagged("repeat", repeat(node))

		is PatternNode.Fragment -> tagged("use", reference(node))

		is PatternNode.Choice -> tagged(
			"choice",
			JsonObject().apply {
				addProperty("id", node.id)
				add("choices", arrayOfValues(node.alternatives) { tagged(it.id, encode(it.node)) })
				putList("priority", node.priority, ::JsonPrimitive)
			},
		)

		is PatternNode.Placed -> tagged(
			"placed",
			JsonObject().apply {
				add("at", node.offset.json())
				add("body", encode(node.body))
			},
		)

		is PatternNode.Assembly -> tagged(
			"assembly",
			JsonObject().apply {
				add("root", reference(node.root))
				putList("slots", node.slots, ::slot)
			},
		)
	}

	private inline fun <T> argument(element: JsonElement, path: String, literal: (JsonElement, String) -> T): Argument<T> =
		if (element.isJsonPrimitive && element.asJsonPrimitive.isString && element.asString.startsWith('$')) Argument.Reference(element.asString.substring(1)) else Argument.Constant(literal(element, path))

	private inline fun <T> argument(value: Argument<T>, literal: (T) -> JsonElement): JsonElement = when (value) {
		is Argument.Constant -> literal(value.value)
		is Argument.Reference -> JsonPrimitive("$${value.name}")
	}

	private fun repeat(element: JsonElement, path: String): PatternNode.Repeat {
		val obj = element.fields(path, "id", "axis", "negative", "min", "max", "count", "body")
		val count = obj["count"]
		val rule = when {
			count == null -> Count.Auto

			count.isJsonObject && count.asJsonObject.has("dim") -> {
				val dim = count.fields("$path.count", "dim", "offset", "div")
				Count.Dimension(dim["dim"].text("$path.count.dim"), dim["offset"]?.int("$path.count.offset") ?: 0, dim["div"]?.int("$path.count.div") ?: 1)
			}

			else -> Count.Expression(PatternExpressionJson.decode(count, "$path.count"))
		}
		return PatternNode.Repeat(
			obj.required("id", path).text("$path.id"),
			obj["axis"]?.let { argument(it, "$path.axis", JsonElement::direction) } ?: Argument.Constant(PatternDirection.FRONT),
			if (obj["negative"]?.bool("$path.negative") == true) PatternRepeatDirection.NEGATIVE else PatternRepeatDirection.POSITIVE,
			obj["min"]?.let { argument(it, "$path.min", JsonElement::int) } ?: Argument.Constant(0),
			argument(obj.required("max", path), "$path.max", JsonElement::int),
			decode(obj.required("body", path), "$path.body"),
			rule,
		)
	}

	private fun repeat(node: PatternNode.Repeat) = JsonObject().apply {
		addProperty("id", node.id)
		if (node.axis != Argument.Constant(PatternDirection.FRONT)) add("axis", argument(node.axis, PatternDirection::json))
		if (node.direction == PatternRepeatDirection.NEGATIVE) addProperty("negative", true)
		if (node.minimum != Argument.Constant(0)) add("min", argument(node.minimum, ::JsonPrimitive))
		add("max", argument(node.maximum, ::JsonPrimitive))
		when (val count = node.count) {
			Count.Auto -> Unit

			is Count.Dimension -> add(
				"count",
				JsonObject().apply {
					addProperty("dim", count.parameter)
					if (count.offset != 0) addProperty("offset", count.offset)
					if (count.divisor != 1) addProperty("div", count.divisor)
				},
			)

			is Count.Expression -> add("count", PatternExpressionJson.encode(count.expression))
		}
		add("body", encode(node.body))
	}

	private fun reference(element: JsonElement, path: String): PatternNode.Fragment {
		if (element.isJsonPrimitive) return PatternNode.Fragment(element.text(path), emptyMap())
		val (id, bindings) = element.tagged(path)
		return PatternNode.Fragment(id, bindings.entries("$path.$id", ::binding))
	}

	private fun reference(value: PatternNode.Fragment): JsonElement = if (value.bindings.isEmpty()) {
		JsonPrimitive(value.id)
	} else {
		JsonObject().apply { putMap(value.id, value.bindings, ::binding) }
	}

	private fun binding(element: JsonElement, path: String): PatternBinding {
		if (element.isJsonPrimitive) return if (element.asJsonPrimitive.isNumber) PatternBinding.IntegerValue(element.int(path)) else PatternBinding.Token(element.text(path))
		val (tag, value) = element.tagged(path)
		return when (tag) {
			"ref" -> PatternBinding.Predicate(value.text("$path.ref"))
			"predicate" -> PatternBinding.Predicate(PatternPredicateJson.decode(value, "$path.predicate"))
			"expr" -> PatternBinding.IntegerExpression(PatternExpressionJson.decode(value, "$path.expr"))
			"dir" -> PatternBinding.Direction(value.direction("$path.dir"))
			"fragment" -> PatternBinding.Fragment(value.text("$path.fragment"))
			else -> throw IllegalArgumentException("Unknown binding '$tag' at $path")
		}
	}

	private fun binding(value: PatternBinding): JsonElement = when (value) {
		is PatternBinding.Token -> JsonPrimitive(value.value)
		is PatternBinding.Predicate -> value.definition?.let { tagged("predicate", PatternPredicateJson.encode(it)) } ?: tagged("ref", JsonPrimitive(value.value))
		is PatternBinding.IntegerValue -> JsonPrimitive(value.value)
		is PatternBinding.IntegerExpression -> tagged("expr", PatternExpressionJson.encode(value.expression))
		is PatternBinding.Direction -> tagged("dir", value.value.json())
		is PatternBinding.Fragment -> tagged("fragment", JsonPrimitive(value.value))
	}

	private fun slot(element: JsonElement, path: String): PatternModuleSlot {
		val (tag, data) = element.tagged(path)
		val obj = when (tag) {
			"one", "optional" -> data.fields(path, "id", "host", "fragment", "in", "out", "args", "slots")
			"chain" -> data.fields(path, "id", "host", "fragment", "in", "out", "args", "slots", "min", "max", "backtrack")
			"choice" -> data.fields(path, "id", "host", "choices", "priority")
			else -> throw IllegalArgumentException("Unknown module slot '$tag' at $path")
		}
		val id = obj.required("id", path).text("$path.id")
		val host = obj.required("host", path).text("$path.host")
		return when (tag) {
			"one" -> PatternModuleSlot.One(id, host, module(obj, path))

			"optional" -> PatternModuleSlot.Optional(id, host, module(obj, path))

			"chain" -> PatternModuleSlot.Chain(id, host, module(obj, path), obj["min"]?.int("$path.min") ?: 0, obj.required("max", path).int("$path.max"), obj["backtrack"]?.bool("$path.backtrack") ?: true)

			else -> {
				val alternatives = obj.required("choices", path).items("$path.choices") { item, at ->
					val (name, target) = item.tagged(at)
					PatternModuleSlot.OrderedChoice.Alternative(name, module(target.fields(at, "fragment", "in", "out", "args", "slots"), at))
				}
				PatternModuleSlot.OrderedChoice(id, host, alternatives, obj["priority"].items("$path.priority", JsonElement::text))
			}
		}
	}

	private fun module(obj: JsonObject, path: String): PatternModule = PatternModule(
		obj.required("fragment", path).text("$path.fragment"),
		obj.required("in", path).text("$path.in"),
		obj["out"]?.text("$path.out").orEmpty(),
		obj["args"].entries("$path.args", ::binding),
		obj["slots"].items("$path.slots", ::slot),
	)

	private fun slot(value: PatternModuleSlot): JsonObject {
		val obj = JsonObject()
		obj.addProperty("id", value.id)
		obj.addProperty("host", value.hostPort)
		return when (value) {
			is PatternModuleSlot.One -> tagged("one", obj.module(value.module))

			is PatternModuleSlot.Optional -> tagged("optional", obj.module(value.module))

			is PatternModuleSlot.Chain -> {
				if (value.minimum != 0) obj.addProperty("min", value.minimum)
				obj.addProperty("max", value.maximum)
				if (!value.backtrack) obj.addProperty("backtrack", false)
				tagged("chain", obj.module(value.module))
			}

			is PatternModuleSlot.OrderedChoice -> {
				obj.add("choices", arrayOfValues(value.alternatives) { tagged(it.id, JsonObject().module(it.module)) })
				obj.putList("priority", value.priority, ::JsonPrimitive)
				tagged("choice", obj)
			}
		}
	}

	private fun JsonObject.module(value: PatternModule): JsonObject = apply {
		addProperty("fragment", value.fragment)
		addProperty("in", value.input)
		if (value.output.isNotEmpty()) addProperty("out", value.output)
		putMap("args", value.bindings, ::binding)
		putList("slots", value.children, ::slot)
	}
}
