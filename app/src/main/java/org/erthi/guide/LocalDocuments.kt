package org.erthi.guide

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
