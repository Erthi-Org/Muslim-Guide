package org.erthi.guide

import android.os.ParcelFileDescriptor
import androidx.test.platform.app.InstrumentationRegistry

internal fun captureGuideScreen(name: String) {
    val descriptor = InstrumentationRegistry.getInstrumentation().uiAutomation
        .executeShellCommand("screencap -p /data/local/tmp/erthi-screenshots/$name.png")
    ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { it.readBytes() }
}
