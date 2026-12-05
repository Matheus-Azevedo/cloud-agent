package dev.remoteagent.application

import dev.remoteagent.domain.Account

interface CredentialVault {
    fun save(
        secret: String,
        account: Account,
    )

    fun load(): Account?

    fun readSecret(): String?

    fun delete()
}
