package dev.remoteagent

import java.io.File

internal fun repositoryFile(relativePath: String): File {
    var directory = File(System.getProperty("user.dir"))
    while (true) {
        val candidate = directory.resolve(relativePath)
        if (candidate.isFile) {
            return candidate
        }
        directory = directory.parentFile ?: error("Arquivo não encontrado: $relativePath")
    }
}
