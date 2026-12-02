package dev.remoteagent.application

import dev.remoteagent.domain.Opening
import dev.remoteagent.domain.opening

class ReadOpening {
    fun execute(): Opening = opening()
}
