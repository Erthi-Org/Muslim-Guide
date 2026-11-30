package org.erthi.guide

import android.content.res.Configuration
import android.os.Build
import android.os.Debug
import android.os.SystemClock
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.Locale
import kotlin.math.ceil
import org.junit.Assert.assertEquals
import org.junit.Test

/** Measures the production search index in an instrumented process. */
class SearchPerformanceTest {
    @Test fun measureWarmSearchAndMemory() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val start = SystemClock.elapsedRealtimeNanos()
        val content = GuideContentRepository(context.assets)
        assertEquals(11, content.paths.size)
        val contentLoadNanos = SystemClock.elapsedRealtimeNanos() - start
        val report = StringBuilder("api\tabi\tlocale\tmetric\tsample\tvalue\tunit\n")
        for (language in listOf("ar", "en")) {
            fun sample(metric: String, index: Int, value: Long, unit: String) {
                report.appendLine("${Build.VERSION.SDK_INT}\t${Build.SUPPORTED_ABIS.first()}\t$language\t$metric\t$index\t$value\t$unit")
            }
            val localized = context.createConfigurationContext(Configuration(context.resources.configuration).apply {
                setLocale(Locale.forLanguageTag(language))
            })
            val titles = modules.associateWith { localized.getString(it.title) }
            val activities = modules.associate { it.id to content.activities(it.id, language) }
            fun buildIndex() = GuideSearchIndex(titles, activities, content)

            fun verifyFirst(index: GuideSearchIndex) {
                check(index.find("٢:٤٣", SearchFilter.Verses).verses.single().verse.reference == "2:43")
            }
            // The dashboard already has titles and activities when it creates its lazy index.
            // Alternate ordering to reduce systematic warm-up effects on the two cohorts.
            fun deferredFirst(trial: Int) {
                val deferred = lazy(::buildIndex)
                val started = SystemClock.elapsedRealtimeNanos()
                verifyFirst(deferred.value)
                sample("first_query_including_index", trial, SystemClock.elapsedRealtimeNanos() - started, "ns")
            }
            fun prebuiltFirst(trial: Int) {
                val prebuilt = buildIndex()
                val started = SystemClock.elapsedRealtimeNanos()
                verifyFirst(prebuilt)
                sample("first_query_prebuilt_index", trial, SystemClock.elapsedRealtimeNanos() - started, "ns")
            }
            for (trial in 1..10) {
                if (trial % 2 == 1) {
                    deferredFirst(trial)
                    prebuiltFirst(trial)
                } else {
                    prebuiltFirst(trial)
                    deferredFirst(trial)
                }
            }
            val indexStarted = SystemClock.elapsedRealtimeNanos()
            val index = buildIndex()
            sample("index_build", 1, SystemClock.elapsedRealtimeNanos() - indexStarted, "ns")
            assertEquals(16, index.verses.size)
            val queries = listOf(
                "٢:٤٣" to SearchFilter.Verses,
                "14:40" to SearchFilter.All,
                localized.getString(R.string.learn_prayer) to SearchFilter.Modules,
                content.activities("child", language).first().title to SearchFilter.Activities,
                "zz-unknown" to SearchFilter.All
            )
            val expected = queries.map { (term, filter) -> index.find(term, filter) }
            assertEquals("2:43", expected[0].verses.single().verse.reference)
            assertEquals("14:40", expected[1].verses.single().verse.reference)
            assertEquals("prayer", expected[2].modules.single().id)
            assertEquals("child", expected[3].activities.single().module.id)
            assertEquals(GuideSearchResults(emptyList()), expected[4])
            repeat(100) { queries.forEach { (term, filter) -> index.find(term, filter) } }
            val timings = List(21) { trial ->
                val started = SystemClock.elapsedRealtimeNanos()
                repeat(100) {
                    queries.forEachIndexed { query, (term, filter) ->
                        check(index.find(term, filter) == expected[query])
                    }
                }
                val elapsed = SystemClock.elapsedRealtimeNanos() - started
                sample("lookup_500_with_result_checks", trial + 1, elapsed, "ns")
                elapsed
            }.sorted()
            sample("lookup_500_median", 1, timings[timings.size / 2], "ns")
            sample("lookup_500_p95", 1, timings[ceil(timings.size * 0.95).toInt() - 1], "ns")
            val memory = Debug.MemoryInfo()
            Debug.getMemoryInfo(memory)
            sample("instrumented_process_pss", 1, memory.totalPss.toLong(), "KiB")
            sample("content_load", 1, contentLoadNanos, "ns")
        }
        File(context.cacheDir, "guide-performance.tsv").writeText(report.toString())
    }
}
