package com.modularmc.gtpm.data.pattern.binary

import com.modularmc.gtpm.api.multiblock.pattern.layout.PatternAxis
import com.modularmc.gtpm.api.multiblock.pattern.model.*
import com.modularmc.gtpm.api.multiblock.pattern.model.PatternNode.Argument
import com.modularmc.gtpm.api.multiblock.pattern.model.PatternNode.Repeat.Count
import com.modularmc.gtpm.api.multiblock.pattern.model.PatternOrigin.Offset
import com.modularmc.gtpm.api.multiblock.pattern.model.expression.PatternIntegerExpression
import com.modularmc.gtpm.api.multiblock.pattern.model.expression.PatternSizeConstraint
import com.modularmc.gtpm.api.multiblock.pattern.model.measurement.PatternMeasurement
import com.modularmc.gtpm.api.multiblock.pattern.model.module.PatternModule
import com.modularmc.gtpm.api.multiblock.pattern.model.module.PatternModuleSlot
import com.modularmc.gtpm.api.multiblock.pattern.model.module.PatternPortBoundary
import com.modularmc.gtpm.data.pattern.StructurePatternKey

import it.unimi.dsi.fastutil.objects.ObjectList

import java.io.EOFException
import java.io.IOException

/** Field order is defined here in write/read pairs. Only ordered lists and keyed collections carry counts. */
internal object PatternBinaryPayload {
	fun encode(definition: PatternDefinition): ByteArray = PatternOutput().run {
		val orientation = definition.orientation
		var flags = if (orientation.allowMirror) 1 else 0
		if (orientation.allowExtendedFacing) flags = flags or 2
		if (definition.axes != PatternAxes.defaults()) flags = flags or 4
		if (definition.origin != PatternOrigin.controller()) flags = flags or 8
		writeByte(flags)
		if (flags and 4 != 0) {
			tag(definition.axes.depth)
			tag(definition.axes.height)
			tag(definition.axes.width)
		}
		if (flags and 8 != 0) {
			string(definition.origin.token)
			offset(definition.origin.offset)
		}
		map(definition.parameters) { parameter(it) }
		map(definition.fragments) { fragment(it) }
		predicates(definition.predicates)
		node(definition.body)
		list(definition.constraints) { constraint(it) }
		list(definition.measurements) {
			string(it.id)
			string(it.parameter)
			offset(it.start)
			tag(it.direction)
			signed(it.minimum)
			signed(it.maximum)
			predicate(it.boundary)
		}
		list(definition.sizeConstraints) {
			expression(it.left)
			tag(it.comparison)
			expression(it.right)
			string(it.message)
		}
		bytes()
	}

	fun decode(key: StructurePatternKey, payload: ByteArray): PatternDefinition = PatternInput(payload).run {
		try {
			val flags = flags(15)
			val axes = if (flags and 4 != 0) PatternAxes(direction(), direction(), direction()) else PatternAxes.defaults()
			val orientation = PatternOrientation(flags and 1 != 0, flags and 2 != 0)
			val origin = if (flags and 8 != 0) PatternOrigin(string(), offset()) else PatternOrigin.controller()
			val result = PatternDefinition(
				key, axes, orientation, origin,
				map { parameter() }, map { fragment() }, predicates(), node(),
				list { constraint() },
				list { PatternMeasurement(string(), string(), offset(), direction(), signed(), signed(), predicate()) },
				list { PatternSizeConstraint(expression(), tag(PatternSizeConstraint.Comparison.entries), expression(), string()) },
			)
			require(available() == 0) { "Trailing bytes in structure payload: ${available()}" }
			result
		} catch (e: EOFException) {
			throw IOException("Truncated structure payload at byte ${payload.size - available()}", e)
		}
	}

	private fun PatternInput.direction(): PatternDirection = tag(PatternDirection.entries)

	private fun PatternOutput.offset(value: Offset) {
		signed(value.depth)
		signed(value.height)
		signed(value.width)
	}

	private fun PatternInput.offset() = Offset(signed(), signed(), signed())

	private fun PatternOutput.fragment(value: PatternFragment) {
		map(value.parameters) { parameter(it) }
		map(value.anchors) { offset(it) }
		map(value.ports) {
			offset(it.offset)
			tag(it.direction)
			tag(it.up)
			writeBoolean(it.boundary != null)
			it.boundary?.let { boundary ->
				tag(boundary.axis)
				tag(boundary.side)
			}
		}
		node(value.body)
		predicates(value.predicates)
	}

	private fun PatternInput.fragment(): PatternFragment = PatternFragment(
		map { parameter() },
		map { offset() },
		map {
			PatternFragment.Port(offset(), direction(), direction(), if (flag()) PatternPortBoundary(tag(PatternAxis.entries), tag(PatternPortBoundary.Side.entries)) else null)
		},
		node(),
		predicates(),
	)

	private enum class Parameter { TOKEN, PREDICATE, INTEGER, DIRECTION, FRAGMENT }

	private fun PatternOutput.parameter(value: PatternParameter) {
		when (value) {
			is PatternParameter.Token -> tag(Parameter.TOKEN)

			is PatternParameter.Predicate -> tag(Parameter.PREDICATE)

			is PatternParameter.Direction -> tag(Parameter.DIRECTION)

			is PatternParameter.Fragment -> tag(Parameter.FRAGMENT)

			is PatternParameter.IntegerRange -> {
				tag(Parameter.INTEGER)
				signed(value.minimum)
				signed(value.maximum)
			}
		}
	}

	private fun PatternInput.parameter(): PatternParameter = when (tag(Parameter.entries)) {
		Parameter.TOKEN -> PatternParameter.Token()
		Parameter.PREDICATE -> PatternParameter.Predicate()
		Parameter.DIRECTION -> PatternParameter.Direction()
		Parameter.FRAGMENT -> PatternParameter.Fragment()
		Parameter.INTEGER -> PatternParameter.IntegerRange(signed(), signed())
	}

	private enum class Binding { TOKEN, PREDICATE_TOKEN, PREDICATE, INTEGER, EXPRESSION, DIRECTION, FRAGMENT }

	private fun PatternOutput.binding(value: PatternBinding) {
		when (value) {
			is PatternBinding.Token -> {
				tag(Binding.TOKEN)
				string(value.value)
			}

			is PatternBinding.Predicate -> if (value.definition == null) {
				tag(Binding.PREDICATE_TOKEN)
				string(value.value)
			} else {
				tag(Binding.PREDICATE)
				predicate(value.definition)
			}

			is PatternBinding.IntegerValue -> {
				tag(Binding.INTEGER)
				signed(value.value)
			}

			is PatternBinding.IntegerExpression -> {
				tag(Binding.EXPRESSION)
				expression(value.expression)
			}

			is PatternBinding.Direction -> {
				tag(Binding.DIRECTION)
				tag(value.value)
			}

			is PatternBinding.Fragment -> {
				tag(Binding.FRAGMENT)
				string(value.value)
			}
		}
	}

	private fun PatternInput.binding(): PatternBinding = when (tag(Binding.entries)) {
		Binding.TOKEN -> PatternBinding.Token(string())
		Binding.PREDICATE_TOKEN -> PatternBinding.Predicate(string())
		Binding.PREDICATE -> PatternBinding.Predicate(predicate())
		Binding.INTEGER -> PatternBinding.IntegerValue(signed())
		Binding.EXPRESSION -> PatternBinding.IntegerExpression(expression())
		Binding.DIRECTION -> PatternBinding.Direction(direction())
		Binding.FRAGMENT -> PatternBinding.Fragment(string())
	}

	private enum class Node { FIXED, SEQUENCE, REPEAT, CHOICE, FRAGMENT, PLACED, ASSEMBLY }

	private fun PatternOutput.node(value: PatternNode): Unit = nested {
		when (value) {
			is PatternNode.Fixed -> {
				tag(Node.FIXED)
				list(value.layers) { layer -> list(layer) { string(it) } }
			}

			is PatternNode.Sequence -> {
				tag(Node.SEQUENCE)
				tag(value.axis)
				list(value.children) { node(it) }
			}

			is PatternNode.Repeat -> {
				tag(Node.REPEAT)
				string(value.id)
				argument(value.axis) { tag(it) }
				tag(value.direction)
				argument(value.minimum) { signed(it) }
				argument(value.maximum) { signed(it) }
				repeatCount(value.count)
				node(value.body)
			}

			is PatternNode.Choice -> {
				tag(Node.CHOICE)
				string(value.id)
				list(value.alternatives) {
					string(it.id)
					node(it.node)
				}
				list(value.priority) { string(it) }
			}

			is PatternNode.Fragment -> {
				tag(Node.FRAGMENT)
				reference(value)
			}

			is PatternNode.Placed -> {
				tag(Node.PLACED)
				node(value.body)
				offset(value.offset)
			}

			is PatternNode.Assembly -> {
				tag(Node.ASSEMBLY)
				reference(value.root)
				slots(value.slots)
			}
		}
	}

	private fun PatternInput.node(): PatternNode = nested {
		when (tag(Node.entries)) {
			Node.FIXED -> PatternNode.Fixed(list<ObjectList<String>> { list { string() } })

			Node.SEQUENCE -> PatternNode.Sequence(direction(), list { node() })

			Node.REPEAT -> {
				val id = string()
				val axis = argument { direction() }
				val direction = tag(PatternRepeatDirection.entries)
				val min = argument { signed() }
				val max = argument { signed() }
				val count = repeatCount()
				PatternNode.Repeat(id, axis, direction, min, max, node(), count)
			}

			Node.CHOICE -> PatternNode.Choice(string(), list { PatternNode.Choice.Alternative(string(), node()) }, list { string() })

			Node.FRAGMENT -> reference()

			Node.PLACED -> PatternNode.Placed(node(), offset())

			Node.ASSEMBLY -> PatternNode.Assembly(reference(), slots())
		}
	}

	private inline fun <T> PatternOutput.argument(value: Argument<T>, literal: (T) -> Unit) {
		writeBoolean(value is Argument.Reference)
		when (value) {
			is Argument.Constant -> literal(value.value)
			is Argument.Reference -> string(value.name)
		}
	}

	private inline fun <T> PatternInput.argument(literal: () -> T): Argument<T> = if (flag()) Argument.Reference(string()) else Argument.Constant(literal())

	private enum class CountKind { AUTO, DIMENSION, EXPRESSION }

	private fun PatternOutput.repeatCount(value: Count) {
		when (value) {
			Count.Auto -> tag(CountKind.AUTO)

			is Count.Dimension -> {
				tag(CountKind.DIMENSION)
				string(value.parameter)
				signed(value.offset)
				signed(value.divisor)
			}

			is Count.Expression -> {
				tag(CountKind.EXPRESSION)
				expression(value.expression)
			}
		}
	}

	private fun PatternInput.repeatCount(): Count = when (tag(CountKind.entries)) {
		CountKind.AUTO -> Count.Auto
		CountKind.DIMENSION -> Count.Dimension(string(), signed(), signed())
		CountKind.EXPRESSION -> Count.Expression(expression())
	}

	private fun PatternOutput.reference(value: PatternNode.Fragment) {
		string(value.id)
		map(value.bindings) { binding(it) }
	}

	private fun PatternInput.reference() = PatternNode.Fragment(string(), map { binding() })

	private enum class Slot { ONE, OPTIONAL, CHAIN, CHOICE }

	private fun PatternOutput.slots(values: ObjectList<PatternModuleSlot>): Unit = nested {
		list(values) { slot ->
			string(slot.id)
			string(slot.hostPort)
			when (slot) {
				is PatternModuleSlot.One -> {
					tag(Slot.ONE)
					module(slot.module)
				}

				is PatternModuleSlot.Optional -> {
					tag(Slot.OPTIONAL)
					module(slot.module)
				}

				is PatternModuleSlot.Chain -> {
					tag(Slot.CHAIN)
					module(slot.module)
					signed(slot.minimum)
					signed(slot.maximum)
					writeBoolean(slot.backtrack)
				}

				is PatternModuleSlot.OrderedChoice -> {
					tag(Slot.CHOICE)
					list(slot.alternatives) {
						string(it.id)
						module(it.module)
					}
					list(slot.priority) { string(it) }
				}
			}
		}
	}

	private fun PatternInput.slots(): ObjectList<PatternModuleSlot> = nested {
		list {
			val id = string()
			val host = string()
			when (tag(Slot.entries)) {
				Slot.ONE -> PatternModuleSlot.One(id, host, module())
				Slot.OPTIONAL -> PatternModuleSlot.Optional(id, host, module())
				Slot.CHAIN -> PatternModuleSlot.Chain(id, host, module(), signed(), signed(), flag())
				Slot.CHOICE -> PatternModuleSlot.OrderedChoice(id, host, list { PatternModuleSlot.OrderedChoice.Alternative(string(), module()) }, list { string() })
			}
		}
	}

	private fun PatternOutput.module(value: PatternModule) {
		string(value.fragment)
		string(value.input)
		string(value.output)
		map(value.bindings) { binding(it) }
		slots(value.children)
	}

	private fun PatternInput.module() = PatternModule(string(), string(), string(), map { binding() }, slots())

	private enum class Expression { CONSTANT, PARAMETER, SPAN, ADD, SUBTRACT, MULTIPLY, FLOOR_DIVIDE }

	private fun PatternOutput.expression(value: PatternIntegerExpression): Unit = nested {
		when (value) {
			is PatternIntegerExpression.Constant -> {
				tag(Expression.CONSTANT)
				signed(value.value)
			}

			is PatternIntegerExpression.Parameter -> {
				tag(Expression.PARAMETER)
				string(value.name)
			}

			is PatternIntegerExpression.Span -> {
				tag(Expression.SPAN)
				tag(value.axis)
			}

			is PatternIntegerExpression.Add -> operation(Expression.ADD, value.left, value.right)

			is PatternIntegerExpression.Subtract -> operation(Expression.SUBTRACT, value.left, value.right)

			is PatternIntegerExpression.Multiply -> operation(Expression.MULTIPLY, value.left, value.right)

			is PatternIntegerExpression.FloorDivide -> operation(Expression.FLOOR_DIVIDE, value.left, value.right)
		}
	}

	private fun PatternOutput.operation(kind: Expression, left: PatternIntegerExpression, right: PatternIntegerExpression) {
		tag(kind)
		expression(left)
		expression(right)
	}

	private fun PatternInput.expression(): PatternIntegerExpression = nested {
		when (tag(Expression.entries)) {
			Expression.CONSTANT -> PatternIntegerExpression.Constant(signed())
			Expression.PARAMETER -> PatternIntegerExpression.Parameter(string())
			Expression.SPAN -> PatternIntegerExpression.Span(tag(PatternAxis.entries))
			Expression.ADD -> PatternIntegerExpression.Add(expression(), expression())
			Expression.SUBTRACT -> PatternIntegerExpression.Subtract(expression(), expression())
			Expression.MULTIPLY -> PatternIntegerExpression.Multiply(expression(), expression())
			Expression.FLOOR_DIVIDE -> PatternIntegerExpression.FloorDivide(expression(), expression())
		}
	}

	private enum class Scope { ALL, FRAGMENT, NODE, REPEAT }

	private fun PatternOutput.constraint(value: PatternConstraint) {
		when (value) {
			is PatternConstraint.Count -> {
				string(value.fact)
				when (val scope = value.scope) {
					PatternConstraint.Scope.All -> tag(Scope.ALL)

					is PatternConstraint.Scope.Fragment -> {
						tag(Scope.FRAGMENT)
						string(scope.id)
					}

					is PatternConstraint.Scope.Node -> {
						tag(Scope.NODE)
						string(scope.id)
					}

					is PatternConstraint.Scope.Repeat -> {
						tag(Scope.REPEAT)
						string(scope.id)
					}
				}
				signed(value.minimum)
				signed(value.maximum)
				string(value.message)
			}
		}
	}

	private fun PatternInput.constraint(): PatternConstraint {
		val fact = string()
		val scope = when (tag(Scope.entries)) {
			Scope.ALL -> PatternConstraint.Scope.All
			Scope.FRAGMENT -> PatternConstraint.Scope.Fragment(string())
			Scope.NODE -> PatternConstraint.Scope.Node(string())
			Scope.REPEAT -> PatternConstraint.Scope.Repeat(string())
		}
		return PatternConstraint.Count(fact, scope, signed(), signed(), string())
	}
}
