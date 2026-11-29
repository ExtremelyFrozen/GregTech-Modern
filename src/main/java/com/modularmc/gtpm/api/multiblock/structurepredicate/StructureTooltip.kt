package com.modularmc.gtpm.api.multiblock.structurepredicate

import com.modularmc.gtpm.api.machine.MultiblockMachineDefinition
import com.modularmc.gtpm.api.machine.multiblock.PartAbility
import com.modularmc.gtpm.api.multiblock.MultiblockBlockInfo
import com.modularmc.gtpm.api.tooltip.TipSpec

import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState

import it.unimi.dsi.fastutil.objects.ObjectArrayList
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet
import it.unimi.dsi.fastutil.objects.ObjectList
import it.unimi.dsi.fastutil.objects.ObjectSet
import it.unimi.dsi.fastutil.objects.ObjectSets
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet
import org.jetbrains.annotations.ApiStatus

/** Collects tooltip contributions from position rules that offer usable candidates. */
class StructureTooltip private constructor(
	val definition: MultiblockMachineDefinition,
	private val blockAbilities: Reference2ObjectMap<Block, ObjectList<PartAbility>>,
) {
	private val abilities = ObjectLinkedOpenHashSet<PartAbility>()
	private val included = ReferenceOpenHashSet<TipSpec>()
	private val tips = TipSpec.builder()

	fun include(spec: TipSpec) {
		if (included.add(spec)) tips.include(spec)
	}

	fun support(ability: PartAbility) {
		if (abilities.add(ability)) include(ability.tips)
	}

	private fun visit(pattern: PatternPredicate, states: ObjectSet<BlockState>? = null) {
		if (pattern is CombinedPredicate) {
			pattern.visitPreviewBranches(definition, states, ::visit)
			return
		}
		for (rule in pattern.limited) visit(rule, states)
		for (rule in pattern.common) visit(rule, states)
	}

	private fun visit(rule: PredicateRule, states: ObjectSet<BlockState>?) {
		if (rule.maxCount == 0 || rule.maxLayerCount == 0) return
		val source = rule.source
		val combined = rule.observedPredicate as? CombinedPredicate
		when {
			source != null -> visit(source, states)
			combined != null -> visit(combined, states)
			else -> for (state in states ?: rule.candidateStates()) {
				if (rule.observeCandidate(state).matched) supportBlock(state.block)
			}
		}
	}

	private fun visit(source: StructurePredicate, states: ObjectSet<BlockState>?): ObjectList<PatternPreviewCandidate> {
		val candidates = when (source) {
			is RestrictedPredicate -> {
				if (source.maxCount.orElse(-1) == 0 || source.maxCountByLayer.orElse(-1) == 0) return ObjectList.of()
				visit(source.predicate, states)
			}

			is AlternativePredicate -> ObjectArrayList<PatternPreviewCandidate>().also { result ->
				for (branch in source.previewAlternatives(definition, null)) result.addAll(visit(branch, states))
			}

			else -> ObjectArrayList<PatternPreviewCandidate>().also { result ->
				for (choice in source.previewChoices(definition)) {
					if (!choice.allowsPlacement()) continue
					if (states == null) {
						for (info in choice.candidates) addCandidate(source, result, choice, info)
					} else {
						for (state in states) addCandidate(source, result, choice, MultiblockBlockInfo(state))
					}
				}
			}
		}
		if (candidates.isNotEmpty()) source.type().contributeTips(source, candidates, this)
		return candidates
	}

	private fun addCandidate(source: StructurePredicate, candidates: ObjectList<PatternPreviewCandidate>, choice: StructurePreviewChoice, info: MultiblockBlockInfo) {
		val observation = choice.observeCandidate(info.blockState)
		if (!observation.matched) return
		if (source !is PartPredicate) supportBlock(info.blockState.block)
		candidates.add(PatternPreviewCandidate(info, observation))
	}

	private fun supportBlock(block: Block) {
		blockAbilities[block]?.forEach(::support)
	}

	@JvmRecord
	data class Summary(val abilities: ObjectSet<PartAbility>, val tips: TipSpec)

	companion object {
		@ApiStatus.Internal
		@JvmStatic
		fun collect(definition: MultiblockMachineDefinition, blockAbilities: Reference2ObjectMap<Block, ObjectList<PartAbility>>): Summary {
			val tooltip = StructureTooltip(definition, blockAbilities)
			val visited = ReferenceOpenHashSet<PatternPredicate>()
			for (name in definition.structureOrder) {
				for (predicate in definition.getPattern(name).getAllPredicates()) {
					if (visited.add(predicate)) tooltip.visit(predicate)
				}
			}
			return Summary(ObjectSets.unmodifiable(tooltip.abilities), tooltip.tips.build())
		}
	}
}
