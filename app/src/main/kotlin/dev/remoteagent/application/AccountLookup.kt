package dev.remoteagent.application

import dev.remoteagent.domain.Validation

fun interface AccountLookup {
    fun lookup(secret: String): Validation
}
