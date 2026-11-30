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
    val appearance = instrumentation.targetContext.getSharedPreferences("appearance", 0)
    val mode = when (appearance.getString("mode", "system")) {
        "light" -> "light"
        "dark" -> "dark"
        else -> if ((configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES)
            "dark" else "light"
    }
    val theme = when {
        name.endsWith("-synthetic") -> "fixture-light"
        appearance.getBoolean("contrast", false) -> "$mode-high-contrast"
        else -> mode
    }
    val file = "/data/local/tmp/erthi-screenshots/$name"
    val metadata = listOf(Build.VERSION.SDK_INT, locale, configuration.screenWidthDp,
        configuration.screenHeightDp, configuration.fontScale, theme).joinToString("_")
    val automation = instrumentation.uiAutomation
    for (command in listOf("screencap -p $file.png", "touch $file.screen-meta.$metadata")) {
        ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
    }
}
