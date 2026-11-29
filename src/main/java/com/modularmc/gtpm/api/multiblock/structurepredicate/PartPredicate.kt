package com.modularmc.gtpm.api.multiblock.structurepredicate

import com.modularmc.gtpm.api.multiblock.MultiblockState

import com.mojang.datafixers.util.Either
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import it.unimi.dsi.fastutil.objects.ObjectImmutableList
import it.unimi.dsi.fastutil.objects.ObjectList

/** An ordered part declaration. Entries share the generic restriction rules and can be read after registration. */
sealed interface PartPredicate : StructurePredicate {
	/** One immutable part selection shared by matching and preview. */
	sealed interface Entry : PartPredicate {
		/** The ability and its matching filters, independent of any count limits. */
		val selection: AbilityPredicate
	}

	companion object {
		private val ENTRY_CODEC: MapCodec<Entry> = RecordCodecBuilder.mapCodec { instance ->
			instance.group(
				AbilityPredicate.CODEC.forGetter(Entry::selection),
				RestrictedPredicate.Limits.CODEC.forGetter { part: Entry ->
					(part as? CountedPartPredicate)?.restriction?.limits() ?: RestrictedPredicate.Limits.EMPTY
				},
			).apply(instance) { selection, limits ->
				if (limits == RestrictedPredicate.Limits.EMPTY) selection else CountedPartPredicate(selection, limits.restrict(selection))
			}
		}
		private val GROUP_CODEC: MapCodec<PartGroupPredicate> = ENTRY_CODEC.codec().listOf().fieldOf("parts").xmap(
			{ PartGroupPredicate(ObjectImmutableList(it)) },
			PartGroupPredicate::parts,
		)
		val CODEC: MapCodec<PartPredicate> = Codec.mapEither(GROUP_CODEC, ENTRY_CODEC).xmap(
			{ it.map({ group -> group }, { entry -> entry }) },
			{ part ->
				when (part) {
					is PartGroupPredicate -> Either.left(part)
					is Entry -> Either.right(part)
				}
			},
		)
	}
}

internal data class CountedPartPredicate(override val selection: AbilityPredicate, val restriction: RestrictedPredicate) :
	PartPredicate.Entry,
	StructurePredicate by restriction {
	override fun type(): StructurePredicateType<*> = selection.type()
}

private class PartGroupPredicate(val parts: ObjectList<PartPredicate.Entry>) :
	PartPredicate,
	AlternativePredicate {
	private val branches: ObjectList<StructurePredicate> = ObjectImmutableList(parts)

	override fun hasPositionDependencies(): Boolean = true
	override fun type(): StructurePredicateType<*> = AbilityPredicate.TYPE
	override fun alternatives(state: MultiblockState?): ObjectList<StructurePredicate> = branches
}
