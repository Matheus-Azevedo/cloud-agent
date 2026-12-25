package dev.remoteagent.data.credencial

import java.io.File

class LegacyCredential(
    private val file: File,
) {
    fun discard() {
        if (file.exists()) {
            file.delete()
        }
    }
}
