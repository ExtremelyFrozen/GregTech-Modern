package com.modularmc.gtpm.data.pattern

import com.modularmc.gtpm.api.machine.MultiblockMachineDefinition
import com.modularmc.gtpm.api.multiblock.pattern.dsl.PatternBuilder
import com.modularmc.gtpm.api.multiblock.pattern.match.MultiBlockPattern
import com.modularmc.gtpm.api.multiblock.pattern.model.PatternDefinition
import com.modularmc.gtpm.api.multiblock.pattern.model.PatternDirection
import com.modularmc.gtpm.api.multiblock.pattern.model.PatternNode
import com.modularmc.gtpm.api.multiblock.pattern.model.PatternPredicateDefinition
import com.modularmc.gtpm.api.multiblock.structurepredicate.PatternPredicate
import com.modularmc.gtpm.api.multiblock.structurepredicate.PatternPredicateCompiler

import it.unimi.dsi.fastutil.chars.Char2ObjectLinkedOpenHashMap

/** Source adaptation never flattens recursive geometry or changes its matching semantics. */
object PatternDefinitionAdapter {
	@JvmStatic
	fun appendToBuilder(builder: PatternBuilder, definition: PatternDefinition) {
		builder.axes(definition.axes).orientation(definition.orientation).origin(definition.origin)
		definition.parameters.forEach { (name, parameter) -> builder.parameter(name, parameter) }
		builder.node(definition.body)
		definition.fragments.forEach { (id, fragment) -> builder.fragment(id, fragment) }
		definition.predicates.forEach { (symbol, predicate) -> builder.where(symbol, PatternPredicateCompiler.compile(predicate)) }
		definition.constraints.forEach(builder::constraint)
		definition.measurements.forEach(builder::measurement)
		definition.sizeConstraints.forEach(builder::sizeConstraint)
	}

	@JvmStatic
	fun withBody(source: PatternDefinition, nodes: List<PatternNode>): PatternDefinition = source.copy(body = if (nodes.size == 1) nodes.first() else PatternNode.Sequence(PatternDirection.FRONT, nodes))

	@JvmStatic
	fun compile(owner: MultiblockMachineDefinition, key: StructurePatternKey, baseline: MultiBlockPattern, definition: PatternDefinition): MultiBlockPattern {
		require(definition.key == key && key.machineId == owner.id) { "Pattern ${definition.key} does not match $key for ${owner.id}" }
		val predicates = Char2ObjectLinkedOpenHashMap(definition.predicates)
		predicates['~'] = PatternPredicateDefinition("java", "", mapOf("runtime" to PatternPredicate.controller(owner)), emptyList())
		predicates['@'] = predicates['~']!!
		return MultiBlockPattern.fromDefinition(definition.copy(predicates = predicates)).also { it.condition = baseline.condition }
	}
}
