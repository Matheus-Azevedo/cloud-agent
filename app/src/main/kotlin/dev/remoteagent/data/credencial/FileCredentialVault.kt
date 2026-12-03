package dev.remoteagent.data.credencial

import dev.remoteagent.application.CredentialVault
import dev.remoteagent.domain.Account
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

private val vaultJson = Json

@Serializable
class StoredPayload(
    val secret: String,
    val keyName: String,
    val email: String? = null,
) {
    override fun toString(): String = "StoredPayload"
}

class FileCredentialVault(
    private val file: File,
    private val keys: SecretKeySource,
) : CredentialVault {
    override fun save(
        secret: String,
        account: Account,
    ) {
        val payload =
            StoredPayload(
                secret = secret,
                keyName = account.keyName,
                email = account.email,
            )
        val plaintext = vaultJson.encodeToString(payload).encodeToByteArray()
        file.writeBytes(AesGcm().encrypt(keys.current(), plaintext))
    }

    override fun load(): Account? {
        if (!file.isFile) {
            return null
        }
        val plaintext = AesGcm().decrypt(keys.current(), file.readBytes())
        val payload = vaultJson.decodeFromString<StoredPayload>(plaintext.decodeToString())
        return Account(keyName = payload.keyName, email = payload.email)
    }

    override fun delete() {
        file.delete()
    }
}
