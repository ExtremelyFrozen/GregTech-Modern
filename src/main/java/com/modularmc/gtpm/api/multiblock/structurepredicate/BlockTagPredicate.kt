package com.modularmc.gtpm.api.multiblock.structurepredicate

import com.modularmc.gtpm.api.multiblock.MultiblockBlockInfo
import com.modularmc.gtpm.api.multiblock.MultiblockState
import com.modularmc.gtpm.common.registry.GTRegistration.REGISTRATE

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.neoforged.neoforge.common.util.Lazy

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import it.unimi.dsi.fastutil.objects.ObjectImmutableList
import it.unimi.dsi.fastutil.objects.ObjectList

import java.util.stream.StreamSupport

class BlockTagPredicate @JvmOverloads constructor(val tag: TagKey<Block>, val previewStates: ObjectList<BlockState> = ObjectList.of()) : StructurePredicate {
	override fun hasPositionDependencies(): Boolean = true
	override fun canReuseObservation(): Boolean = true
	private val blocks = Lazy.of {
		BuiltInRegistries.BLOCK.getTagOrEmpty(tag).spliterator().let {
			StreamSupport.stream(it, false).map { holder -> holder.value() }.collect(ObjectImmutableList.toList())
		}
	}
	override fun type(): StructurePredicateType<*> = TYPE
	override fun observeCandidate(candidateState: BlockState): PatternObservation = PatternObservation.of(candidateState.`is`(tag))
	override fun candidateStates(): ObjectList<BlockState> = if (previewStates.isEmpty()) super.candidateStates() else previewStates
	override fun candidates(): ObjectList<MultiblockBlockInfo> = candidateStates().stream().map(::MultiblockBlockInfo).collect(ObjectImmutableList.toList())
	override fun blockCandidates(): ObjectList<Block> = blocks.get()
	override fun test(multiblockState: MultiblockState, mutateCount: Boolean): Boolean = observeCandidate(multiblockState.blockState).matched
	override fun hasAir(): Boolean = observeCandidate(Blocks.AIR.defaultBlockState()).matched
	override fun equals(other: Any?): Boolean = other === this || (other is BlockTagPredicate && tag == other.tag)
	override fun hashCode(): Int = tag.hashCode()
	override fun toString(): String = "BlockTagPredicate[tag=$tag]"

	companion object {
		val TYPE: StructurePredicateType<BlockTagPredicate> by lazy { REGISTRATE.structurePredicate("block_tag").codec(CODEC).register() }
		val CODEC: MapCodec<BlockTagPredicate> = RecordCodecBuilder.mapCodec { instance ->
			instance.group(
				TagKey.codec(Registries.BLOCK).fieldOf("tag").forGetter(BlockTagPredicate::tag),
				BlockState.CODEC.listOf().xmap<ObjectList<BlockState>>({ ObjectImmutableList(it) }, { it })
					.optionalFieldOf("previewStates", ObjectList.of()).forGetter(BlockTagPredicate::previewStates),
			).apply(instance, ::BlockTagPredicate)
		}
	}
}
