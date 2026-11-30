package org.erthi.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

internal enum class GuideInformation(val title: Int, val sections: List<Pair<Int, Int>>) {
    Privacy(R.string.guide_privacy, listOf(
        R.string.saved to R.string.guide_privacy_device,
        R.string.learning_data to R.string.guide_privacy_backup
    )),
    Help(R.string.guide_help, listOf(
        R.string.guide_learning to R.string.guide_help_lesson,
        R.string.search to R.string.guide_help_search,
        R.string.guide_accessibility to R.string.guide_help_accessibility
    )),
    About(R.string.guide_about, listOf(
        R.string.app_name to R.string.identity,
        R.string.guide_contact to R.string.guide_contact_address,
        R.string.sources to R.string.review_notice
    ))
}

@Composable
internal fun GuideInformationScreen(info: GuideInformation, back: () -> Unit) {
    LazyColumn(Modifier.safeDrawingPadding().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { TextButton(onClick = back) { Text(stringResource(R.string.back)) } }
        item { PageTitle(stringResource(info.title)) }
        for ((headingId, body) in info.sections) {
            item {
                Text(stringResource(headingId), style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() }.padding(bottom = 4.dp))
                Text(stringResource(body), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
