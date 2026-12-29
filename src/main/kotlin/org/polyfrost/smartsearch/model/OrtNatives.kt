package org.polyfrost.smartsearch.model

import ai.djl.util.Platform
import ai.onnxruntime.OrtEnvironment
import org.polyfrost.smartsearch.SmartSearchClient
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.Path
import kotlin.io.path.absolutePathString
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readBytes
import kotlin.io.path.writeBytes

private const val NATIVE_PATH_PROPERTY = "onnxruntime.native.path"

/**
 * Makes ONNX Runtime load its libraries from [dir] instead of unpacking them to a new temp folder every launch.
 * Windows can't delete a loaded DLL, so ORT's own cleanup on exit leaves ~15MB behind each time.
 */
internal fun <T> withGameDirOrtNatives(dir: Path = Path("smartsearch-db", "natives"), block: () -> T): T {
    if (System.getProperty(NATIVE_PATH_PROPERTY) != null) return block()
    runCatching { unpackOrtNatives(dir) }.onFailure {
        SmartSearchClient.LOGGER.warn("Failed to unpack ONNX Runtime, using the temp folder instead", it)
        return block()
    }
    System.setProperty(NATIVE_PATH_PROPERTY, dir.absolutePathString())
    try {
        return block()
    } finally {
        System.clearProperty(NATIVE_PATH_PROPERTY)
    }
}

private fun unpackOrtNatives(dir: Path) {
    val platform = Platform.detectPlatform("tokenizers").classifier.replace("x86_64", "x64")
    dir.createDirectories()
    for (library in listOf("onnxruntime", "onnxruntime4j_jni", "onnxruntime_providers_shared")) {
        val name = System.mapLibraryName(library)
        val resource = OrtEnvironment::class.java.getResourceAsStream("/ai/onnxruntime/native/$platform/$name")
        // only bundled for Windows
        if (resource == null && library == "onnxruntime_providers_shared") continue
        val bytes = checkNotNull(resource) { "$name is not bundled for $platform" }.use { it.readBytes() }

        // comparing contents also catches ORT updates and damaged files
        val target = dir.resolve(name)
        if (target.exists() && target.readBytes().contentEquals(bytes)) continue
        val partial = dir.resolve("$name.part")
        partial.writeBytes(bytes)
        Files.move(partial, target, StandardCopyOption.REPLACE_EXISTING)
    }
}
