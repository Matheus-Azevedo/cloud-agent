package dev.remoteagent.application

import java.util.UUID

internal fun localSecret(): String = "valor-" + UUID.randomUUID()
