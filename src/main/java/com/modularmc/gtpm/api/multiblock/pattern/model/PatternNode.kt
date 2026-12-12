package com.modularmc.gtpm.api.multiblock.pattern.model

import com.modularmc.gtpm.api.multiblock.pattern.model.expression.PatternIntegerExpression
import com.modularmc.gtpm.api.multiblock.pattern.model.module.PatternModuleSlot

import it.unimi.dsi.fastutil.objects.Object2ObjectMap
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import it.unimi.dsi.fastutil.objects.ObjectList
import it.unimi.dsi.fastutil.objects.ObjectLists
import org.jspecify.annotations.NullMarked

/** A node in the recursive pattern AST. */
@NullMarked
sealed interface PatternNode {
	data class Assembly(val root: Fragment, val slots: ObjectList<PatternModuleSlot>) : PatternNode {
		constructor(root: Fragment, slots: List<PatternModuleSlot>) : this(root, ObjectArrayList(slots))
	}

	/** Explicit translation in definition coordinates, used for placements that cannot be centered. */
	data class Placed(val body: PatternNode, val offset: PatternOrigin.Offset) : PatternNode

	data class Fixed(val layers: ObjectList<ObjectList<String>>) : PatternNode {
		constructor(layers: List<List<String>>) : this(ObjectArrayList<ObjectList<String>>().also { out -> layers.forEach { out.add(ObjectArrayList(it)) } })

		fun depth(): Int = layers.size

		fun height(): Int = layers.first().size

		fun width(): Int = layers.first().first().length

		companion object {
			@JvmStatic
			fun fromSlices(vararg slices: Array<String>): Fixed {
				val layers = ObjectArrayList<ObjectList<String>>(slices.size)
				slices.forEach { slice ->
					val rows = ObjectArrayList<String>(slice.size)
					slice.forEach(rows::add)
					layers.add(rows)
				}
				return Fixed(layers)
			}
		}
	}

	data class Sequence(val axis: PatternDirection, val children: ObjectList<PatternNode>) : PatternNode {
		constructor(axis: PatternDirection, children: List<PatternNode>) : this(axis, ObjectArrayList(children))
	}

	/** A repeat axis or bound, resolved in the current fragment scope before describing the layout. */
	sealed interface Argument<T> {
		data class Constant<T>(val value: T) : Argument<T>

		data class Reference<T>(val name: String) : Argument<T> {
			init {
				require(name.isNotBlank()) { "Empty repeat parameter reference" }
			}
		}
	}

	data class Repeat @JvmOverloads constructor(val id: String, val axis: Argument<PatternDirection>, val direction: PatternRepeatDirection, val minimum: Argument<Int>, val maximum: Argument<Int>, val body: PatternNode, val count: Count = Count.Auto) : PatternNode {
		@JvmOverloads
		constructor(id: String, axis: PatternDirection, direction: PatternRepeatDirection, minimum: Int, maximum: Int, body: PatternNode, count: Count = Count.Auto) :
			this(id, Argument.Constant(axis), direction, Argument.Constant(minimum), Argument.Constant(maximum), body, count)

		/** Only Auto and unmeasured Dimension counts participate in repeat discovery. */
		sealed interface Count {
			data object Auto : Count

			/** Shared root dimension, split around the controller by floor((value + offset) / divisor). */
			data class Dimension @JvmOverloads constructor(val parameter: String, val offset: Int = 0, val divisor: Int = 1) : Count {
				init {
					require(parameter.isNotBlank() && divisor > 0) { "Invalid repeat dimension '$parameter' with divisor $divisor" }
				}

				fun resolve(value: Int): Int = Math.floorDiv(Math.addExact(value, offset), divisor)
			}

			data class Expression(val expression: PatternIntegerExpression) : Count
		}
	}

	data class Choice @JvmOverloads constructor(val id: String, val alternatives: ObjectList<Alternative>, val priority: ObjectList<String> = ObjectLists.emptyList()) : PatternNode {
		@JvmOverloads
		constructor(id: String, alternatives: List<Alternative>, priority: List<String> = ObjectLists.emptyList()) : this(id, ObjectArrayList(alternatives), ObjectArrayList(priority))

		data class Alternative(val id: String, val node: PatternNode)
	}

	data class Fragment(val id: String, val bindings: Object2ObjectMap<String, PatternBinding>) : PatternNode {
		constructor(id: String, bindings: Map<String, PatternBinding>) : this(id, PatternSourceEntries.objects(bindings))
	}
}
