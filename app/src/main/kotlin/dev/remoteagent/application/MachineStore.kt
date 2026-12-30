package dev.remoteagent.application

import dev.remoteagent.domain.Machine

interface MachineStore {
    fun load(): Machine?

    fun save(machine: Machine)

    fun clear()
}
