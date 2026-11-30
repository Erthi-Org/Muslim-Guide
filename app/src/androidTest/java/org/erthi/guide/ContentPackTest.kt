package org.erthi.guide

import androidx.test.platform.app.InstrumentationRegistry
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentPackTest {
    @Test fun verifiesInstallsUpgradesAndRemovesApprovedOfflineResources() {
        val first = contentPackFixture(version = 1)
        val next = contentPackFixture(version = 2)
        val directory = Files.createTempDirectory(
            InstrumentationRegistry.getInstrumentation().targetContext.cacheDir.toPath(), "pack-test"
        ).toFile()
        try {
            val store = ContentPackStore(directory, fixturePackVerifier(first, next))
            assertEquals(1, store.install(first).version)
            assertTrue(runCatching { store.install(contentPackFixture(version = 3)) }.isFailure)
            assertEquals(1, store.installed().single().version)
            assertEquals(2, store.install(next).version)
            assertTrue(runCatching { store.install(first) }.isFailure)
            assertEquals(2, store.installed().single().version)
            store.remove("course-fixture")
            assertTrue(store.installed().isEmpty())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test fun rejectsUnapprovedIncompatibleAndUnexpectedContent() {
        val normal = contentPackFixture(version = 1)
        assertTrue(runCatching { ContentPackVerifier(emptyList(), setOf("child"), 1).verify(normal) }.isFailure)
        for (rejected in listOf(
            contentPackFixture(version = 1, minApp = 2),
            contentPackFixture(version = 1, extraEntry = true),
            contentPackFixture(version = 1, declaredDigest = "0".repeat(64))
        )) {
            assertTrue(runCatching { fixturePackVerifier(rejected).verify(rejected) }.isFailure)
        }
    }

    @Test fun rejectsFilesOverBothLimitsAndNonRootEntryNames() {
        val normal = contentPackFixture(version = 1)
        assertTrue(runCatching { fixturePackVerifier(normal).verify(ByteArray(MAX_PACK_BYTES + 1)) }.isFailure)
        for (rejected in listOf(
            contentPackFixture(version = 1, resourceText = "x".repeat(192 * 1024)),
            contentPackFixture(version = 1, resourcePath = "nested/resources.json"),
            contentPackFixture(version = 1, resourcePath = "./resources.json"),
            contentPackFixture(version = 1, manifestVersion = "1"),
            contentPackFixture(version = 1, moduleIds = listOf("child", "child"))
        )) {
            assertTrue(runCatching { fixturePackVerifier(rejected).verify(rejected) }.isFailure)
        }
        assertTrue(runCatching { fixturePackVerifier(normal, normal) }.isFailure)
        val duplicate = InstrumentationRegistry.getInstrumentation().context.assets.open("duplicate-pack-entry.zip")
            .use { it.readBytes() }
        assertTrue(runCatching { fixturePackVerifier(duplicate).verify(duplicate) }.isFailure)
    }

    @Test fun failedUpdateLeavesInstalledPackAndCanBeRetried() {
        val first = contentPackFixture(version = 1)
        val second = contentPackFixture(version = 2)
        val directory = Files.createTempDirectory(
            InstrumentationRegistry.getInstrumentation().targetContext.cacheDir.toPath(), "pack-failure"
        ).toFile()
        try {
            val store = ContentPackStore(directory, fixturePackVerifier(first, second))
            store.install(first)
            val staging = java.io.File(directory, "course-fixture.zip.new")
            assertTrue(staging.mkdir())
            java.io.File(staging, "occupied").writeText("fixture")
            assertTrue(runCatching { store.install(second) }.isFailure)
            assertEquals(1, store.installed().single().version)
            staging.deleteRecursively()
            assertEquals(2, store.install(second).version)
        } finally {
            directory.deleteRecursively()
        }
    }
}

internal fun fixturePackVerifier(vararg archives: ByteArray): ContentPackVerifier = ContentPackVerifier(
    archives.mapIndexed { index, bytes -> PackApproval("course-fixture", index + 1, bytes.sha256()) },
    setOf("child"),
    1
)

internal fun contentPackFixture(
    version: Int,
    minApp: Int = 1,
    manifestVersion: Any = version,
    extraEntry: Boolean = false,
    resourcePath: String = "resources.json",
    resourceText: String = "Sort the red and blue cards into two groups.",
    moduleIds: List<String> = listOf("child"),
    declaredDigest: String? = null
): ByteArray {
    val resource = JSONObject()
        .put("module", "child")
        .put("title", "Sort colors")
        .put("text", resourceText)
        .put("source", "Synthetic test fixture")
    val resources = JSONObject().put("resources", JSONArray().put(resource)).toString().encodeToByteArray()
    val manifest = JSONObject()
        .put("schema", 1)
        .put("id", "course-fixture")
        .put("version", manifestVersion)
        .put("minAppVersionCode", minApp)
        .put("maxAppVersionCode", maxOf(minApp, 1))
        .put("reviewStatus", "approved")
        .put("reviewReference", "test-only")
        .put("license", "Apache-2.0")
        .put("language", "en")
        .put("modules", JSONArray(moduleIds))
        .put("files", JSONObject().put("resources.json", declaredDigest ?: resources.sha256()))
    val bytes = ByteArrayOutputStream()
    ZipOutputStream(bytes).use { zip ->
        val entries = buildMap {
            put("manifest.json", manifest.toString().encodeToByteArray())
            put(resourcePath, resources)
            if (extraEntry) put("unexpected.txt", byteArrayOf(0))
        }
        for ((name, content) in entries) {
            zip.putNextEntry(ZipEntry(name).apply { time = 0 })
            zip.write(content)
            zip.closeEntry()
        }
    }
    return bytes.toByteArray()
}
