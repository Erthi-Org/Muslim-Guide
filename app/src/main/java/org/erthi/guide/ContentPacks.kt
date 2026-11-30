package org.erthi.guide

import android.content.Context
import androidx.core.util.AtomicFile
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipInputStream
import org.json.JSONObject

internal data class PackApproval(val id: String, val version: Int, val sha256: String)
internal data class PackResource(val module: String, val title: String, val text: String, val source: String)
internal data class ContentPack(
    val id: String,
    val version: Int,
    val language: String,
    val license: String,
    val reviewReference: String,
    val resources: List<PackResource>
)

internal const val MAX_PACK_BYTES = 512 * 1024

private val packId = Regex("[a-z0-9][a-z0-9-]{0,47}")
private val digestPattern = Regex("[a-f0-9]{64}")
private val languageTag = Regex("[a-z]{2,3}(-[A-Za-z0-9]{2,8}){0,4}")

internal class ContentPackVerifier(
    approvals: List<PackApproval>,
    private val supportedModules: Set<String>,
    private val appVersionCode: Int
) {
    private val pinned = approvals.associateBy { it.sha256 }.also { entries ->
        require(entries.size == approvals.size)
        require(approvals.map { it.id to it.version }.toSet().size == approvals.size)
        require(approvals.all { packId.matches(it.id) && it.version > 0 && digestPattern.matches(it.sha256) })
    }
    val approvedIds = approvals.map { it.id }.toSet()

    fun verify(bytes: ByteArray): ContentPack {
        require(bytes.size <= MAX_PACK_BYTES)
        val approval = pinned[bytes.sha256()] ?: error("The pack digest is outside the approved registry")
        val files = mutableMapOf<String, ByteArray>()
        ZipInputStream(bytes.inputStream()).use { archive ->
            while (true) {
                val entry = archive.nextEntry ?: break
                require(!entry.isDirectory && entry.name in setOf("manifest.json", "resources.json"))
                require(entry.name !in files)
                files[entry.name] = archive.readBounded(192 * 1024)
                archive.closeEntry()
            }
        }
        require(files.size == 2)
        val manifest = files.getValue("manifest.json").asJson()
        require(manifest.integer("schema") == 1)
        require(manifest.string("id") == approval.id && manifest.integer("version") == approval.version)
        require(appVersionCode in manifest.integer("minAppVersionCode")..manifest.integer("maxAppVersionCode"))
        require(manifest.string("reviewStatus") == "approved")
        val declaredFiles = manifest.getJSONObject("files")
        val resourceBytes = files.getValue("resources.json")
        require(declaredFiles.length() == 1 && declaredFiles.getString("resources.json") == resourceBytes.sha256())
        val language = manifest.string("language")
        require(languageTag.matches(language))
        val modules = manifest.getJSONArray("modules")
        val included = List(modules.length()) { modules.get(it) as? String ?: error("Expected a module ID") }.toSet()
        require(included.isNotEmpty() && included.size == modules.length() && supportedModules.containsAll(included))
        val entries = resourceBytes.asJson().getJSONArray("resources")
        require(entries.length() in 1..50)
        val resources = List(entries.length()) { index ->
            val entry = entries.getJSONObject(index)
            val module = entry.string("module")
            require(module in included)
            PackResource(module, entry.text("title", 240), entry.text("text", 12_000), entry.text("source", 1_000))
        }
        require(resources.map { it.module }.toSet() == included)
        return ContentPack(approval.id, approval.version, language, manifest.text("license", 240),
            manifest.text("reviewReference", 240), resources)
    }
}

internal class ContentPackStore(
    private val directory: File,
    private val verifier: ContentPackVerifier
) {
    fun installed(): List<ContentPack> =
        synchronized(diskLock) { verifier.approvedIds.sorted().mapNotNull(::load) }

    fun install(bytes: ByteArray): ContentPack = synchronized(diskLock) {
        val pack = verifier.verify(bytes)
        val current = load(pack.id)
        require(current == null || pack.version > current.version) { "The pack is already current or older" }
        check(directory.isDirectory || directory.mkdirs())
        file(pack.id).writeSnapshot(bytes)
        checkNotNull(load(pack.id)).also { check(it.version == pack.version) }
    }

    fun remove(id: String) = synchronized(diskLock) {
        require(id in verifier.approvedIds)
        file(id).delete()
        check(!file(id).baseFile.exists())
    }

    private fun load(id: String): ContentPack? = runCatching {
        file(id).openRead().use { input -> verifier.verify(input.readBounded(MAX_PACK_BYTES)) }
            .also { require(it.id == id) }
    }.getOrNull()

    private fun file(id: String) = AtomicFile(File(directory, "$id.zip"))

    companion object {
        private val diskLock = Any()

        @Suppress("DEPRECATION")
        fun create(context: Context, modules: Set<String>): ContentPackStore {
            val registry = context.assets.open("approved-content-packs.json").use { it.readBounded(64 * 1024) }.asJson()
            require(registry.integer("schema") == 1)
            val entries = registry.getJSONArray("packs")
            val approvals = List(entries.length()) { index ->
                val row = entries.getJSONObject(index)
                PackApproval(row.string("id"), row.integer("version"), row.string("sha256"))
            }
            val appVersionCode = context.packageManager.getPackageInfo(context.packageName, 0).versionCode
            return ContentPackStore(File(context.filesDir, "content-packs"),
                ContentPackVerifier(approvals, modules, appVersionCode))
        }
    }
}

private fun JSONObject.integer(key: String): Int =
    get(key) as? Int ?: throw IllegalArgumentException("Expected an integer for $key")

private fun JSONObject.string(key: String): String =
    get(key) as? String ?: throw IllegalArgumentException("Expected a string for $key")

private fun JSONObject.text(key: String, limit: Int): String =
    string(key).also { require(it.isNotBlank() && it.length <= limit) }

private fun ByteArray.asJson(): JSONObject = JSONObject(decodeToString(throwOnInvalidSequence = true))

internal fun ByteArray.sha256(): String = MessageDigest.getInstance("SHA-256")
    .digest(this).joinToString("") { "%02x".format(it.toInt() and 0xff) }
