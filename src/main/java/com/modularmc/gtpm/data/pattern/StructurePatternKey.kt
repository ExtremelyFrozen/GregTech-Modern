package com.modularmc.gtpm.data.pattern

import com.modularmc.gtpm.api.machine.multiblock.MultiblockControllerMachine

import net.minecraft.resources.ResourceLocation

/** Identifies exactly one structure. Only the last marker separates a machine path from its structure. */
@JvmRecord
data class StructurePatternKey(val machineId: ResourceLocation, val structureName: String) {
	init {
		require(validSegment(machineId.namespace) && machineId.path.split('/').all(::validSegment)) {
			"Unsafe structure machine path: $machineId"
		}
		require(validSegment(structureName) && ResourceLocation.isValidPath(structureName) && '/' !in structureName) {
			"Structure name must be a single resource path segment: $structureName"
		}
	}

	fun isDefaultStructure(): Boolean = DEFAULT_STRUCTURE_NAME == structureName

	fun resourceId(): ResourceLocation = machineId.withPath { path ->
		if (isDefaultStructure()) {
			"$path/_main"
		} else {
			// Escape a leading underscore so even a structure named "_main" cannot alias a nested machine.
			val name = if (structureName.startsWith('_')) "_$structureName" else structureName
			"$path/_named/$name"
		}
	}

	override fun toString(): String = "$machineId#$structureName"

	companion object {
		@JvmField
		val DEFAULT_STRUCTURE_NAME: String = MultiblockControllerMachine.DEFAULT_STRUCTURE

		@JvmStatic
		fun main(machineId: ResourceLocation): StructurePatternKey = StructurePatternKey(machineId, DEFAULT_STRUCTURE_NAME)

		@JvmStatic
		fun fromResourceId(id: ResourceLocation): StructurePatternKey {
			val path = id.path
			if (path.endsWith("/_main")) return main(id.withPath(path.removeSuffix("/_main")))
			val parent = path.substringBeforeLast('/', "")
			require(parent.endsWith("/_named")) { "Missing /_main or /_named/<name> in structure path '$id'" }
			val name = path.substringAfterLast('/')
			val key = StructurePatternKey(id.withPath(parent.removeSuffix("/_named")), name.removePrefix("_"))
			require(key.resourceId() == id) { "Non-canonical structure path '$id' for $key" }
			return key
		}

		private fun validSegment(value: String): Boolean = value.isNotEmpty() && !value.endsWith('.')
	}
}
