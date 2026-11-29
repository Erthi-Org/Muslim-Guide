import java.security.MessageDigest

plugins {
 id("com.android.application") version "8.10.1" apply false
 id("org.jetbrains.kotlin.android") version "2.4.21" apply false
 id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
}

tasks.register("buildToolingInventory") {
    description = "Record the resolved Android build-plugin classpath and tool versions."
    val report = project(":app").layout.buildDirectory.file("build-tooling-inventory.tsv")
    outputs.file(report)
    outputs.upToDateWhen { false }
    doLast {
        val classpath = buildscript.configurations.getByName("classpath")
        val entries = classpath.resolvedConfiguration.resolvedArtifacts.map { artifact ->
            val hash = MessageDigest.getInstance("SHA-256")
            artifact.file.inputStream().use { input ->
                val buffer = ByteArray(8192)
                var size = input.read(buffer)
                while (size != -1) {
                    hash.update(buffer, 0, size)
                    size = input.read(buffer)
                }
            }
            val digest = hash.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
            "${artifact.moduleVersion.id}\t${artifact.file.name}\t$digest"
        }.sorted()
        check(entries.isNotEmpty()) { "The Android build-plugin classpath is empty" }
        report.get().asFile.apply {
            parentFile.mkdirs()
            writeText(
                "# Gradle ${gradle.gradleVersion}\n" +
                    "# Java ${System.getProperty("java.runtime.version")}\n" +
                    "coordinate\tfilename\tsha256\n" + entries.joinToString("\n") + "\n"
            )
        }
    }
}
