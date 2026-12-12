package com.modularmc.gtpm.data.pattern.json

import com.modularmc.gtpm.api.multiblock.pattern.layout.PatternAxis
import com.modularmc.gtpm.api.multiblock.pattern.model.*
import com.modularmc.gtpm.api.multiblock.pattern.model.PatternConstraint.Scope
import com.modularmc.gtpm.api.multiblock.pattern.model.PatternOrigin.Offset
import com.modularmc.gtpm.api.multiblock.pattern.model.measurement.PatternMeasurement
import com.modularmc.gtpm.api.multiblock.pattern.model.module.PatternPortBoundary
import com.modularmc.gtpm.data.pattern.PatternFiles
import com.modularmc.gtpm.data.pattern.StructurePatternKey

import com.google.gson.*
import it.unimi.dsi.fastutil.objects.Object2ObjectMap

import java.io.IOException
import java.nio.file.Path

/** JSON is a human-editable projection of the JVM model. Only the resource key carries identity. */
object PatternJsonCodec {
	private val gson = GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create()
	private val zero = Offset(0, 0, 0)

	@JvmStatic
	@Throws(IOException::class)
	fun read(file: Path, key: StructurePatternKey): PatternDefinition = try {
		decode(key, PatternFiles.read(file, PatternFiles.MAX_BYTES))
	} catch (e: IOException) {
		throw IOException("Failed to read JSON structure at $file: ${e.message}", e)
	}

	internal fun decode(key: StructurePatternKey, bytes: ByteArray): PatternDefinition = try {
		decode(key, JsonParser.parseString(bytes.decodeToString(throwOnInvalidSequence = true)))
	} catch (e: JsonParseException) {
		throw IOException("Malformed JSON for $key: ${e.message}", e)
	} catch (e: IllegalArgumentException) {
		throw IOException("Invalid JSON structure $key: ${e.message}", e)
	}

	@JvmStatic
	@Throws(IOException::class)
	fun write(file: Path, definition: PatternDefinition) {
		val bytes = (gson.toJson(encode(definition)) + "\n").encodeToByteArray()
		if (bytes.size > PatternFiles.MAX_BYTES) throw IOException("Structure JSON exceeds ${PatternFiles.MAX_BYTES} bytes at $file")
		PatternFiles.write(file, bytes)
	}

	@JvmStatic
	fun decode(key: StructurePatternKey, input: JsonElement): PatternDefinition {
		val root = input.fields("$", "axes", "mirror", "extended", "origin", "params", "fragments", "where", "body", "constraints", "measure", "size")
		val axes = root["axes"]?.array("$.axes", 3)?.let {
			PatternAxes(it[0].direction("$.axes[0]"), it[1].direction("$.axes[1]"), it[2].direction("$.axes[2]"))
		} ?: PatternAxes.defaults()
		val params = root["params"].entries("$.params", ::parameter)
		return PatternDefinition(
			key, axes,
			PatternOrientation(root["mirror"]?.bool("$.mirror") ?: false, root["extended"]?.bool("$.extended") ?: false),
			origin(root["origin"]), params, root["fragments"].entries("$.fragments", ::fragment),
			PatternPredicateJson.predicates(root["where"], "$.where"),
			PatternNodeJson.decode(root.required("body", "$"), "$.body"),
			root["constraints"].items("$.constraints", ::constraint),
			root["measure"].items("$.measure") { item, path -> measurement(item, path, params) },
			root["size"].items("$.size", PatternExpressionJson::size),
		)
	}

	@JvmStatic
	fun encode(definition: PatternDefinition): JsonObject = JsonObject().apply {
		val axes = definition.axes
		if (axes != PatternAxes.defaults()) add("axes", arrayOfValues(listOf(axes.depth, axes.height, axes.width)) { it.json() })
		if (definition.orientation.allowMirror) addProperty("mirror", true)
		if (definition.orientation.allowExtendedFacing) addProperty("extended", true)
		if (definition.origin != PatternOrigin.controller()) add("origin", origin(definition.origin))
		putMap("params", definition.parameters, ::parameter)
		putList("measure", definition.measurements) { measurement(it, definition.parameters) }
		putList("size", definition.sizeConstraints, PatternExpressionJson::size)
		putMap("fragments", definition.fragments, ::fragment)
		putMap("where", definition.predicates, PatternPredicateJson::encode)
		add("body", PatternNodeJson.encode(definition.body))
		putList("constraints", definition.constraints, ::constraint)
	}

	private fun origin(element: JsonElement?): PatternOrigin = when {
		element == null -> PatternOrigin.controller()

		element.isJsonPrimitive -> PatternOrigin(element.text("$.origin"), zero)

		element.isJsonArray -> PatternOrigin("offset", element.offset("$.origin"))

		else -> {
			val origin = element.fields("$.origin", "token", "offset")
			PatternOrigin(origin.required("token", "$.origin").text("$.origin.token"), origin.required("offset", "$.origin").offset("$.origin.offset"))
		}
	}

	private fun origin(value: PatternOrigin): JsonElement = when {
		value.token == "offset" -> value.offset.json()

		value.offset == zero -> JsonPrimitive(value.token)

		else -> JsonObject().apply {
			addProperty("token", value.token)
			add("offset", value.offset.json())
		}
	}

	private fun parameter(element: JsonElement, path: String): PatternParameter {
		if (element.isJsonArray) {
			val range = element.array(path, 2)
			return PatternParameter.IntegerRange(range[0].int("$path[0]"), range[1].int("$path[1]"))
		}
		return when (val kind = element.text(path)) {
			"token" -> PatternParameter.Token()
			"predicate" -> PatternParameter.Predicate()
			"dir" -> PatternParameter.Direction()
			"fragment" -> PatternParameter.Fragment()
			else -> throw IllegalArgumentException("Unknown parameter '$kind' at $path")
		}
	}

	private fun parameter(value: PatternParameter): JsonElement = when (value) {
		is PatternParameter.Token -> JsonPrimitive("token")
		is PatternParameter.Predicate -> JsonPrimitive("predicate")
		is PatternParameter.Direction -> JsonPrimitive("dir")
		is PatternParameter.Fragment -> JsonPrimitive("fragment")
		is PatternParameter.IntegerRange -> range(value.minimum, value.maximum)
	}

	private fun range(min: Int, max: Int) = JsonArray(2).apply {
		add(min)
		add(max)
	}

	private fun fragment(element: JsonElement, path: String): PatternFragment {
		val obj = element.fields(path, "params", "anchors", "ports", "where", "body")
		return PatternFragment(
			obj["params"].entries("$path.params", ::parameter),
			obj["anchors"].entries("$path.anchors", JsonElement::offset),
			obj["ports"].entries("$path.ports", ::port),
			PatternNodeJson.decode(obj.required("body", path), "$path.body"),
			PatternPredicateJson.predicates(obj["where"], "$path.where"),
		)
	}

	private fun fragment(fragment: PatternFragment) = JsonObject().apply {
		putMap("params", fragment.parameters, ::parameter)
		putMap("anchors", fragment.anchors) { it.json() }
		putMap("ports", fragment.ports, ::port)
		putMap("where", fragment.predicates, PatternPredicateJson::encode)
		add("body", PatternNodeJson.encode(fragment.body))
	}

	private fun port(element: JsonElement, path: String): PatternFragment.Port {
		val obj = element.fields(path, "at", "dir", "up", "boundary")
		val direction = obj.required("dir", path).direction("$path.dir")
		val up = obj["up"]?.direction("$path.up") ?: if (direction.isHeight()) PatternDirection.FRONT else PatternDirection.UP
		val boundary = obj["boundary"]?.let {
			val (side, axis) = it.tagged("$path.boundary")
			PatternPortBoundary(PatternAxis.valueOf(axis.text("$path.boundary.$side").uppercase()), PatternPortBoundary.Side.valueOf(side.uppercase()))
		}
		return PatternFragment.Port(obj["at"]?.offset("$path.at") ?: zero, direction, up, boundary)
	}

	private fun port(value: PatternFragment.Port) = JsonObject().apply {
		if (value.offset != zero) add("at", value.offset.json())
		add("dir", value.direction.json())
		val defaultUp = if (value.direction.isHeight()) PatternDirection.FRONT else PatternDirection.UP
		if (value.up != defaultUp) add("up", value.up.json())
		value.boundary?.let { add("boundary", tagged(it.side.name.lowercase(), JsonPrimitive(it.axis.name.lowercase()))) }
	}

	private fun measurement(element: JsonElement, path: String, params: Object2ObjectMap<String, PatternParameter>): PatternMeasurement {
		val obj = element.fields(path, "id", "param", "at", "dir", "range", "until")
		val name = obj.required("param", path).text("$path.param")
		val range = obj["range"]?.let { parameter(it, "$path.range") } ?: params[name]
		require(range is PatternParameter.IntegerRange) { "Expected measurement range for '$name' at $path" }
		return PatternMeasurement(
			obj["id"]?.text("$path.id") ?: name,
			name,
			obj["at"]?.offset("$path.at") ?: zero,
			obj.required("dir", path).direction("$path.dir"),
			range.minimum,
			range.maximum,
			PatternPredicateJson.decode(obj.required("until", path), "$path.until"),
		)
	}

	private fun measurement(value: PatternMeasurement, params: Object2ObjectMap<String, PatternParameter>) = JsonObject().apply {
		if (value.id != value.parameter) addProperty("id", value.id)
		addProperty("param", value.parameter)
		if (value.start != zero) add("at", value.start.json())
		add("dir", value.direction.json())
		if (params[value.parameter] != PatternParameter.IntegerRange(value.minimum, value.maximum)) add("range", range(value.minimum, value.maximum))
		add("until", PatternPredicateJson.encode(value.boundary))
	}

	private fun constraint(element: JsonElement, path: String): PatternConstraint.Count {
		val obj = element.fields(path, "fact", "scope", "min", "max", "message")
		val name = obj["scope"]?.text("$path.scope") ?: "all"
		val scope = when {
			name == "all" -> Scope.All
			name.startsWith("fragment:") -> Scope.Fragment(name.substringAfter(':'))
			name.startsWith("node:") -> Scope.Node(name.substringAfter(':'))
			name.startsWith("repeat:") -> Scope.Repeat(name.substringAfter(':'))
			else -> throw IllegalArgumentException("Unknown scope '$name' at $path.scope")
		}
		return PatternConstraint.Count(obj.required("fact", path).text("$path.fact"), scope, obj["min"]?.int("$path.min") ?: 0, obj["max"]?.int("$path.max") ?: Int.MAX_VALUE, obj["message"]?.text("$path.message").orEmpty())
	}

	private fun constraint(value: PatternConstraint): JsonObject = JsonObject().apply {
		require(value is PatternConstraint.Count)
		addProperty("fact", value.fact)
		when (val scope = value.scope) {
			Scope.All -> Unit
			is Scope.Fragment -> addProperty("scope", "fragment:${scope.id}")
			is Scope.Node -> addProperty("scope", "node:${scope.id}")
			is Scope.Repeat -> addProperty("scope", "repeat:${scope.id}")
		}
		if (value.minimum != 0) addProperty("min", value.minimum)
		if (value.maximum != Int.MAX_VALUE) addProperty("max", value.maximum)
		if (value.message.isNotEmpty()) addProperty("message", value.message)
	}
}

internal fun JsonElement.direction(path: String): PatternDirection {
	val name = text(path)
	return PatternDirection.entries.firstOrNull { it.name.equals(name, true) } ?: throw IllegalArgumentException("Unknown direction '$name' at $path")
}

internal fun PatternDirection.json() = JsonPrimitive(name.lowercase())

internal fun JsonElement.offset(path: String): Offset {
	val values = array(path, 3)
	return Offset(values[0].int("$path[0]"), values[1].int("$path[1]"), values[2].int("$path[2]"))
}

internal fun Offset.json() = JsonArray(3).apply {
	add(depth)
	add(height)
	add(width)
}
