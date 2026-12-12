package com.modularmc.gtpm.data.pattern

import net.minecraft.resources.ResourceLocation

import java.nio.file.Path

enum class StructureDefinitionType(val directoryName: String, val fileExtension: String) {
	BINARY_ZSTD("binary", ".bin.zst"),
	JSON("json", ".json"),
	;

	fun matchesFileName(fileName: String): Boolean = fileName.endsWith(fileExtension)

	/** Root is the multiblock directory, including on the mod's own file system. */
	fun file(root: Path, key: StructurePatternKey): Path {
		val id = key.resourceId()
		return root.resolve(id.namespace).resolve(directoryName).resolve(id.path + fileExtension)
	}

	/** Decode relative to a known root. A machine path may itself contain "json", "binary" or either marker. */
	fun key(relative: Path): StructurePatternKey {
		require(!relative.isAbsolute && relative.nameCount >= 4 && relative.getName(1).toString() == directoryName) {
			"Expected <namespace>/$directoryName/<machine>/<structure> in '$relative'"
		}
		val name = relative.subpath(2, relative.nameCount).joinToString("/")
		require(matchesFileName(name)) { "Expected $fileExtension in '$relative'" }
		val id = ResourceLocation.fromNamespaceAndPath(relative.getName(0).toString(), name.removeSuffix(fileExtension))
		return StructurePatternKey.fromResourceId(id)
	}

	companion object {
		@JvmStatic
		fun fromDirectoryName(directoryName: String): StructureDefinitionType? = entries.firstOrNull { it.directoryName == directoryName }
	}
}
