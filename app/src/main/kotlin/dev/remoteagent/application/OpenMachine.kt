package dev.remoteagent.application

import dev.remoteagent.domain.Machine
import dev.remoteagent.domain.MachinePath
import dev.remoteagent.domain.machineAddress
import java.util.concurrent.ConcurrentHashMap
import kotlin.concurrent.thread

class OpenMachine(
    private val store: MachineStore,
    private val catalog: FoldersCatalog,
) {
    fun start(): Session {
        val machine = store.load() ?: return Session.Connect(ConnectForm())
        return Session.Spaces(SpacesForm(link = Link(machine.active)))
    }

    /** Só grava depois do `200`. O segredo sai do campo quando a tela passa a Espaços. */
    fun connect(form: ConnectForm): Session {
        val address = machineAddress(form.address)
        val secret = form.secret.trim()
        if (address.isEmpty() || secret.isEmpty()) {
            return Session.Connect(form.copy(connecting = false))
        }
        return when (catalog.list(address, secret)) {
            is FolderRead.Ready, FolderRead.Empty -> {
                store.save(Machine(secret, mapOf(form.path to address), form.path))
                Session.Spaces(SpacesForm(link = Link(form.path)))
            }

            FolderRead.Refused -> {
                Session.Connect(form.copy(connecting = false, notice = Notices.REFUSED))
            }

            FolderRead.Outdated -> {
                Session.Connect(form.copy(connecting = false, notice = Notices.OUTDATED))
            }

            FolderRead.Unreachable -> {
                Session.Connect(form.copy(connecting = false, notice = Notices.UNREACHABLE))
            }
        }
    }

    fun sheet(): MachineSheet? {
        val machine = store.load() ?: return null
        return MachineSheet(MachineSheet.Step.Paths, machine.active, machine.shown())
    }

    /** Os caminhos com endereço que respondem agora, testados em paralelo. */
    fun answering(except: MachinePath? = null): Set<MachinePath> {
        val machine = store.load() ?: return emptySet()
        val found = ConcurrentHashMap.newKeySet<MachinePath>()
        machine.addresses
            .filterKeys { path -> path != except }
            .map { (path, address) ->
                thread(name = "probe-${path.stored}") {
                    if (catalog.probe(address, machine.secret)) {
                        found += path
                    }
                }
            }.forEach { worker -> worker.join() }
        return found
    }

    /** A folha que pergunta antes de trocar, ou `null` se nenhum outro caminho responde. */
    fun fallen(): MachineSheet? {
        val machine = store.load() ?: return null
        val others = answering(except = machine.active)
        val alternative = MachinePath.entries.firstOrNull { path -> path in others } ?: return null
        return MachineSheet(
            step = MachineSheet.Step.Fallen,
            active = machine.active,
            addresses = machine.shown(),
            answered = others,
            alternative = alternative,
        )
    }

    fun use(path: MachinePath): Boolean {
        val machine = store.load() ?: return false
        if (path !in machine.addresses) {
            return false
        }
        store.save(machine.copy(active = path))
        return true
    }

    /** `null` quando gravou. Senão, a mesma folha com o motivo. */
    fun saveAddress(sheet: MachineSheet): MachineSheet? {
        val address = machineAddress(sheet.draft)
        val machine = store.load()
        if (address.isEmpty() || machine == null) {
            return sheet.copy(saving = false)
        }
        return when (catalog.list(address, machine.secret)) {
            is FolderRead.Ready, FolderRead.Empty -> {
                store.save(machine.with(sheet.editing, address))
                null
            }

            FolderRead.Refused -> {
                sheet.copy(saving = false, notice = Notices.REFUSED)
            }

            FolderRead.Outdated -> {
                sheet.copy(saving = false, notice = Notices.OUTDATED)
            }

            FolderRead.Unreachable -> {
                sheet.copy(saving = false, notice = Notices.UNREACHABLE)
            }
        }
    }

    /** O segredo novo é testado no caminho em uso e só então troca o gravado. `null` quando gravou. */
    fun saveSecret(sheet: MachineSheet): MachineSheet? {
        val secret = sheet.secret.trim()
        val machine = store.load()
        if (secret.isEmpty() || machine == null) {
            return sheet.copy(saving = false)
        }
        return when (catalog.list(machine.address, secret)) {
            is FolderRead.Ready, FolderRead.Empty -> {
                // Lida de novo: durante o teste, a pessoa pode ter trocado de caminho ou esquecido a máquina.
                store.load()?.let { current -> store.save(current.copy(secret = secret)) }
                null
            }

            FolderRead.Refused -> {
                sheet.copy(saving = false, notice = Notices.REFUSED)
            }

            FolderRead.Outdated -> {
                sheet.copy(saving = false, notice = Notices.OUTDATED)
            }

            FolderRead.Unreachable -> {
                sheet.copy(saving = false, notice = Notices.UNREACHABLE)
            }
        }
    }

    /** Um endereço gravado antes com `http` aparece como é usado. */
    private fun Machine.shown(): Map<MachinePath, String> = addresses.mapValues { (_, address) -> machineAddress(address) }

    fun forget(): Session {
        store.clear()
        return Session.Connect(ConnectForm())
    }
}
