package org.polyfrost.smartsearch.model

import java.nio.file.attribute.FileTime
import kotlin.io.path.createTempDirectory
import kotlin.io.path.getLastModifiedTime
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.readBytes
import kotlin.io.path.setLastModifiedTime
import kotlin.io.path.writeBytes
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

private const val PROPERTY = "onnxruntime.native.path"

class OrtNativesTest {

    @Test
    fun rewritesOnlyDamagedLibraries() {
        val dir = createTempDirectory("natives")
        try {
            withGameDirOrtNatives(dir) { assertEquals(dir.toAbsolutePath().toString(), System.getProperty(PROPERTY)) }
            assertEquals(null, System.getProperty(PROPERTY), "the game dir should not leak to other ORT users")

            val (damaged, intact) = dir.listDirectoryEntries().sorted()
            val original = damaged.readBytes()
            damaged.writeBytes(ByteArray(original.size))
            val old = FileTime.fromMillis(0)
            intact.setLastModifiedTime(old)

            withGameDirOrtNatives(dir) {}
            assertContentEquals(original, damaged.readBytes(), "damaged libraries should be replaced")
            assertEquals(old, intact.getLastModifiedTime(), "intact libraries should not be rewritten")
        } finally {
            dir.toFile().deleteRecursively()
        }
    }
}
