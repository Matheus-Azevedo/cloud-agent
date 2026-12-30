package dev.remoteagent.data.credencial

import dev.remoteagent.application.MachineStore
import dev.remoteagent.domain.Machine
import dev.remoteagent.domain.MachinePath
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

private val machineJson = Json { ignoreUnknownKeys = true }

/** `address` e `path` são do formato antigo, com um endereço só. */
@Serializable
private class StoredMachine(
    val secret: String,
    val addresses: Map<String, String> = emptyMap(),
    val active: String = "",
    val address: String = "",
    val path: String = MachinePath.Wifi.stored,
) {
    override fun toString(): String = "StoredMachine"
}

class FileMachineStore(
    private val file: File,
    private val keys: SecretKeySource,
) : MachineStore {
    override fun load(): Machine? {
        if (!file.isFile) {
            return null
        }
        val plaintext = AesGcm().decrypt(keys.current(), file.readBytes())
        return machineFrom(machineJson.decodeFromString<StoredMachine>(plaintext.decodeToString()))
    }

    override fun save(machine: Machine) {
        val payload =
            StoredMachine(
                secret = machine.secret,
                addresses = machine.addresses.mapKeys { (path, _) -> path.stored },
                active = machine.active.stored,
            )
        val plaintext = machineJson.encodeToString(payload).encodeToByteArray()
        file.writeBytes(AesGcm().encrypt(keys.current(), plaintext))
    }

    override fun clear() {
        file.delete()
    }

    private fun machineFrom(stored: StoredMachine): Machine? {
        val addresses =
            if (stored.address.isNotBlank()) {
                mapOf((MachinePath.fromStored(stored.path) ?: MachinePath.Wifi) to stored.address)
            } else {
                stored.addresses
                    .mapNotNull { (key, value) -> MachinePath.fromStored(key)?.let { path -> path to value } }
                    .filter { (_, value) -> value.isNotBlank() }
                    .toMap()
            }
        if (stored.secret.isBlank() || addresses.isEmpty()) {
            return null
        }
        val active = MachinePath.fromStored(stored.active)?.takeIf { path -> path in addresses }
        return Machine(stored.secret, addresses, active ?: addresses.keys.first())
    }
}
