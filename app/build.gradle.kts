import java.security.MessageDigest
import java.time.LocalDate
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins { id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose") }
val quranSourceDate = providers.fileContents(rootProject.layout.projectDirectory.file("docs/CONTENT_REGISTRY.json")).asText.map { text ->
    val registry = JsonSlurper().parseText(text) as Map<*, *>
    val entries = (registry["entries"] as List<*>).filterIsInstance<Map<*, *>>()
    val asset = entries.single { it["path"] == "app/src/main/assets/quran/dua-uthmani-1.1.txt" }
    LocalDate.parse(asset["last_content_change"] as String).toString()
}
android {
 namespace = "org.erthi.guide"
 compileSdk = 36
 defaultConfig {
  applicationId = "org.erthi.guide"
  minSdk = 26
  targetSdk = 36
  versionCode = 2
  versionName = "0.1.0-alpha.1"
  resValue("string", "quran_source_revision_date", quranSourceDate.get())
  testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
 }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 buildFeatures { compose = true }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
 implementation(platform("androidx.compose:compose-bom:2024.12.01"))
 implementation("androidx.activity:activity-compose:1.9.3")
 implementation("androidx.appcompat:appcompat:1.7.0")
 implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
 implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
 implementation("androidx.navigation:navigation-compose:2.8.5")
 implementation("androidx.compose.ui:ui")
 implementation("androidx.compose.foundation:foundation")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.compose.material:material-icons-extended")
 testImplementation("junit:junit:4.13.2")
 androidTestImplementation(platform("androidx.compose:compose-bom:2024.12.01"))
 androidTestImplementation("androidx.compose.ui:ui-test-junit4")
 androidTestImplementation("androidx.test.ext:junit:1.2.1")
 androidTestImplementation("androidx.test:runner:1.6.2")
 debugImplementation("androidx.compose.ui:ui-test-manifest")
}
// Register only test variants until the separately reviewed production policy is approved.
androidComponents {
    beforeVariants(selector().withBuildType("release")) { variant ->
        variant.enable = false
    }
}

val requireReleaseReview = tasks.register("requireReleaseReview") { doLast { error("Production release requires content, rights, privacy and device review. Build Debug for testing.") } }
tasks.configureEach { if (name in setOf("assembleRelease", "bundleRelease", "packageRelease")) dependsOn(requireReleaseReview) }

tasks.register("dependencyInventory") {
    group = "verification"
    doLast {
        val approved = mapOf("androidx." to "Apache-2.0", "org.jetbrains.kotlin" to "Apache-2.0", "org.jetbrains.kotlinx" to "Apache-2.0",
            "org.jetbrains" to "Apache-2.0", "com.google.guava" to "Apache-2.0", "com.google.errorprone" to "Apache-2.0",
            "com.google.code.findbugs" to "Apache-2.0", "com.google.j2objc" to "Apache-2.0", "com.google.android" to "Apache-2.0")
        val artifacts = configurations.getByName("debugRuntimeClasspath").resolvedConfiguration
            .resolvedArtifacts.sortedBy { it.moduleVersion.id.toString() + ":" + it.file.name }
        val digests = artifacts.associateWith { artifact ->
            val digest = MessageDigest.getInstance("SHA-256")
            artifact.file.inputStream().use { input ->
                val buffer = ByteArray(8192)
                var count = input.read(buffer)
                while (count != -1) {
                    digest.update(buffer, 0, count)
                    count = input.read(buffer)
                }
            }
            digest.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
        }
        val rows = artifacts.map { artifact ->
            val id = artifact.moduleVersion.id
            val license = approved.entries.firstOrNull { id.group.startsWith(it.key) }?.value
                ?: error("Dependency license review required: $id")
            "$id\t$license\t${digests.getValue(artifact)}"
        }
        val output = layout.buildDirectory.file("dependency-inventory.tsv").get().asFile
        output.parentFile.mkdirs()
        output.writeText("coordinate\tlicense-policy\tsha256\n" + rows.joinToString("\n") + "\n")

        val components = artifacts.map { artifact ->
            val id = artifact.moduleVersion.id
            val purl = "pkg:maven/${id.group}/${id.name}@${id.version}"
            val qualifiers = listOfNotNull(
                artifact.classifier?.let { "classifier=$it" },
                "type=${artifact.extension}"
            ).joinToString("&")
            mapOf(
                "type" to "library",
                "bom-ref" to "$purl?$qualifiers",
                "group" to id.group,
                "name" to id.name,
                "version" to id.version,
                "purl" to "$purl?$qualifiers",
                "hashes" to listOf(mapOf("alg" to "SHA-256", "content" to digests.getValue(artifact)))
            )
        }
        val uniqueComponents = components.groupBy { it.getValue("bom-ref") }.values.map { group ->
            check(group.distinct().size == 1) { "Conflicting Debug artifacts share ${group.first()["bom-ref"]}" }
            group.first()
        }
        val bom = mapOf(
            "bomFormat" to "CycloneDX",
            "specVersion" to "1.5",
            "version" to 1,
            "metadata" to mapOf("component" to mapOf(
                "type" to "application",
                "name" to "org.erthi.guide",
                "version" to (android.defaultConfig.versionName ?: "0.1.0-alpha") + "-debug"
            )),
            "components" to uniqueComponents
        )
        layout.buildDirectory.file("debug-runtime.cdx.json").get().asFile
            .writeText(JsonOutput.prettyPrint(JsonOutput.toJson(bom)) + "\n")
    }
}
