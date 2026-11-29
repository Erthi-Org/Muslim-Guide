import java.security.MessageDigest

buildscript {
    dependencies {
        // Keep Netty's build-tool modules aligned. These constraints do not enter the APK.
        classpath(platform("io.netty:netty-bom:4.1.137.Final"))
        constraints {
            add("classpath", "com.google.guava:guava:33.7.2-jre")
            add("classpath", "org.apache.commons:commons-compress:1.26.0")
            add("classpath", "org.apache.commons:commons-lang3:3.18.0")
            add("classpath", "org.bitbucket.b_c:jose4j:0.9.6")
            add("classpath", "org.bouncycastle:bcpkix-jdk18on:1.85")
            add("classpath", "org.bouncycastle:bcprov-jdk18on:1.85")
            add("classpath", "org.jdom:jdom2:2.0.6.1")
        }
    }
}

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
