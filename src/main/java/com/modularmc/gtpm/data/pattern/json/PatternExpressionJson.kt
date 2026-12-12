package com.modularmc.gtpm.data.pattern.json

import com.modularmc.gtpm.api.multiblock.pattern.layout.PatternAxis
import com.modularmc.gtpm.api.multiblock.pattern.model.expression.PatternIntegerExpression
import com.modularmc.gtpm.api.multiblock.pattern.model.expression.PatternSizeConstraint
import com.modularmc.gtpm.api.multiblock.pattern.model.expression.PatternSizeConstraint.Comparison

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive

internal object PatternExpressionJson {
	private val comparisons = mapOf("==" to Comparison.EQUAL, "!=" to Comparison.NOT_EQUAL, "<" to Comparison.LESS, "<=" to Comparison.LESS_OR_EQUAL, ">" to Comparison.GREATER, ">=" to Comparison.GREATER_OR_EQUAL)

	fun decode(element: JsonElement, path: String): PatternIntegerExpression {
		if (element.isJsonPrimitive) {
			if (element.asJsonPrimitive.isNumber) return PatternIntegerExpression.Constant(element.int(path))
			val name = element.text(path)
			require(name.startsWith('$') && name.length > 1) { "Expected a parameter reference at $path" }
			return PatternIntegerExpression.Parameter(name.substring(1))
		}
		val (op, args) = element.tagged(path)
		if (op == "span") return PatternIntegerExpression.Span(PatternAxis.valueOf(args.text("$path.span").uppercase()))
		val pair = args.array("$path.$op", 2)
		val left = decode(pair[0], "$path.$op[0]")
		val right = decode(pair[1], "$path.$op[1]")
		return when (op) {
			"+" -> PatternIntegerExpression.Add(left, right)
			"-" -> PatternIntegerExpression.Subtract(left, right)
			"*" -> PatternIntegerExpression.Multiply(left, right)
			"/" -> PatternIntegerExpression.FloorDivide(left, right)
			else -> throw IllegalArgumentException("Unknown expression '$op' at $path")
		}
	}

	fun encode(value: PatternIntegerExpression): JsonElement = when (value) {
		is PatternIntegerExpression.Constant -> JsonPrimitive(value.value)
		is PatternIntegerExpression.Parameter -> JsonPrimitive("$${value.name}")
		is PatternIntegerExpression.Span -> tagged("span", JsonPrimitive(value.axis.name.lowercase()))
		is PatternIntegerExpression.Add -> pair("+", value.left, value.right)
		is PatternIntegerExpression.Subtract -> pair("-", value.left, value.right)
		is PatternIntegerExpression.Multiply -> pair("*", value.left, value.right)
		is PatternIntegerExpression.FloorDivide -> pair("/", value.left, value.right)
	}

	private fun pair(op: String, left: PatternIntegerExpression, right: PatternIntegerExpression) = tagged(
		op,
		JsonArray(2).apply {
			add(encode(left))
			add(encode(right))
		},
	)

	fun size(element: JsonElement, path: String): PatternSizeConstraint {
		val rule = element.fields(path)
		val key = rule.keySet().singleOrNull { it != "message" }
		val comparison = comparisons[key] ?: throw IllegalArgumentException("Expected a single comparison at $path")
		val pair = rule[key].array("$path.$key", 2)
		return PatternSizeConstraint(decode(pair[0], "$path.$key[0]"), comparison, decode(pair[1], "$path.$key[1]"), rule["message"]?.text("$path.message").orEmpty())
	}

	fun size(value: PatternSizeConstraint): JsonObject = pair(comparisons.entries.first { it.value == value.comparison }.key, value.left, value.right).apply {
		if (value.message.isNotEmpty()) addProperty("message", value.message)
	}
}
