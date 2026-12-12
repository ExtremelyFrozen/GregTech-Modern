package com.modularmc.gtpm.data.pattern.binary

import com.modularmc.gtpm.api.multiblock.pattern.model.PatternDefinition
import com.modularmc.gtpm.data.pattern.PatternFiles
import com.modularmc.gtpm.data.pattern.StructurePatternKey

import com.github.luben.zstd.Zstd
import com.github.luben.zstd.ZstdCompressCtx
import com.github.luben.zstd.ZstdException

import java.io.IOException
import java.nio.file.Path

/** One checksummed Zstd frame. The key belongs to the resource index, never to the payload. */
object PatternBinaryCodec {
	internal val maxFileBytes = Zstd.compressBound(PatternFiles.MAX_BYTES.toLong()).toInt()
	private const val COMPRESSION_LEVEL = 3

	@JvmStatic
	@Throws(IOException::class)
	fun read(file: Path, key: StructurePatternKey): PatternDefinition = try {
		decode(key, PatternFiles.read(file, maxFileBytes))
	} catch (e: IOException) {
		throw IOException("Failed to read binary structure at $file: ${e.message}", e)
	}

	@JvmStatic
	@Throws(IOException::class)
	fun write(file: Path, definition: PatternDefinition) = PatternFiles.write(file, encode(definition))

	@JvmStatic
	@Throws(IOException::class)
	fun encode(definition: PatternDefinition): ByteArray {
		val payload = PatternBinaryPayload.encode(definition)
		return try {
			ZstdCompressCtx().use { it.setLevel(COMPRESSION_LEVEL).setChecksum(true).compress(payload) }
		} catch (e: ZstdException) {
			throw IOException("Cannot compress ${definition.key}: ${e.message}", e)
		}
	}

	@JvmStatic
	@Throws(IOException::class)
	fun decode(key: StructurePatternKey, frame: ByteArray): PatternDefinition = try {
		require(frame.size in 1..maxFileBytes) { "Invalid Zstd frame length ${frame.size}" }
		val size = Zstd.getFrameContentSize(frame)
		require(size in 1..PatternFiles.MAX_BYTES.toLong()) { "Invalid Zstd content size $size" }
		require(Zstd.findFrameCompressedSize(frame) == frame.size.toLong()) { "Trailing data after Zstd frame" }
		PatternBinaryPayload.decode(key, Zstd.decompress(frame, size.toInt()))
	} catch (e: ZstdException) {
		throw IOException("Invalid Zstd frame for $key: ${e.message}", e)
	} catch (e: IllegalArgumentException) {
		throw IOException("Invalid binary structure $key: ${e.message}", e)
	} catch (e: IOException) {
		throw IOException("Cannot decode binary structure $key: ${e.message}", e)
	}
}
