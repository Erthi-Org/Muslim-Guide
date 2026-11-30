package org.erthi.guide

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.platform.LocalConfiguration
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

private data class Art(val x: Int, val y: Int, val w: Int, val h: Int, val color: Long = 0xFF0C3464)

// Source rectangles contain illustrations only. Text and controls are native Compose elements.
private val moduleArt = mapOf(
    "child" to Art(34, 405, 244, 211, 0xFF40217C),
    "prayer" to Art(320, 403, 231, 209, 0xFF094D81),
    "hisn" to Art(591, 401, 238, 213, 0xFF075B49),
    "prophets" to Art(35, 799, 169, 110, 0xFF754717),
    "manners" to Art(244, 800, 163, 108, 0xFF075847),
    "creed" to Art(453, 800, 166, 107),
    "seerah" to Art(659, 799, 167, 111, 0xFF263A83),
    "supplications" to Art(36, 1010, 167, 112, 0xFF552A79),
    "zakat" to Art(244, 1011, 164, 108, 0xFF0C564F),
    "fasting" to Art(453, 1009, 166, 110, 0xFF30317C),
    "hajj" to Art(660, 1009, 166, 111)
)

@Composable
private fun ReferenceArt(bitmap: ImageBitmap, art: Art, modifier: Modifier) {
    val painter = remember(bitmap, art) {
        BitmapPainter(bitmap, IntOffset(art.x, art.y), IntSize(art.w, art.h))
    }
    Image(painter, contentDescription = null, modifier = modifier, contentScale = ContentScale.Crop)
}

@Composable
fun HomeScreen(
    onSettings: () -> Unit,
    onLearningData: () -> Unit,
    onContentPacks: () -> Unit,
    model: GuideModel = viewModel()
) {
    var section by rememberSaveable { mutableStateOf("home") }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedVerse by rememberSaveable { mutableStateOf<String?>(null) }
    var searchFilter by rememberSaveable { mutableStateOf(SearchFilter.All) }
    var selectedActivity by rememberSaveable { mutableStateOf<Int?>(null) }
    var unitReviewOpen by rememberSaveable { mutableStateOf(false) }
    var reviewPosition by rememberSaveable { mutableStateOf<String?>(null) }
    var lessonOpen by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val browseListState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    val detailListState = rememberLazyListState()
    val pathListState = rememberLazyListState()
    val reviewListState = rememberLazyListState()
    val navigationFocus = remember { FocusRequester() }
    val bitmap = ImageBitmap.imageResource(R.drawable.guide_reference)
    val detail = modules.firstOrNull { it.id == selected }
    val lessonPosition = detail?.let { model.lessonPosition(it.id) }
    LaunchedEffect(lessonOpen, lessonPosition, reviewPosition) {
        if (lessonOpen) pathListState.scrollToItem(0)
    }
    val language = androidx.compose.ui.platform.LocalConfiguration.current.locales[0].language
    val activities = remember(model.content, language) {
        modules.associate { it.id to model.content.activities(it.id, language) }
    }
    val activityCounts = activities.mapValues { (_, lessons) ->
        lessons.count { it.id in model.completedActivities }
    }
    val titles = modules.associateWith { stringResource(it.title) }
    val searchIndex = remember(titles, activities, model.content) {
        lazy { GuideSearchIndex(titles, activities, model.content) }
    }
    val results = remember(query, searchFilter, searchIndex) {
        if (query.isBlank()) GuideSearchResults(modules) else searchIndex.value.find(query, searchFilter)
    }
    val visible = results.modules
    val activityMatches = results.activities
    val verseMatches = results.verses
    fun closeDetail() {
        selected = null
        selectedActivity = null
        selectedVerse = null
        lessonOpen = false
        unitReviewOpen = false
        reviewPosition = null
    }
    fun closeLesson() {
        lessonOpen = false
        reviewPosition = null
    }
    androidx.activity.compose.BackHandler(selected != null || section != "home" || lessonOpen) {
        when {
            lessonOpen -> closeLesson()
            unitReviewOpen -> unitReviewOpen = false
            selected != null -> closeDetail()
            section == "sources" -> section = "library"
            else -> section = "home"
        }
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).testTag("guide-root").semantics { isTraversalGroup = true }.safeDrawingPadding().imePadding()) {
        BoxWithConstraints(Modifier.weight(1f)) {
            val compact = maxWidth < 320.dp || LocalDensity.current.fontScale >= 1.35f
            val extraArt = if (compact || query.isNotBlank()) 0.dp
                else ((maxHeight - 420.dp).coerceIn(0.dp, 180.dp) / 3f)
            LazyColumn(
                state = when {
                    lessonOpen -> pathListState
                    unitReviewOpen -> reviewListState
                    detail != null -> detailListState
                    section == "home" && query.isNotBlank() -> searchListState
                    else -> browseListState
                },
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (detail != null && lessonOpen) {
                    val path = model.content.paths.getValue(detail.id)
                    val position = if (unitReviewOpen) reviewPosition else lessonPosition
                    val index = path.indexOfFirst { it.id == position }.coerceAtLeast(0)
                    fun moveTo(step: LessonStep) {
                        if (unitReviewOpen) reviewPosition = step.id
                        else model.saveLessonPosition(detail.id, step)
                    }
                    val step = path[index]
                    item(key = "lesson-heading") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = ::closeLesson) { Text(stringResource(R.string.back)) }
                            if (path.all(model::isCompleted)) {
                                Text(stringResource(R.string.lesson_all_done),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                            }
                            Text(stringResource(R.string.lesson_step, index + 1, path.size),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite })
                        }
                    }
                    item(key = step.id) {
                        when (step) {
                            is LessonStep.Activity -> LearningActivityCard(
                                activities.getValue(detail.id).first { it.id == step.id }, model, language)
                            is LessonStep.Reading -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                QuranReading(detail.id, model.content.verses(step.references), model)
                                CompletionCheckbox(R.string.reading_finished, model.isCompleted(step)) {
                                    model.toggleReading(step)
                                }
                            }
                            is LessonStep.Assessment -> {
                                if (path.any { it.id in step.prerequisites && !model.isCompleted(it) }) {
                                    Text(stringResource(R.string.assessment_prerequisites))
                                } else {
                                    val question = remember(model.content, step.id, language) {
                                        model.content.assessment(step.id, language)
                                    }
                                    AssessmentCard(
                                        question = question,
                                        englishFallback = language != "en" &&
                                            model.content.assessmentLanguage(step.id, language) == "en",
                                        passed = model.isCompleted(step),
                                        attempt = model.progress.assessmentAttempts[step.id] ?: question.emptyAttempt(),
                                        onAttemptChanged = { model.saveAssessmentAttempt(question, it) }
                                    )
                                }
                            }
                        }
                    }
                    item(key = "lesson-controls") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (index > 0) {
                                OutlinedButton(onClick = { moveTo(path[index - 1]) },
                                    modifier = Modifier.fillMaxWidth()) {
                                    Text(stringResource(R.string.previous))
                                }
                            }
                            if (index + 1 < path.size) {
                                Button(onClick = { moveTo(path[index + 1]) },
                                    modifier = Modifier.fillMaxWidth()) {
                                    Text(stringResource(R.string.next))
                                }
                            }
                            TextButton(onClick = ::closeLesson) {
                                Text(stringResource(if (unitReviewOpen) R.string.unit_review else detail.title))
                            }
                        }
                    }
                } else if (detail != null && unitReviewOpen) {
                    val path = model.content.paths.getValue(detail.id)
                    item(key = "review-heading") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { unitReviewOpen = false }) {
                                Text(stringResource(R.string.back))
                            }
                            PageTitle(stringResource(R.string.unit_review))
                            Text(titles.getValue(detail))
                            UnitProgress(path.count(model::isCompleted), path.size)
                        }
                    }
                    items(path.size, key = { path[it].id }) { index ->
                        val step = path[index]
                        val label = when (step) {
                            is LessonStep.Activity -> activities.getValue(detail.id).first { it.id == step.id }.title
                            is LessonStep.Reading -> step.references.joinToString()
                            is LessonStep.Assessment -> stringResource(R.string.unit_assessment)
                        }
                        val status = stringResource(
                            if (model.isCompleted(step)) R.string.step_complete else R.string.step_incomplete
                        )
                        OutlinedButton(onClick = {
                            reviewPosition = step.id
                            lessonOpen = true
                        }, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.fillMaxWidth()) {
                                Text(stringResource(R.string.lesson_step, index + 1, path.size))
                                val labelStyle = MaterialTheme.typography.bodyLarge
                                Text(label, style = if (step is LessonStep.Reading)
                                    labelStyle.copy(textDirection = TextDirection.Ltr) else labelStyle)
                                Text(status, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                } else if (detail != null) {
                    item(key = "detail") {
                        val done = detail.id in model.finished
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            TextButton(onClick = ::closeDetail) { Text(stringResource(R.string.back), color = MaterialTheme.colorScheme.primary) }
                            val lessons = activities.getValue(detail.id)
                            val path = model.content.paths.getValue(detail.id)
                            val cursor = lessonPosition
                            val focused = selectedActivity?.let(lessons::getOrNull)
                            val verses = model.content.versesInModule(detail.id)
                            val verse = verses.firstOrNull { it.reference == selectedVerse }
                            if (verse != null) {
                                PageTitle(stringResource(detail.title))
                                QuranReading(detail.id, listOf(verse), model)
                                return@Column
                            }
                            if (focused != null) {
                                LearningActivityCard(focused, model, language)
                                TextButton(onClick = { selectedActivity = null }) {
                                    Text(stringResource(detail.title))
                                }
                                QuranReading(detail.id, verses, model)
                                return@Column
                            }
                            PageTitle(stringResource(detail.title))
                            Text(stringResource(R.string.lesson_objectives),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.semantics { heading() })
                            Text(stringResource(R.string.lesson_objectives_read))
                            Text(stringResource(R.string.lesson_objectives_practice))
                            Button(
                                onClick = {
                                    if (cursor == null) model.saveLessonPosition(detail.id, path.first())
                                    lessonOpen = true
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(if (cursor == null) R.string.lesson_start else R.string.lesson_resume))
                            }
                            UnitProgress(path.count(model::isCompleted), path.size)
                            OutlinedButton(onClick = { unitReviewOpen = true },
                                modifier = Modifier.fillMaxWidth()) {
                                Text(stringResource(R.string.unit_review))
                            }
                            Text(stringResource(
                                R.string.unit_outline,
                                pluralStringResource(R.plurals.unit_activities, lessons.size, lessons.size),
                                pluralStringResource(R.plurals.unit_verses, verses.size, verses.size)
                            ))
                            lessons.forEach { LearningActivityCard(it, model, language) }

                            Button(onClick = { model.goal(detail.id) }, enabled = detail.id !in model.goals) {
                                Text(stringResource(if (detail.id in model.goals) R.string.target_saved else R.string.goal))
                            }
                            if (detail.id in model.goals) {
                                GoalCompletion(done) { model.toggleFinished(detail.id) }
                            }
                            FavoriteButton(detail, model)
                            QuranReading(detail.id, verses, model)
                        }
                    }
                } else if (section == "home") {
                    if (query.isBlank()) {
                        item(key = "hero") { GuideHero(bitmap, onSettings) }
                        moduleRows(visible.take(3), if (compact) 2 else 3, bitmap, true, extraArt) { selected = it.id }
                        moduleRows(visible.drop(3), if (compact) 2 else 4, bitmap, false, extraArt) { selected = it.id }
                    } else {
                        item(key = "search-filters") {
                            Row(Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SearchFilter.entries.forEach { filter ->
                                    FilterChip(selected = searchFilter == filter,
                                        onClick = { searchFilter = filter },
                                        label = { Text(stringResource(filter.label)) },
                                        modifier = Modifier.heightIn(min = 48.dp))
                                }
                            }
                        }
                        moduleRows(visible, if (compact) 2 else 3, bitmap, false) { selected = it.id }
                        items(activityMatches, key = { "activity-${it.module.id}-${it.index}" }) { result ->
                            Surface(
                                onClick = {
                                    selected = result.module.id
                                    selectedActivity = result.index
                                },
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(result.activity.title, style = MaterialTheme.typography.titleMedium)
                                    Text(stringResource(result.module.title), style = MaterialTheme.typography.bodyMedium)
                                    ActivityLanguageNotice(language)
                                }
                            }
                        }
                    }
                    if (query.isNotBlank()) {
                        items(verseMatches, key = { "verse-${it.verse.reference}" }) { result ->
                            Surface(onClick = {
                                selected = result.module.id
                                selectedVerse = result.verse.reference
                            }, modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(16.dp)) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(result.verse.reference, style = MaterialTheme.typography.labelLarge
                                        .copy(textDirection = TextDirection.Ltr))
                                    Text(result.verse.text, maxLines = 2,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl))
                                    Text(stringResource(result.module.title), style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                    if (visible.isEmpty() && activityMatches.isEmpty() && verseMatches.isEmpty()) item {
                        Text(stringResource(R.string.no_search_results), color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                    }
                } else if (section == "sources") {
                    item(key = "sources") {
                        val title = stringResource(R.string.sources)
                        Column(Modifier.semantics { paneTitle = title },
                            verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            TextButton(onClick = { section = "library" }) { Text(stringResource(R.string.back)) }
                            PageTitle(title)
                            Text(stringResource(R.string.source_credit), modifier = Modifier.semantics { heading() })
                            Text("CC BY 3.0 · Tanzil Project")
                            val locale = LocalConfiguration.current.locales[0]
                            val revisionDate = LocalDate.parse(stringResource(R.string.quran_source_revision_date))
                            val formatted = remember(locale, revisionDate) {
                                revisionDate.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale))
                            }
                            Text(stringResource(R.string.quran_source_updated, formatted))
                            Text(stringResource(R.string.quran_scholarly_pending))
                            Text(stringResource(R.string.activity_source), modifier = Modifier.semantics { heading() })
                            Text("Apache-2.0 · Erthi")
                            Text(stringResource(R.string.pending))
                        }
                    }
                } else {
                    val title = when (section) {
                        "favorites" -> R.string.favorites
                        "progress" -> R.string.progress
                        else -> R.string.library
                    }
                    item(key = "section-title") {
                        Text(stringResource(title), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.semantics { heading() })
                        if (section == "progress") {
                            Text(pluralStringResource(R.plurals.goal_progress, model.goals.size, model.finished.size, model.goals.size))
                            Text(stringResource(R.string.activity_progress, activityCounts.values.sum(), activities.values.sumOf { it.size }))
                            OutlinedButton(onClick = onLearningData) { Text(stringResource(R.string.learning_data)) }
                        }
                    }
                    val list = when (section) {
                        "favorites" -> modules.filter { it.id in model.favorites }
                        "progress" -> modules.filter {
                            it.id in model.goals || model.content.paths.getValue(it.id).any(model::isCompleted)
                        }
                        else -> modules
                    }
                    val savedVerses = if (section == "favorites") {
                        model.content.moduleVerses(modules).filter { it.verse.reference in model.progress.bookmarks }
                    } else emptyList()
                    if (list.isEmpty() && savedVerses.isEmpty()) item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(if (section == "favorites") R.string.favorites_hint else R.string.goals_hint))
                            Button(onClick = { section = "library" }) { Text(stringResource(R.string.library)) }
                        }
                    }
                    if (savedVerses.isNotEmpty()) {
                        item(key = "bookmark-heading") {
                            Text(stringResource(R.string.bookmarked_verses), style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.semantics { heading() })
                        }
                        items(savedVerses, key = { "bookmark-${it.verse.reference}" }) { result ->
                            OutlinedButton(onClick = {
                                selected = result.module.id
                                selectedVerse = result.verse.reference
                            }, modifier = Modifier.fillMaxWidth()) {
                                Text("${stringResource(result.module.title)} · ${result.verse.reference}")
                            }
                        }
                    }
                    if (section == "library") {
                        item(key = "source-link") {
                            OutlinedButton(onClick = { section = "sources" }, modifier = Modifier.fillMaxWidth()) {
                                Text(stringResource(R.string.sources))
                            }
                        }
                        item(key = "content-packs") {
                            OutlinedButton(onClick = onContentPacks, modifier = Modifier.fillMaxWidth()) {
                                Text(stringResource(R.string.content_packs))
                            }
                        }
                        moduleRows(list, if (compact) 2 else 4, bitmap, false) { selected = it.id }
                    } else {
                        items(list, key = { it.id }) { module ->
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                IllustratedModule(module, bitmap, Modifier.fillMaxWidth(), false) { selected = module.id }
                                if (section == "progress") {
                                    Text(stringResource(R.string.activity_progress, activityCounts.getValue(module.id), activities.getValue(module.id).size))
                                    val path = model.content.paths.getValue(module.id)
                                    UnitProgress(path.count(model::isCompleted), path.size)
                                    if (module.id in model.goals) GoalCompletion(module.id in model.finished) {
                                        model.toggleFinished(module.id)
                                    }
                                } else FavoriteButton(module, model)
                            }
                        }
                    }
                }
            }
        }
        if (section == "home" && detail == null) {
            val focusManager = LocalFocusManager.current
            val keyboard = LocalSoftwareKeyboardController.current
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                    .onPreviewKeyEvent { event ->
                        if (event.key != Key.Tab) return@onPreviewKeyEvent false
                        if (event.type == KeyEventType.KeyDown) {
                            if (event.isShiftPressed) focusManager.moveFocus(FocusDirection.Previous)
                            else navigationFocus.requestFocus()
                        }
                        true
                    }
                    .semantics { traversalIndex = -1f }, singleLine = true,
                label = { Text(stringResource(R.string.search)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    focusManager.clearFocus()
                    keyboard?.hide()
                }),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = if (query.isEmpty()) null else ({
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Close, stringResource(R.string.clear_search))
                    }
                }),
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedLabelColor = MaterialTheme.colorScheme.primary, unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    focusedLeadingIconColor = MaterialTheme.colorScheme.primary, unfocusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                    focusedTrailingIconColor = MaterialTheme.colorScheme.primary, unfocusedTrailingIconColor = MaterialTheme.colorScheme.primary,
                    focusedBorderColor = MaterialTheme.colorScheme.primary, unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        }
        GuideNavigation(section, onSettings, navigationFocus) { section = it; closeDetail() }
    }
    if (model.saveError) {
        AlertDialog(onDismissRequest = model::dismissSaveError,
            text = { Text(stringResource(R.string.learning_save_error)) },
            confirmButton = {
                TextButton(onClick = model::dismissSaveError) { Text(stringResource(R.string.back)) }
            })
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.moduleRows(
    modules: List<LearningModule>, columns: Int, bitmap: ImageBitmap,
    featured: Boolean, extraArt: Dp = 0.dp, open: (LearningModule) -> Unit
) {
    items(modules.chunked(columns), key = { row -> "row-" + row.first().id }) { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.asReversed().forEach { module ->
                IllustratedModule(module, bitmap, Modifier.weight(1f), featured, extraArt) { open(module) }
            }
            repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun GuideHero(bitmap: ImageBitmap, onSettings: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.background)))
    ) {
        ReferenceArt(bitmap, Art(0, 152, 177, 227),
            Modifier.align(Alignment.BottomEnd).width(77.dp).height(104.dp))
        ReferenceArt(bitmap, Art(715, 152, 147, 227),
            Modifier.align(Alignment.BottomStart).width(67.dp).height(104.dp))
        IconButton(onClick = onSettings, modifier = Modifier.align(Alignment.TopStart)) {
            Icon(Icons.Default.Settings, stringResource(R.string.settings), tint = MaterialTheme.colorScheme.primary)
        }
        Column(Modifier.align(Alignment.TopCenter).padding(horizontal = 48.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            ReferenceArt(bitmap, Art(327, 43, 212, 158), Modifier.size(width = 88.dp, height = 66.dp))
            Text(stringResource(R.string.app_name), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black,
                style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() })
            Text(stringResource(R.string.guide_tagline), color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Box(Modifier.width(74.dp).height(2.dp).background(MaterialTheme.colorScheme.primary))
        }
    }
}

@Composable
private fun IllustratedModule(
    module: LearningModule, bitmap: ImageBitmap, modifier: Modifier, featured: Boolean,
    extraArt: Dp = 0.dp, onClick: (() -> Unit)? = null
) {
    val art = moduleArt.getValue(module.id)
    val shape = RoundedCornerShape(if (featured) 20.dp else 14.dp)
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.background.luminance() < .5f
    val color = lerp(scheme.surface, Color(art.color), if (dark) .7f else .15f)
    val interactive = if (onClick == null) Modifier else Modifier.clickable(role = Role.Button, onClick = onClick)
    Column(
        modifier.clip(shape).background(Brush.verticalGradient(listOf(color, scheme.surface)))
            .border(1.dp, color.copy(alpha = .86f), shape).then(interactive),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ReferenceArt(bitmap, art, Modifier.fillMaxWidth().height((if (featured) 88.dp else 48.dp) + extraArt))
        Box(Modifier.fillMaxWidth().heightIn(min = if (featured) 44.dp else 36.dp).padding(4.dp),
            contentAlignment = Alignment.Center) {
            Text(stringResource(module.title), color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, style = if (featured) MaterialTheme.typography.titleSmall else MaterialTheme.typography.labelMedium)
        }
    }
}

private data class GuideTab(val id: String, val label: Int, val icon: ImageVector)
private val tabs = listOf(
    GuideTab("progress", R.string.progress, Icons.Default.BarChart),
    GuideTab("favorites", R.string.favorites, Icons.Default.BookmarkBorder),
    GuideTab("home", R.string.home, Icons.Default.Home),
    GuideTab("library", R.string.library, Icons.AutoMirrored.Filled.MenuBook),
    GuideTab("settings", R.string.more, Icons.Default.Apps)
)

@Composable
private fun GuideNavigation(
    section: String,
    onSettings: () -> Unit,
    firstDestinationFocus: FocusRequester,
    navigate: (String) -> Unit
) {
    if (LocalDensity.current.fontScale >= 1.5f) {
        var menuOpen by rememberSaveable { mutableStateOf(false) }
        OutlinedButton(onClick = { menuOpen = true },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
                .focusRequester(firstDestinationFocus)) {
            Icon(Icons.Default.Menu, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.guide_navigation))
        }
        if (menuOpen) {
            AlertDialog(
                onDismissRequest = { menuOpen = false },
                title = { Text(stringResource(R.string.guide_navigation)) },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        for (tab in tabs) {
                            TextButton(
                                onClick = {
                                    menuOpen = false
                                    if (tab.id == "settings") onSettings() else navigate(tab.id)
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                    .semantics { selected = tab.id == section }
                            ) {
                                Icon(tab.icon, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(tab.label))
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { menuOpen = false }) { Text(stringResource(R.string.back)) }
                }
            )
        }
        return
    }
    val shape = RoundedCornerShape(28.dp)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp).clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant).border(1.dp, MaterialTheme.colorScheme.outline, shape).padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically
    ) {
    tabs.forEachIndexed { index, tab ->
            val active = tab.id == section
            val tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            Column(
                Modifier.weight(1f).heightIn(min = 52.dp).semantics { selected = active }
                    .then(if (index == 0) Modifier.focusRequester(firstDestinationFocus) else Modifier)
                    .clickable(role = Role.Tab) { if (tab.id == "settings") onSettings() else navigate(tab.id) }
                    .padding(horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(Modifier.size(32.dp).background(if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent, CircleShape),
                    contentAlignment = Alignment.Center) {
                    Icon(tab.icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                }
                Text(stringResource(tab.label), color = tint, style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun LearningActivityCard(activity: LearningActivity, model: GuideModel, language: String) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(activity.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            ActivityLanguageNotice(language)
            Text(activity.body, style = MaterialTheme.typography.bodyLarge)
            CompletionCheckbox(R.string.activity_finished, activity.id in model.completedActivities) {
                model.toggleActivity(activity.id)
            }
        }
    }
}

@Composable
private fun ActivityLanguageNotice(language: String) {
    if (language != "ar" && language != "en") {
        Text(stringResource(R.string.english_content), style = MaterialTheme.typography.labelMedium)
    }
}

@Suppress("DEPRECATION")
@Composable
private fun QuranReading(moduleId: String, verses: List<QuranVerse>, model: GuideModel) {
    val clipboard = LocalClipboardManager.current
    Text(stringResource(if (moduleId == "supplications") R.string.quran_supplications else R.string.quran_reading),
        color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.semantics { heading() })
    Text(stringResource(R.string.quran_language), style = MaterialTheme.typography.labelMedium)
    verses.forEach { verse ->
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectionContainer {
                    Text(verse.text, color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleLarge.copy(textDirection = TextDirection.Rtl),
                        textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                }
                Text(verse.reference, color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium.copy(textDirection = TextDirection.Ltr))
                TextButton(onClick = { clipboard.setText(AnnotatedString(verse.text)) }) {
                    Text(stringResource(R.string.copy_verse))
                }
                CompletionCheckbox(R.string.bookmark_verse, verse.reference in model.progress.bookmarks) {
                    model.toggleBookmark(verse.reference)
                }
            }
        }
    }
    Text(stringResource(R.string.quran_scholarly_pending), color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text("Tanzil Project · https://tanzil.net", color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium)
}

@Composable
private fun GoalCompletion(done: Boolean, change: () -> Unit) =
    CompletionCheckbox(R.string.goal_finished, done, change)

@Composable
private fun CompletionCheckbox(label: Int, done: Boolean, change: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .toggleable(value = done, role = Role.Checkbox, onValueChange = { change() }),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = done, onCheckedChange = null, modifier = Modifier.padding(end = 8.dp))
        Text(stringResource(label), color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable private fun FavoriteButton(module:LearningModule,model:GuideModel) {
    val checked=module.id in model.favorites
    OutlinedButton(onClick={model.favorite(module.id)},modifier=Modifier.fillMaxWidth().semantics { selected = checked },
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)) {
        Icon(if(checked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,null)
        Spacer(Modifier.width(8.dp));Text(stringResource(if(checked) R.string.remove_favorite else R.string.add_favorite))
    }
}

@Composable
private fun UnitProgress(completed: Int, total: Int) {
    Text(
        stringResource(
            if (completed == total) R.string.unit_complete else R.string.lesson_progress,
            completed, total
        ),
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    )
}
