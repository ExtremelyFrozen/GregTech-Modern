package com.modularmc.gtpm.api.multiblock.structurepredicate

import com.modularmc.gtpm.api.addon.AddonFinder
import com.modularmc.gtpm.api.addon.IGTAddon
import com.modularmc.gtpm.api.registry.GTRegistries
import com.modularmc.gtpm.api.registry.registrate.GTRegistrate
import com.modularmc.gtpm.api.tooltip.TipSpec

import net.minecraft.resources.ResourceLocation

import com.mojang.serialization.MapCodec
import it.unimi.dsi.fastutil.objects.ObjectList
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap

/** Registry identity and the actual leaf codec are shared with the runtime compiler registry. */
@JvmRecord
data class StructurePredicateType<T : StructurePredicate>(val id: ResourceLocation, val codec: MapCodec<T>) {
	/** Describes a registered predicate using its usable preview candidates while the machine tooltip is built. */
	fun interface Tooltip<T : StructurePredicate> {
		/** Adds lines to the supplied collector. Candidate observations belong to this visit and are read-only. */
		fun contribute(predicate: T, candidates: ObjectList<PatternPreviewCandidate>, output: StructureTooltip)
	}

	// The registered codec and the predicate's type identify the same T.
	@Suppress("UNCHECKED_CAST")
	internal fun contributeTips(predicate: StructurePredicate, candidates: ObjectList<PatternPreviewCandidate>, output: StructureTooltip) {
		val tooltip = synchronized(TOOLTIPS) { TOOLTIPS[this] } as Tooltip<T>? ?: return
		tooltip.contribute(predicate as T, candidates, output)
	}

	class Builder(private val registrate: GTRegistrate, private val name: String) {
		fun <T : StructurePredicate> codec(codec: MapCodec<T>): Registration<T> = Registration(registrate, name, codec)
	}

	class Registration<T : StructurePredicate>(private val registrate: GTRegistrate, private val name: String, private val codec: MapCodec<T>) {
		private var tooltip: Tooltip<T>? = null

		fun tips(spec: TipSpec): Registration<T> = tips(Tooltip { _, _, output -> output.include(spec) })

		fun tips(tooltip: Tooltip<T>): Registration<T> = apply { this.tooltip = tooltip }

		fun register(): StructurePredicateType<T> {
			val type = StructurePredicateType(registrate.makeResourceLocation(name), codec)
			tooltip?.let { value -> synchronized(TOOLTIPS) { TOOLTIPS[type] = value } }
			registrate.predicate(name).definition(PredicateType(codec, ::PatternPredicate)).register()
			registrate.generic(name, GTRegistries.STRUCTURE_PREDICATE_REGISTRY) { type }.register()
			return type
		}
	}

	companion object {
		private val TOOLTIPS = Reference2ObjectOpenHashMap<StructurePredicateType<*>, Tooltip<*>>()

		@JvmStatic
		fun byId(id: ResourceLocation): StructurePredicateType<*>? = GTRegistries.STRUCTURE_PREDICATE_TYPES.get(id)

		/** Definitions own their registration; addons still register before machine definitions use their codecs. */
		@JvmStatic
		fun init() {
			BlockPredicate.TYPE
			BlockStatePredicate.TYPE
			BlockTagPredicate.TYPE
			FluidPredicate.TYPE
			FluidTagPredicate.TYPE
			AbilityPredicate.TYPE
			ActiveTransformerHatchPredicate.TYPE
			CentralMonitorComponentPredicate.TYPE
			CleanroomInnerPredicate.TYPE
			HeatingCoilPredicate.TYPE
			CleanroomFilterPredicate.TYPE
			FramePredicate.TYPE
			PowerSubstationBatteryPredicate.TYPE
			SnowPredicate.TYPE
			DataHatchOrPredicate.TYPE
			RotorHolderPredicate.TYPE
			RestrictedPredicate.TYPE
			ConcatenatedPredicate.TYPE
			AnyPredicate.TYPE
			AirPredicate.TYPE
			PredicateController.TYPE
			RuntimePredicateCodec.TYPE
			CombinedPredicate.ALL_OF_TYPE
			CombinedPredicate.ANY_OF_TYPE
			CombinedPredicate.ONE_OF_TYPE
			CombinedPredicate.NOT_TYPE
			AddonFinder.getAddonList().forEach(IGTAddon::registerStructurePredicateTypes)
		}
	}
}
