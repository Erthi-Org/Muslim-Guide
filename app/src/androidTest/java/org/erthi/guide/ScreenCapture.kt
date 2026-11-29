package org.erthi.guide

import android.content.res.Configuration
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.test.platform.app.InstrumentationRegistry

internal fun captureGuideScreen(name: String, display: Configuration? = null) {
    require(name.matches(Regex("[a-z0-9-]+")))
    val instrumentation = InstrumentationRegistry.getInstrumentation()
    val configuration = display ?: instrumentation.targetContext.resources.configuration
    val locale = configuration.locales[0].toLanguageTag()
    require(locale.matches(Regex("[A-Za-z0-9-]+")))
    val file = "/data/local/tmp/erthi-screenshots/$name"
    val metadata = listOf(Build.VERSION.SDK_INT, locale, configuration.screenWidthDp,
        configuration.screenHeightDp, configuration.fontScale).joinToString("_")
    val automation = instrumentation.uiAutomation
    for (command in listOf("screencap -p $file.png", "touch $file.screen-meta.$metadata")) {
        ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
    }
}
