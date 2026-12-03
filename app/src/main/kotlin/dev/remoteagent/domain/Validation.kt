package dev.remoteagent.domain

sealed class Validation {
    data class Accepted(
        val account: Account,
    ) : Validation()

    data object Rejected : Validation()

    data object Forbidden : Validation()

    data object Offline : Validation()

    data object Unexpected : Validation()
}
