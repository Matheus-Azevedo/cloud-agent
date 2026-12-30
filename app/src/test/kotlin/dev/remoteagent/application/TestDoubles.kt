package dev.remoteagent.application

import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.Folder
import dev.remoteagent.domain.FolderCommand
import dev.remoteagent.domain.Machine
import dev.remoteagent.domain.MachinePath
import java.util.Collections

internal const val WIFI = "https://192.168.0.8:8765"
internal const val TUNNEL = "https://exemplo.trycloudflare.com"

internal class MemoryMachineStore(
    var machine: Machine? = null,
) : MachineStore {
    override fun load(): Machine? = machine

    override fun save(machine: Machine) {
        this.machine = machine
    }

    override fun clear() {
        machine = null
    }
}

/** Todo endereço responde `folders`, menos os que estão em `answers`. */
internal class FakeCatalog : FoldersCatalog {
    var folders: List<Folder> = listOf(Folder("Projetos", "/home/ana/Projetos"))
    var conversations: List<Conversation>? = emptyList()
    var transcript: Transcript = Transcript(emptyList(), "finished", true)
    var outcome: LocalRunOutcome = LocalRunOutcome.Opened("agent-9", "run-9")
    var cancel: LocalCancel = LocalCancel.Cancelled
    var models: LocalModels = LocalModels.NoKey
    var savesModel: Boolean = true
    var question: QuestionRead = QuestionRead.None
    var answered: QuestionOutcome = QuestionOutcome.Accepted
    var permission: PermissionRead = PermissionRead.None
    val answers: MutableMap<String, FolderRead> = mutableMapOf()

    /** Quando preenchido, qualquer outro segredo é recusado. */
    var accepts: String? = null
    var onList: () -> Unit = {}
    val calls: MutableList<String> = Collections.synchronizedList(mutableListOf())
    val sendIds: MutableList<String> = mutableListOf()
    val secrets: MutableSet<String> = Collections.synchronizedSet(mutableSetOf())

    fun down(vararg addresses: String) = addresses.forEach { address -> answers[address] = FolderRead.Unreachable }

    private fun answer(address: String): FolderRead =
        answers[address] ?: if (folders.isEmpty()) FolderRead.Empty else FolderRead.Ready(folders)

    override fun list(
        address: String,
        secret: String,
    ): FolderRead {
        calls += "GET /pastas $address"
        secrets += secret
        onList()
        return if (accepts == null || accepts == secret) answer(address) else FolderRead.Refused
    }

    override fun probe(
        address: String,
        secret: String,
    ): Boolean {
        calls += "probe $address"
        return answer(address) is FolderRead.Ready
    }

    override fun open(
        address: String,
        secret: String,
        folder: String,
        prompt: String,
        sendId: String,
    ): LocalRunOutcome {
        sendIds += sendId
        calls += "POST /runs $folder: $prompt"
        return outcome
    }

    override fun conversations(
        address: String,
        secret: String,
    ): List<Conversation>? {
        calls += "GET /conversas"
        return conversations
    }

    override fun read(
        address: String,
        secret: String,
        agentId: String,
        runId: String,
    ): Transcript {
        calls += "GET /runs/$agentId/$runId"
        return transcript
    }

    override fun continueRun(
        address: String,
        secret: String,
        agentId: String,
        prompt: String,
        sendId: String,
    ): LocalRunOutcome {
        sendIds += sendId
        calls += "POST /runs/$agentId: $prompt"
        return outcome
    }

    override fun cancel(
        address: String,
        secret: String,
        agentId: String,
        runId: String,
    ): LocalCancel {
        calls += "POST /runs/$agentId/$runId/cancel"
        return cancel
    }

    override fun question(
        address: String,
        secret: String,
        agentId: String,
    ): QuestionRead {
        calls += "GET /runs/$agentId/pergunta"
        return question
    }

    override fun answer(
        address: String,
        secret: String,
        agentId: String,
        questionId: String,
        answers: List<String>?,
    ): QuestionOutcome {
        calls += "POST /runs/$agentId/pergunta $questionId ${answers ?: "skip"}"
        return answered
    }

    override fun permission(
        address: String,
        secret: String,
        agentId: String,
    ): PermissionRead {
        calls += "GET /runs/$agentId/permissao"
        return permission
    }

    override fun allow(
        address: String,
        secret: String,
        agentId: String,
        permissionId: String,
        allow: Boolean,
    ): QuestionOutcome {
        calls += "POST /runs/$agentId/permissao $permissionId $allow"
        return answered
    }

    override fun commands(
        address: String,
        secret: String,
        folder: String,
    ): List<FolderCommand> = emptyList()

    override fun localModels(
        address: String,
        secret: String,
    ): LocalModels = models

    override fun saveModel(
        address: String,
        secret: String,
        modelId: String?,
        params: List<ModelParamSelection>,
    ): Boolean {
        calls += "POST /modelos ${modelId ?: "auto"}"
        return savesModel
    }
}

/** Os casos de uso montados sobre uma máquina gravada, em uso pelo Wi-Fi. */
internal class Bench(
    addresses: Map<MachinePath, String> = mapOf(MachinePath.Wifi to WIFI),
    active: MachinePath = MachinePath.Wifi,
    secret: String = localSecret(),
) {
    val store = MemoryMachineStore(Machine(secret, addresses, active))
    val catalog = FakeCatalog()
    val machines = OpenMachine(store, catalog)
    val spaces = OpenSpaces(store, catalog, machines)
    val conversations = OpenConversation(store, catalog, machines)

    fun load(): Session = spaces.load((machines.start() as Session.Spaces).form)

    fun loaded(): SpacesForm = (load() as Session.Spaces).form

    fun space(name: String = "Projetos"): SpaceForm {
        val form = loaded()
        return (spaces.enter(form, form.folders.single { folder -> folder.name == name }) as Session.Space).form
    }
}

internal fun Session.conversation(): ConversationForm = (this as Session.Conversation).form
