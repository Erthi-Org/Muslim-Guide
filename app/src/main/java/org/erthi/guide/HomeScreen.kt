package org.erthi.guide

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.platform.LocalFocusManager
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
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/** Stable identifiers survive locale changes; no reviewed religious lessons are fabricated. */
data class LearningModule(val id: String, val title: Int)
val modules=listOf(
    LearningModule("child",R.string.child),LearningModule("prayer",R.string.learn_prayer),
    LearningModule("hisn",R.string.hisn),LearningModule("prophets",R.string.prophets),
    LearningModule("manners",R.string.manners),LearningModule("creed",R.string.creed),
    LearningModule("seerah",R.string.seerah),LearningModule("supplications",R.string.supplications),
    LearningModule("zakat",R.string.zakat),LearningModule("fasting",R.string.fasting),LearningModule("hajj",R.string.hajj))

class GuideModel(app: Application) : AndroidViewModel(app) {
    internal val content = GuideContentRepository(app.assets)
    private val store = LearningProgressStore(app.getSharedPreferences("guide-learning-v1", 0))
    internal var progress by mutableStateOf(store.load(content.paths))
        private set
    val favorites: Set<String> get() = progress.favorites
    val goals: Set<String> get() = progress.goals
    val finished: Set<String> get() = progress.finishedGoals
    val completedActivities: Set<String> get() = progress.completedActivities
    internal val readSteps: Set<String> get() = progress.completedReadings
    internal var saveError by mutableStateOf(false)
        private set

    internal fun replaceProgress(updated: LearningProgress): Boolean {
        if (updated == progress) return true
        saveError = !store.save(updated, content.paths.keys)
        if (!saveError) progress = updated
        return !saveError
    }

    internal fun dismissSaveError() { saveError = false }

    internal fun lessonPosition(moduleId: String): String? = progress.positions[moduleId]

    internal fun saveLessonPosition(moduleId: String, step: LessonStep) {
        replaceProgress(progress.copy(positions = progress.positions + (moduleId to step.id)))
    }

    internal fun toggleReading(step: LessonStep.Reading) {
        replaceProgress(progress.copy(completedReadings = readSteps.toggled(step.id)))
    }

    internal fun toggleBookmark(reference: String) {
        replaceProgress(progress.copy(bookmarks = progress.bookmarks.toggled(reference)))
    }

    internal fun markAssessmentPassed(step: LessonStep.Assessment) {
        replaceProgress(progress.copy(passedAssessments = progress.passedAssessments + step.id))
    }

    internal fun isCompleted(step: LessonStep): Boolean = when (step) {
        is LessonStep.Activity -> step.id in completedActivities
        is LessonStep.Reading -> step.id in readSteps
        is LessonStep.Assessment -> step.id in progress.passedAssessments
    }

    fun toggleActivity(id: String) {
        replaceProgress(progress.copy(completedActivities = completedActivities.toggled(id)))
    }

    fun toggleFinished(id: String) {
        if (id in goals) replaceProgress(progress.copy(finishedGoals = finished.toggled(id)))
    }

    fun favorite(id: String) {
        if (id in content.paths) replaceProgress(progress.copy(favorites = favorites.toggled(id)))
    }

    fun goal(id: String) {
        if (id in content.paths) replaceProgress(progress.copy(goals = goals + id))
    }
}

private fun Set<String>.toggled(id: String): Set<String> = if (id in this) this - id else this + id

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
    var lessonOpen by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val browseListState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    val detailListState = rememberLazyListState()
    val pathListState = rememberLazyListState()
    val bitmap = ImageBitmap.imageResource(R.drawable.guide_reference)
    val detail = modules.firstOrNull { it.id == selected }
    val lessonPosition = detail?.let { model.lessonPosition(it.id) }
    LaunchedEffect(lessonOpen, lessonPosition) {
        if (lessonOpen) pathListState.scrollToItem(0)
    }
    val language = androidx.compose.ui.platform.LocalConfiguration.current.locales[0].language
    val activities = remember(model.content, language) {
        modules.associate { it.id to model.content.activities(it.id, language) }
    }
    val activityCounts = activities.mapValues { (_, lessons) ->
        lessons.count { it.id in model.completedActivities }
    }
    val visible = modules.filter {
        (searchFilter in listOf(SearchFilter.All, SearchFilter.Modules) || query.isBlank()) &&
            matchesModuleQuery(stringResource(it.title), query)
    }
    val indexedQuery = remember(query) { indexSearchText(query) }
    val activityMatches = remember(indexedQuery, activities, searchFilter) {
        if (indexedQuery.isEmpty() || searchFilter !in listOf(SearchFilter.All, SearchFilter.Activities)) {
            emptyList()
        } else {
            modules.flatMap { module ->
                activities.getValue(module.id).mapIndexedNotNull { index, activity ->
                    val matches = listOf(activity.title, activity.body).any {
                        matchesIndexedQuery(indexSearchText(it), indexedQuery)
                    }
                    if (matches) ActivityMatch(module, index, activity) else null
                }
            }
        }
    }
    val verseIndex = remember(model.content) {
        modules.flatMap { module ->
            val readings = model.content.paths.getValue(module.id).filterIsInstance<LessonStep.Reading>()
            model.content.verses(readings.flatMap { it.references }).map { verse ->
                VerseMatch(module, verse, indexVerseText(verse.text))
            }
        }
    }
    val verseMatches = remember(indexedQuery, searchFilter, verseIndex) {
        if (searchFilter !in listOf(SearchFilter.All, SearchFilter.Verses)) emptyList()
        else verseIndex.filter {
            matchesIndexedQuery(it.verse.reference, indexedQuery) ||
                matchesIndexedQuery(it.indexedText, indexedQuery)
        }
    }
    fun closeDetail() {
        selected = null
        selectedActivity = null
        selectedVerse = null
        lessonOpen = false
    }
    androidx.activity.compose.BackHandler(selected != null || section != "home" || lessonOpen) {
        when {
            lessonOpen -> lessonOpen = false
            selected != null -> closeDetail()
            section == "sources" -> section = "library"
            else -> section = "home"
        }
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).testTag("guide-root").safeDrawingPadding().imePadding()) {
        BoxWithConstraints(Modifier.weight(1f)) {
            val compact = maxWidth < 320.dp || LocalDensity.current.fontScale >= 1.35f
            val extraArt = if (compact || query.isNotBlank()) 0.dp
                else ((maxHeight - 420.dp).coerceIn(0.dp, 180.dp) / 3f)
            LazyColumn(
                state = when {
                    lessonOpen -> pathListState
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
                    val index = path.indexOfFirst { it.id == lessonPosition }.coerceAtLeast(0)
                    val step = path[index]
                    item(key = "lesson-heading") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { lessonOpen = false }) { Text(stringResource(R.string.back)) }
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
                                    AssessmentCard(
                                        question = model.content.assessment(step.id, language),
                                        englishFallback = language != "en" &&
                                            model.content.assessmentLanguage(step.id, language) == "en",
                                        passed = model.isCompleted(step),
                                        onPass = { model.markAssessmentPassed(step) }
                                    )
                                }
                            }
                        }
                    }
                    item(key = "lesson-controls") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (index > 0) {
                                OutlinedButton(onClick = { model.saveLessonPosition(detail.id, path[index - 1]) },
                                    modifier = Modifier.fillMaxWidth()) {
                                    Text(stringResource(R.string.previous))
                                }
                            }
                            if (index + 1 < path.size) {
                                Button(onClick = { model.saveLessonPosition(detail.id, path[index + 1]) },
                                    modifier = Modifier.fillMaxWidth()) {
                                    Text(stringResource(R.string.next))
                                }
                            }
                            TextButton(onClick = { lessonOpen = false }) { Text(stringResource(detail.title)) }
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
                            val verses = model.content.verses(path.filterIsInstance<LessonStep.Reading>()
                                .flatMap { it.references })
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
                            Text(stringResource(R.string.lesson_progress, path.count(model::isCompleted), path.size))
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
                        Text(stringResource(R.string.no_search_results), color = MaterialTheme.colorScheme.onSurface)
                    }
                } else if (section == "sources") {
                    item(key = "sources") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            TextButton(onClick = { section = "library" }) { Text(stringResource(R.string.back)) }
                            PageTitle(stringResource(R.string.sources))
                            Text(stringResource(R.string.source_credit), modifier = Modifier.semantics { heading() })
                            Text("CC BY 3.0 · Tanzil Project")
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
                            Text(stringResource(R.string.goal_progress, model.finished.size, model.goals.size))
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
                        verseIndex.filter { it.verse.reference in model.progress.bookmarks }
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
                                    Text(stringResource(R.string.lesson_progress, path.count(model::isCompleted), path.size))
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
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp), singleLine = true,
                label = { Text(stringResource(R.string.search)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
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
        GuideNavigation(section, onSettings) { section = it; closeDetail() }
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
private fun GuideNavigation(section: String, onSettings: () -> Unit, navigate: (String) -> Unit) {
    val shape = RoundedCornerShape(28.dp)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp).clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant).border(1.dp, MaterialTheme.colorScheme.outline, shape).padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { tab ->
            val active = tab.id == section
            val tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            Column(
                Modifier.weight(1f).heightIn(min = 52.dp).semantics { selected = active }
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

// Keep the bundled activity order stable because its positions are stored locally.
private enum class SearchFilter(val label: Int) {
    All(R.string.search_all), Modules(R.string.search_modules), Activities(R.string.search_activities),
    Verses(R.string.search_verses)
}

private data class VerseMatch(val module: LearningModule, val verse: QuranVerse, val indexedText: String)

private data class ActivityMatch(val module: LearningModule, val index: Int, val activity: LearningActivity)

@Composable
private fun LearningActivityCard(activity: LearningActivity, model: GuideModel, language: String) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(activity.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            if (language !in listOf("ar", "en")) {
                Text(stringResource(R.string.english_content), style = MaterialTheme.typography.labelMedium)
            }
            Text(activity.body, style = MaterialTheme.typography.bodyLarge)
            CompletionCheckbox(R.string.activity_finished, activity.id in model.completedActivities) {
                model.toggleActivity(activity.id)
            }
        }
    }
}

@Composable
private fun QuranReading(moduleId: String, verses: List<QuranVerse>, model: GuideModel) {
    Text(stringResource(if (moduleId == "supplications") R.string.quran_supplications else R.string.quran_reading),
        color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.semantics { heading() })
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
