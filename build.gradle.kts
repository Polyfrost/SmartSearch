import de.undercouch.gradle.tasks.download.Download
import de.undercouch.gradle.tasks.download.Verify
import net.fabricmc.loom.build.nesting.NestableJarGenerationTask
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
    kotlin("plugin.compose")
    id("de.undercouch.download") version "5.7.0"
}

polyfrost {
    oneconfig()
    fabricApi = false
    // the Fabric jar runs on every Fabric version, so its name shouldn't carry the one it was built against
    jarVersion = "{version}+{loaderId}"
    publishing {
        displayName = "{version}"
        versionNumber = "{version}+{loaderId}"
    }
}

dependencies {
    implementation(platform(libs.langchain4j.bom))
    include(platform(libs.langchain4j.bom))
    implementation(libs.bundles.embedding) {
        isTransitive = false
    }
    include(libs.bundles.embedding)

    implementation(libs.bundles.database) {
        isTransitive = false
    }
    include(libs.bundles.database)

    testImplementation(kotlin("test"))
}

// shortcut: the plugin's fabric-loader-junit runs every test in Knot, which loads kotlin-test's JUnit 5 asserter from the
// wrong class loader, so kotlin.test falls back to its default asserter instead; drop this once plain tests run outside Knot
configurations.testRuntimeClasspath {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-test-junit5")
}

tasks.test {
    // forward -Deval.* to the test JVM so the search evaluation sweep can be switched on from the command line
    systemProperties(providers.systemPropertiesPrefixedBy("eval.").get())
    systemProperty("DJL_CACHE_DIR", layout.buildDirectory.dir("djl").get().asFile.absolutePath)
    // DJL phones home from EC2 runners, which also loads its engine registry and breaks under the Knot test class loader
    systemProperty("OPT_OUT_TRACKING", "true")
    testLogging {
        showStandardStreams = true
    }
}

val embeddingModelFiles = mapOf(
    "onnx/model_int8.onnx" to "e6aa5e656466a73d7c3111e9a3378bd13e5b93af30eaac2b3f13fd56692589a1",
    "tokenizer.json" to "91f1def9b9391fdabe028cd3f3fcc4efd34e5d1f08c3bf2de513ebb5911a1854",
)
val embeddingModelDir = layout.buildDirectory.dir("downloaded-models/models/arctic-embed-xs")

val downloadEmbeddingModel = tasks.register<Download>("downloadEmbeddingModel") {
    src(embeddingModelFiles.keys.map { "https://huggingface.co/Snowflake/snowflake-arctic-embed-xs/resolve/main/$it" })
    dest(embeddingModelDir)
    overwrite(false)
    onlyIfModified(true)
    tempAndMove(true)
}

val verifyEmbeddingModel = tasks.register("verifyEmbeddingModel") {
    dependsOn(downloadEmbeddingModel)
}
for ((path, sha256) in embeddingModelFiles) {
    val name = path.substringAfterLast('/')
    val verifyTask = tasks.register<Verify>("verifyEmbeddingModel${name.replaceFirstChar { it.uppercase() }}") {
        dependsOn(downloadEmbeddingModel)
        src(embeddingModelDir.map { it.file(name) }.get().asFile)
        algorithm("SHA-256")
        checksum(sha256)
    }
    verifyEmbeddingModel.configure { dependsOn(verifyTask) }
}

sourceSets.main {
    resources {
        srcDir(files(layout.buildDirectory.dir("downloaded-models")).builtBy(verifyEmbeddingModel))
    }
}

tasks.named<Jar>("sourcesJar") {
    exclude("models/**")
}

tasks.named<NestableJarGenerationTask>("processIncludeJars") {
    // almost no consumer PCs run Linux on ARM, and the macOS debug symbols are useless to players; dropping both saves about 10 MB
    val excludedEntries = listOf(
        "ai/onnxruntime/native/linux-aarch64/",
        "native/lib/linux-aarch64/cpu", // tokenizer lib
        "ai/onnxruntime/native/osx-aarch64/libonnxruntime.dylib.dSYM",
        "ai/onnxruntime/native/osx-aarch64/libonnxruntime4j_jni.dylib.dSYM",
    )
    val outputDir = outputDirectory
    doLast {
        outputDir.get().asFile.walkTopDown().filter { it.isFile && it.extension == "jar" }.forEach { jar ->
            val stripped = File(jar.parentFile, "${jar.name}.stripped")
            var removed = false
            ZipFile(jar).use { zip ->
                ZipOutputStream(stripped.outputStream().buffered()).use { out ->
                    for (entry in zip.entries()) {
                        if (excludedEntries.any { entry.name.startsWith(it) }) {
                            removed = true
                            continue
                        }
                        out.putNextEntry(ZipEntry(entry).apply { compressedSize = -1 })
                        if (!entry.isDirectory) zip.getInputStream(entry).use { it.copyTo(out) }
                        out.closeEntry()
                    }
                }
            }
            if (removed) {
                stripped.copyTo(jar, overwrite = true)
            }
            stripped.delete()
        }
    }
}

loom {
    uncompressNestedJars = true
}
