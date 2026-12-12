package com.modularmc.gtpm.data.pattern

import com.modularmc.gtpm.GTPM
import com.modularmc.gtpm.api.machine.MultiblockMachineDefinition
import com.modularmc.gtpm.api.multiblock.pattern.match.MultiBlockPattern
import com.modularmc.gtpm.api.multiblock.pattern.model.PatternDefinition
import com.modularmc.gtpm.data.pattern.PatternResourceIndex.Selection
import com.modularmc.gtpm.utils.dev.ResourceReloadDetector

import net.minecraft.resources.ResourceLocation
import net.neoforged.fml.ModList

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap

import java.io.IOException
import java.io.UncheckedIOException
import java.nio.file.Files
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.function.Supplier

object StructureCache {
	@Volatile
	private var futureCache: CompletableFuture<StructureCaches>? = null

	private val LOAD_EXECUTOR = Executors.newVirtualThreadPerTaskExecutor()
	private val reloadInProgress = AtomicBoolean(false)
	private val cacheStateLock = Any()

	private class StructureCaches(val entries: Map<StructurePatternKey, PatternResourceIndex.Entry>, val patterns: ConcurrentHashMap<StructurePatternKey, MultiBlockPattern> = ConcurrentHashMap()) {
		val binaryCount = entries.values.count { it.type == StructureDefinitionType.BINARY_ZSTD }
		val jsonCount = entries.size - binaryCount
	}

	@JvmStatic
	fun loadAsync() {
		val loading = synchronized(cacheStateLock) {
			if (futureCache != null || !reloadInProgress.compareAndSet(false, true)) return
			startInitialLoad()
		}
		loading.whenComplete { caches, throwable ->
			try {
				if (throwable != null) {
					clearFailedCache(loading)
					GTPM.LOGGER.error("Failed to load pattern cache", unwrapReloadException(throwable))
				} else {
					GTPM.LOGGER.info("Loaded binary patterns: {}", caches.binaryCount)
					GTPM.LOGGER.info("Loaded json patterns: {}", caches.jsonCount)
				}
			} finally {
				reloadInProgress.set(false)
			}
		}
	}

	/** Called under cacheStateLock. All concurrent first readers join this one load. */
	private fun startInitialLoad(): CompletableFuture<StructureCaches> = CompletableFuture.supplyAsync({
		StructureCaches(index().load(emptyMap(), Selection()))
	}, LOAD_EXECUTOR).also { futureCache = it }

	private fun index(): PatternResourceIndex {
		val roots = ModList.get()?.modFiles.orEmpty()
			.map { it.file.findResource("multiblock").toAbsolutePath().normalize() }
			.filter(Files::isDirectory)
			.distinct()
		val mirror = GTPM.GTCEU_FOLDER.resolve("multiblock-cache").toAbsolutePath().normalize()
		return PatternResourceIndex(roots, mirror, LOAD_EXECUTOR)
	}

	private fun requireCaches(): StructureCaches {
		val loading = futureCache ?: synchronized(cacheStateLock) { futureCache ?: startInitialLoad() }
		return try {
			joinOrThrow(loading)
		} catch (e: Throwable) {
			clearFailedCache(loading)
			throw e
		}
	}

	private fun clearFailedCache(loading: CompletableFuture<StructureCaches>) {
		synchronized(cacheStateLock) {
			if (futureCache === loading) futureCache = null
		}
	}

	@JvmStatic
	@Throws(IOException::class)
	fun reloadAll(): Int = reload(Selection())

	@JvmStatic
	@Throws(IOException::class)
	fun reloadType(type: StructureDefinitionType): Int = reload(Selection(type))

	@JvmStatic
	@Throws(IOException::class)
	fun reloadMachine(type: StructureDefinitionType, machineId: ResourceLocation): Int = reload(Selection(type, machineId))

	@JvmStatic
	@Throws(IOException::class)
	fun reload(type: StructureDefinitionType, key: StructurePatternKey): Boolean = reload(Selection(type, key = key)) == 1

	private fun reload(selection: Selection): Int = runReloadTask {
		runOnVirtualThread {
			val current = requireCaches()
			val entries = index().load(current.entries, selection)
			val retained = ConcurrentHashMap<StructurePatternKey, MultiBlockPattern>()
			if (selection.type != null) {
				for ((key, pattern) in current.patterns) {
					val entry = entries[key] ?: continue
					if (!selection.includes(entry.type, key)) retained[key] = pattern
				}
			}
			futureCache = CompletableFuture.completedFuture(StructureCaches(entries, retained))
			entries.count { (key, entry) -> selection.includes(entry.type, key) }
		}
	}

	@JvmStatic
	fun resolvePattern(key: StructurePatternKey, definition: MultiblockMachineDefinition, javaPattern: MultiBlockPattern): MultiBlockPattern {
		val caches = requireCaches()
		val source = caches.entries[key]?.definition ?: return javaPattern
		return caches.patterns.computeIfAbsent(key) {
			StructurePatternResolver.rebuildPattern(definition, key, javaPattern, source)
		}.also { it.condition = javaPattern.condition }
	}

	@JvmStatic
	fun getActiveSource(key: StructurePatternKey): StructureDefinitionSource {
		val entry = requireCaches().entries[key] ?: error("No structure resource found for $key")
		return StructureDefinitionSource.fromDefinitionType(entry.type)
	}

	@JvmStatic
	fun getActiveSources(machineId: ResourceLocation): Map<StructurePatternKey, StructureDefinitionSource> {
		val result = Object2ObjectOpenHashMap<StructurePatternKey, StructureDefinitionSource>()
		for ((key, entry) in requireCaches().entries) {
			if (key.machineId == machineId) result[key] = StructureDefinitionSource.fromDefinitionType(entry.type)
		}
		return result
	}

	@JvmStatic
	fun getBinaryCacheSize(): Int = requireCaches().binaryCount

	@JvmStatic
	fun getJsonCacheSize(): Int = requireCaches().jsonCount

	@JvmStatic
	fun getPatternDefinition(key: StructurePatternKey): PatternDefinition? = requireCaches().entries[key]?.definition

	private fun <T> runReloadTask(action: () -> T): T {
		check(GTPM.isDev() && GTPM.isClientSide()) {
			"Structure cache reload is only available in development client environment"
		}
		check(reloadInProgress.compareAndSet(false, true)) {
			"Structure cache reload task is already running"
		}
		try {
			return action()
		} finally {
			reloadInProgress.set(false)
		}
	}

	@Throws(IOException::class)
	private fun <T> runOnVirtualThread(action: () -> T): T {
		val resultFuture = CompletableFuture<T>()
		val reloadFutureSupplier = Supplier {
			CompletableFuture.runAsync({
				try {
					resultFuture.complete(action())
				} catch (t: Throwable) {
					resultFuture.completeExceptionally(t)
					throw t
				}
			}, LOAD_EXECUTOR)
		}
		try {
			ResourceReloadDetector.regenerateResourcesOnReload(reloadFutureSupplier).join()
			return joinOrThrow(resultFuture)
		} catch (e: Throwable) {
			throwReloadException(e)
		}
	}

	private fun <T> joinOrThrow(future: CompletableFuture<T>): T {
		try {
			return future.join()
		} catch (e: Throwable) {
			throwReloadException(e)
		}
	}

	private fun throwReloadException(throwable: Throwable): Nothing {
		when (val cause = unwrapReloadException(throwable)) {
			is IOException -> throw cause
			is RuntimeException -> throw cause
			is Error -> throw cause
			else -> throw RuntimeException(cause)
		}
	}

	private tailrec fun unwrapReloadException(throwable: Throwable): Throwable {
		val cause = when (throwable) {
			is CompletionException -> throwable.cause
			is ExecutionException -> throwable.cause
			is UncheckedIOException -> throwable.cause
			else -> null
		}
		return if (cause == null) throwable else unwrapReloadException(cause)
	}
}
