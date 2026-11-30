package org.erthi.guide

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun ContentPacksScreen(model: GuideModel, back: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val store = remember(context, model) { ContentPackStore.create(context, model.content.paths.keys) }
    ContentPacksScreen(store, back)
}

@Composable
internal fun ContentPacksScreen(store: ContentPackStore, back: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope { Dispatchers.Main.immediate }
    var packs by remember { mutableStateOf<List<ContentPack>>(emptyList()) }
    var removePack by remember { mutableStateOf<ContentPack?>(null) }
    var busy by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(store) {
        val installed = withContext(Dispatchers.IO) { store.installed() }
        withContext(Dispatchers.Main.immediate) {
            packs = installed
            busy = false
        }
    }
    fun update(message: Int, operation: () -> Unit) {
        busy = true
        status = null
        scope.launch {
            try {
                packs = withContext(Dispatchers.IO) {
                    operation()
                    store.installed()
                }
                status = message
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                status = R.string.pack_error
            } finally {
                busy = false
            }
        }
    }
    val importPack = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) update(R.string.pack_installed) {
            val bytes = requireNotNull(context.contentResolver.openInputStream(uri))
                .use { it.readBounded(MAX_PACK_BYTES) }
            store.install(bytes)
        }
    }
    LazyColumn(Modifier.safeDrawingPadding().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { TextButton(onClick = back) { Text(stringResource(R.string.back)) } }
        item { PageTitle(stringResource(R.string.content_packs)) }
        item {
            Button(onClick = { importPack.launch(arrayOf("application/zip", "application/octet-stream")) },
                enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.pack_import))
            }
        }
        item {
            val message = if (busy) R.string.loading else status
            if (message != null) Text(stringResource(message),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            if (!busy && packs.isEmpty()) Text(stringResource(R.string.pack_empty))
        }
        packs.forEach { pack ->
            item(key = "pack-${pack.id}") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(pack.id, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
                    Text(stringResource(R.string.pack_version, pack.version, pack.language))
                    Text("${pack.license} · ${pack.reviewReference}")
                    TextButton(onClick = { removePack = pack }, enabled = !busy) {
                        Text(stringResource(R.string.pack_remove))
                    }
                }
            }
            items(pack.resources.size, key = { "${pack.id}-$it" }) { index ->
                val resource = pack.resources[index]
                val module = modules.first { it.id == resource.module }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(module.title), style = MaterialTheme.typography.labelLarge)
                    Text(resource.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                    Text(resource.text, style = MaterialTheme.typography.bodyLarge)
                    Text(resource.source, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
    removePack?.let { pack ->
        AlertDialog(onDismissRequest = { removePack = null },
            text = { Text(stringResource(R.string.pack_remove_confirm, pack.id)) },
            dismissButton = {
                TextButton(onClick = { removePack = null }) { Text(stringResource(R.string.back)) }
            },
            confirmButton = {
                TextButton(onClick = {
                    removePack = null
                    update(R.string.pack_removed) { store.remove(pack.id) }
                }) { Text(stringResource(R.string.pack_remove)) }
            })
    }
}
