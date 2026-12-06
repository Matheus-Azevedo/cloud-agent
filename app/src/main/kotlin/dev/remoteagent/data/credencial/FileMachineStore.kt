package dev.remoteagent.data.credencial

import dev.remoteagent.application.MachinePath
import dev.remoteagent.application.MachineStore
import dev.remoteagent.application.MachineTarget
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

private val machineJson = Json

@Serializable
private class StoredMachine(
    val address: String,
    val secret: String,
    val path: String = MachinePath.Wifi.stored,
) {
    override fun toString(): String = "StoredMachine"
}

class FileMachineStore(
    private val file: File,
    private val keys: SecretKeySource,
) : MachineStore {
    override fun load(): MachineTarget? {
        if (!file.isFile) {
            return null
        }
        val plaintext = AesGcm().decrypt(keys.current(), file.readBytes())
        val payload = machineJson.decodeFromString<StoredMachine>(plaintext.decodeToString())
        if (payload.address.isBlank() || payload.secret.isBlank()) {
            return null
        }
        return MachineTarget(
            address = payload.address,
            secret = payload.secret,
            path = MachinePath.fromStored(payload.path),
        )
    }

    override fun save(
        address: String,
        secret: String,
        path: MachinePath,
    ) {
        val payload = StoredMachine(address = address, secret = secret, path = path.stored)
        val plaintext = machineJson.encodeToString(payload).encodeToByteArray()
        file.writeBytes(AesGcm().encrypt(keys.current(), plaintext))
    }

    override fun clear() {
        file.delete()
    }
}
