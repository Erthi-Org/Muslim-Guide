package org.erthi.guide

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.io.ByteArrayOutputStream
import java.io.InputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_BACKUP_BYTES = 32 * 1024

@Composable
internal fun LearningDataScreen(model: GuideModel, back: () -> Unit) {
    val resolver = LocalContext.current.contentResolver
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<Int?>(null) }
    var pendingImport by remember { mutableStateOf<LearningProgress?>(null) }
    var confirmDeletion by remember { mutableStateOf(false) }

    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            val backup = model.progress.toBackup()
            busy = true
            status = null
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        requireNotNull(resolver.openOutputStream(uri, "wt")).use {
                            it.write(backup.encodeToByteArray())
                        }
                    }
                    status = R.string.backup_exported
                } catch (error: java.io.IOException) {
                    status = R.string.backup_error
                } catch (error: SecurityException) {
                    status = R.string.backup_error
                } catch (error: IllegalArgumentException) {
                    status = R.string.backup_error
                } finally {
                    busy = false
                }
            }
        }
    }
    val importDocument = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            busy = true
            status = null
            scope.launch {
                try {
                    pendingImport = withContext(Dispatchers.IO) {
                        val text = requireNotNull(resolver.openInputStream(uri)).use(InputStream::readBackup)
                        LearningProgress.fromBackup(text, model.content.paths)
                    }
                } catch (error: kotlinx.coroutines.CancellationException) {
                    throw error
                } catch (error: Exception) {
                    status = R.string.backup_error
                } finally {
                    busy = false
                }
            }
        }
    }
    LazyColumn(Modifier.safeDrawingPadding().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { TextButton(onClick = back) { Text(stringResource(R.string.back)) } }
        item { PageTitle(stringResource(R.string.learning_data)) }
        item { Text(stringResource(R.string.learning_data_description)) }
        item {
            Button(onClick = { export.launch("muslim-guide-progress.json") },
                enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.backup_export))
            }
        }
        item {
            OutlinedButton(onClick = { importDocument.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) },
                enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.backup_import))
            }
        }
        item {
            OutlinedButton(onClick = { confirmDeletion = true }, enabled = !busy,
                modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.learning_delete))
            }
        }
        item {
            val message = if (busy) R.string.loading else status
            if (message != null) Text(stringResource(message),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        }
    }
    val imported = pendingImport
    if (confirmDeletion || imported != null) {
        val deleting = confirmDeletion
        fun dismiss() {
            pendingImport = null
            confirmDeletion = false
        }
        AlertDialog(onDismissRequest = ::dismiss,
            text = { Text(stringResource(if (deleting) R.string.learning_delete_confirm else R.string.backup_replace_confirm)) },
            dismissButton = { TextButton(onClick = ::dismiss) { Text(stringResource(R.string.back)) } },
            confirmButton = {
                TextButton(onClick = {
                    val success = model.replaceProgress(imported ?: LearningProgress())
                    model.dismissSaveError()
                    status = when {
                        !success -> R.string.learning_save_error
                        deleting -> R.string.learning_deleted
                        else -> R.string.backup_imported
                    }
                    dismiss()
                }) { Text(stringResource(if (deleting) R.string.learning_delete else R.string.backup_replace)) }
            })
    }
}

private fun InputStream.readBackup(): String {
    val bytes = ByteArrayOutputStream()
    val buffer = ByteArray(4096)
    while (true) {
        val count = read(buffer)
        if (count < 0) break
        require(bytes.size() + count <= MAX_BACKUP_BYTES) { "Backup exceeds the supported size" }
        bytes.write(buffer, 0, count)
    }
    return bytes.toByteArray().decodeToString(throwOnInvalidSequence = true)
}
