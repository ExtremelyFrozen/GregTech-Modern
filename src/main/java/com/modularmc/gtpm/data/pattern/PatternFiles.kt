package com.modularmc.gtpm.data.pattern

import java.io.EOFException
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption

/** Shared bounds and replacement policy for published files and their on-disk mirrors. */
internal object PatternFiles {
	const val MAX_BYTES = 16 * 1024 * 1024

	fun read(file: Path, limit: Int): ByteArray = Files.newByteChannel(file).use { channel ->
		val size = channel.size()
		if (size !in 1..limit.toLong()) throw IOException("Invalid structure file length $size (limit $limit) at $file")
		val buffer = ByteBuffer.allocate(size.toInt())
		while (buffer.hasRemaining()) {
			if (channel.read(buffer) < 0) throw EOFException("Truncated structure file at $file")
		}
		if (channel.size() != size) throw IOException("Structure file changed while reading $file")
		buffer.array()
	}

	fun write(file: Path, bytes: ByteArray) {
		val target = file.toAbsolutePath().normalize()
		val parent = target.parent ?: throw IOException("Missing structure file parent: $file")
		Files.createDirectories(parent)
		val temporary = Files.createTempFile(parent, target.fileName.toString(), ".tmp")
		try {
			FileChannel.open(temporary, StandardOpenOption.WRITE).use { channel ->
				val buffer = ByteBuffer.wrap(bytes)
				while (buffer.hasRemaining()) channel.write(buffer)
				channel.force(true)
			}
			Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
		} finally {
			Files.deleteIfExists(temporary)
		}
	}
}
