package org.erthi.guide

import androidx.core.util.AtomicFile
import java.io.ByteArrayOutputStream
import java.io.InputStream

internal fun InputStream.readBounded(maxBytes: Int): ByteArray {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(4096)
    while (true) {
        val count = read(buffer)
        if (count < 0) return output.toByteArray()
        require(output.size() + count <= maxBytes) { "Document exceeds the supported size" }
        output.write(buffer, 0, count)
    }
}
internal fun AtomicFile.writeSnapshot(bytes: ByteArray) {
    val output = startWrite()
    try {
        output.write(bytes)
        output.fd.sync()
        finishWrite(output)
    } catch (error: Exception) {
        failWrite(output)
        throw error
    }
}
