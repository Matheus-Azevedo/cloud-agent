package dev.remoteagent.application

import dev.remoteagent.domain.ListedRepository

class RepositoryMemory {
    private var items: List<ListedRepository>? = null

    @Synchronized
    fun read(): List<ListedRepository>? = items

    @Synchronized
    fun save(value: List<ListedRepository>) {
        items = value
    }

    @Synchronized
    fun clear() {
        items = null
    }
}
