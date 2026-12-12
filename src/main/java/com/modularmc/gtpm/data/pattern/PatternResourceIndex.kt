package com.modularmc.gtpm.data.pattern

import com.modularmc.gtpm.api.multiblock.pattern.model.PatternDefinition
import com.modularmc.gtpm.data.pattern.binary.PatternBinaryCodec
import com.modularmc.gtpm.data.pattern.json.PatternJsonCodec

import net.minecraft.resources.ResourceLocation

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap

import java.io.IOException
import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.nio.file.Path
import java.security.MessageDigest
import java.util.Collections
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executor

/** A published mod file owns its key. A disk mirror is never scanned for definitions or promoted to a source. */
internal class PatternResourceIndex(private val roots: List<Path>, private val mirror: Path, private val executor: Executor) {
	class Entry(val type: StructureDefinitionType, val source: Path, val definition: PatternDefinition, val digest: ByteArray)

	data class Selection(val type: StructureDefinitionType? = null, val machine: ResourceLocation? = null, val key: StructurePatternKey? = null) {
		fun includes(format: StructureDefinitionType, candidate: StructurePatternKey): Boolean = (type == null || format == type) && (machine == null || candidate.machineId == machine) && (key == null || candidate == key)
	}

	private data class Resource(val type: StructureDefinitionType, val file: Path)

	fun load(previous: Map<StructurePatternKey, Entry>, selection: Selection): Map<StructurePatternKey, Entry> {
		val resources = Object2ObjectOpenHashMap<StructurePatternKey, Resource>()
		val entries = Object2ObjectOpenHashMap<StructurePatternKey, Entry>()
		for ((key, entry) in previous) {
			if (!selection.includes(entry.type, key)) entries[key] = entry
		}
		for (root in roots) {
			index(root, selection) { key, resource ->
				val conflict = entries[key]?.source ?: resources.putIfAbsent(key, resource)?.file
				check(conflict == null) { "Duplicate structure key '$key' in ${resource.file} and $conflict" }
			}
		}
		if (resources.isEmpty() && (selection.machine != null || selection.key != null)) {
			for ((key, entry) in previous) {
				if (selection.includes(entry.type, key)) removeMirror(key, entry)
			}
			error("Missing ${selection.type} structure definition for ${selection.key ?: selection.machine}")
		}

		// Finish all I/O before publication. Failed loads leave the previous definitions and matchers usable.
		val tasks = resources.map { (key, resource) ->
			CompletableFuture.supplyAsync({ read(key, resource, previous[key]) }, executor)
		}
		CompletableFuture.allOf(*tasks.toTypedArray()).join()
		for (task in tasks) {
			val entry = task.join()
			entries[StructurePatternKey.fromResourceId(entry.definition.structure)] = entry
		}
		for ((key, entry) in previous) {
			if (entries[key]?.type != entry.type) removeMirror(key, entry)
		}
		return Collections.unmodifiableMap(entries)
	}

	private fun index(root: Path, selection: Selection, accept: (StructurePatternKey, Resource) -> Unit) {
		if (selection.key != null && selection.type != null) {
			val file = selection.type.file(root, selection.key)
			if (Files.isRegularFile(file, NOFOLLOW_LINKS)) accept(selection.key, Resource(selection.type, file))
			return
		}
		val directory = if (selection.machine != null && selection.type != null) {
			selection.type.file(root, StructurePatternKey.main(selection.machine)).parent
		} else {
			root
		}
		if (!Files.isDirectory(directory)) return
		Files.find(directory, Int.MAX_VALUE, { _, attributes -> attributes.isRegularFile }).use { files ->
			files.forEach { file ->
				val relative = root.relativize(file)
				if (relative.nameCount < 3) return@forEach
				val type = StructureDefinitionType.fromDirectoryName(relative.getName(1).toString()) ?: return@forEach
				if ((selection.type != null && type != selection.type) || !type.matchesFileName(file.fileName.toString())) return@forEach
				val key = type.key(relative)
				if (selection.includes(type, key)) accept(key, Resource(type, file))
			}
		}
	}

	private fun read(key: StructurePatternKey, resource: Resource, previous: Entry?): Entry {
		val (type, file) = resource
		try {
			val bytes = PatternFiles.read(file, limit(type))
			val digest = digest(bytes)
			val unchanged = previous != null && previous.type == type && previous.digest.contentEquals(digest)
			val definition = if (unchanged) {
				previous.definition
			} else {
				when (type) {
					StructureDefinitionType.JSON -> PatternJsonCodec.read(file, key.resourceId())
					StructureDefinitionType.BINARY_ZSTD -> PatternBinaryCodec.read(file, key.resourceId())
				}
			}
			check(definition.machine == key.machineId && definition.structure == key.resourceId()) { "Pattern identity does not match $key at $file" }
			val target = type.file(mirror, key)
			if (!unchanged || !Files.isRegularFile(target, NOFOLLOW_LINKS)) {
				checkMirror(target, type, key)
				if (!Files.exists(target) || Files.size(target) != bytes.size.toLong() || !bytes.contentEquals(PatternFiles.read(target, limit(type)))) {
					PatternFiles.write(target, bytes)
				}
			}
			return Entry(type, file, definition, digest)
		} catch (e: IOException) {
			throw IOException("Failed to load structure $key at $file: ${e.message}", e)
		}
	}

	private fun removeMirror(key: StructurePatternKey, previous: Entry) {
		val target = previous.type.file(mirror, key)
		if (!Files.isRegularFile(target, NOFOLLOW_LINKS)) return
		checkMirror(target, previous.type, key)
		val limit = limit(previous.type)
		if (Files.size(target) in 1..limit.toLong() && previous.digest.contentEquals(digest(PatternFiles.read(target, limit)))) {
			Files.deleteIfExists(target)
		}
	}

	private fun checkMirror(target: Path, type: StructureDefinitionType, key: StructurePatternKey) {
		check(target.startsWith(mirror) && type.key(mirror.relativize(target)) == key) { "Invalid structure mirror for $key at $target" }
		var path = target
		while (true) {
			if (Files.exists(path, NOFOLLOW_LINKS)) {
				val valid = if (path == target) Files.isRegularFile(path, NOFOLLOW_LINKS) else Files.isDirectory(path, NOFOLLOW_LINKS)
				check(valid && !Files.isSymbolicLink(path)) { "Unsafe structure mirror path at $path" }
			}
			if (path == mirror) break
			path = path.parent
		}
	}

	private fun limit(type: StructureDefinitionType): Int = if (type == StructureDefinitionType.JSON) PatternFiles.MAX_BYTES else PatternBinaryCodec.maxFileBytes

	private fun digest(bytes: ByteArray): ByteArray = MessageDigest.getInstance("SHA-256").digest(bytes)
}
