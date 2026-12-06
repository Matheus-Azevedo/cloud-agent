package dev.remoteagent.application

enum class MachinePath(
    val label: String,
    val stored: String,
) {
    Cable("Cabo", "cabo"),
    Wifi("Wi-Fi", "wifi"),
    Tunnel("Túnel", "tunel"),
    ;

    companion object {
        const val CABLE_ADDRESS: String = "http://127.0.0.1:8765"

        fun fromStored(value: String): MachinePath = entries.find { path -> path.stored == value } ?: Wifi
    }
}

data class MachineTarget(
    val address: String,
    val secret: String,
    val path: MachinePath,
)

interface MachineStore {
    fun load(): MachineTarget?

    fun save(
        address: String,
        secret: String,
        path: MachinePath,
    )

    fun clear()
}
