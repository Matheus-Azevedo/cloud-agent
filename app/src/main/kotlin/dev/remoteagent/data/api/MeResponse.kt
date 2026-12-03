package dev.remoteagent.data.api

import dev.remoteagent.domain.Account
import dev.remoteagent.domain.Validation
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private val meJson =
    Json {
        ignoreUnknownKeys = true
    }

@Serializable
data class MeBody(
    val apiKeyName: String? = null,
    val userEmail: String? = null,
)

fun accountFromMe(body: String): Account? {
    val parsed =
        try {
            meJson.decodeFromString<MeBody>(body)
        } catch (error: SerializationException) {
            return null
        }
    val name = parsed.apiKeyName?.takeIf { name -> name.isNotBlank() } ?: return null
    val email = parsed.userEmail?.takeIf { value -> value.isNotBlank() }
    return Account(keyName = name, email = email)
}

fun validationFromResponse(
    status: Int,
    body: String,
): Validation {
    if (status == 401) {
        return Validation.Rejected
    }
    if (status == 403) {
        return Validation.Forbidden
    }
    if (status != 200) {
        return Validation.Unexpected
    }
    val account = accountFromMe(body) ?: return Validation.Unexpected
    return Validation.Accepted(account)
}

fun validationFromTransportFailure(): Validation = Validation.Offline
