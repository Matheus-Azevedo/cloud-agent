package dev.remoteagent.domain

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

        fun fromStored(value: String): MachinePath? = entries.find { path -> path.stored == value }
    }
}

data class Machine(
    val secret: String,
    val addresses: Map<MachinePath, String>,
    val active: MachinePath,
) {
    val address: String = addresses[active].orEmpty()

    fun with(
        path: MachinePath,
        address: String,
    ): Machine = copy(addresses = addresses + (path to address), active = path)

    override fun toString(): String = "Machine(active=$active)"
}
