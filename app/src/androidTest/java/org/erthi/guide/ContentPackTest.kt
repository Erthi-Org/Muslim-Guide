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
        val first = fixture(version = 1)
        val next = fixture(version = 2)
        val directory = Files.createTempDirectory(
            InstrumentationRegistry.getInstrumentation().targetContext.cacheDir.toPath(), "pack-test"
        ).toFile()
        try {
            val store = ContentPackStore(directory, verifier(first, next))
            assertEquals(1, store.install(first).version)
            assertTrue(runCatching { store.install(fixture(version = 3)) }.isFailure)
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
        val normal = fixture(version = 1)
        assertTrue(runCatching { ContentPackVerifier(emptyList(), setOf("child"), 1).verify(normal) }.isFailure)
        for (rejected in listOf(
            fixture(version = 1, minApp = 2),
            fixture(version = 1, extraEntry = true),
            fixture(version = 1, declaredDigest = "0".repeat(64))
        )) {
            assertTrue(runCatching { verifier(rejected).verify(rejected) }.isFailure)
        }
    }

    private fun verifier(vararg archives: ByteArray): ContentPackVerifier = ContentPackVerifier(
        archives.mapIndexed { index, bytes -> PackApproval("course-fixture", index + 1, bytes.sha256()) },
        setOf("child"),
        1
    )

    private fun fixture(
        version: Int,
        minApp: Int = 1,
        extraEntry: Boolean = false,
        declaredDigest: String? = null
    ): ByteArray {
        val resource = JSONObject()
            .put("module", "child")
            .put("title", "Sort colors")
            .put("text", "Sort the red and blue cards into two groups.")
            .put("source", "Synthetic test fixture")
        val resources = JSONObject().put("resources", JSONArray().put(resource)).toString().encodeToByteArray()
        val manifest = JSONObject()
            .put("schema", 1)
            .put("id", "course-fixture")
            .put("version", version)
            .put("minAppVersionCode", minApp)
            .put("maxAppVersionCode", maxOf(minApp, 1))
            .put("reviewStatus", "approved")
            .put("reviewReference", "test-only")
            .put("license", "Apache-2.0")
            .put("language", "en")
            .put("modules", JSONArray(listOf("child")))
            .put("files", JSONObject().put("resources.json", declaredDigest ?: resources.sha256()))
        val bytes = ByteArrayOutputStream()
        ZipOutputStream(bytes).use { zip ->
            val entries = buildMap {
                put("manifest.json", manifest.toString().encodeToByteArray())
                put("resources.json", resources)
                if (extraEntry) put("unexpected.txt", byteArrayOf(0))
            }
            for ((name, content) in entries) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content)
                zip.closeEntry()
            }
        }
        return bytes.toByteArray()
    }
}
