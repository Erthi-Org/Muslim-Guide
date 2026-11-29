package org.erthi.guide

import android.net.Uri

internal enum class BackupFixture {
    Valid, Truncated, Malformed, Oversized, Duplicate, Interrupted, Incompatible, Export;

    val uri: Uri
        get() = Uri.Builder().scheme("content").authority(BackupFixtureProvider.AUTHORITY)
            .appendPath(name).build()
}
