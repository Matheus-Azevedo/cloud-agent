package dev.remoteagent.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.remoteagent.application.AgentLine
import dev.remoteagent.application.AgentListActions
import dev.remoteagent.application.AgentsForm
import dev.remoteagent.application.CloseCreate
import dev.remoteagent.application.CloseSettings
import dev.remoteagent.application.ConversationRef
import dev.remoteagent.application.CreateAgent
import dev.remoteagent.application.CreateForm
import dev.remoteagent.application.CredentialVault
import dev.remoteagent.application.DeleteKey
import dev.remoteagent.application.Fetch
import dev.remoteagent.application.FoldersForm
import dev.remoteagent.application.KeyForm
import dev.remoteagent.application.ListAgents
import dev.remoteagent.application.OpenConversation
import dev.remoteagent.application.OpenCreate
import dev.remoteagent.application.OpenFolders
import dev.remoteagent.application.OpenRun
import dev.remoteagent.application.OpenSettings
import dev.remoteagent.application.ReadInstallation
import dev.remoteagent.application.RemoteConversation
import dev.remoteagent.application.RepositoryMemory
import dev.remoteagent.application.RunForm
import dev.remoteagent.application.Session
import dev.remoteagent.application.SystemElapsed
import dev.remoteagent.application.ValidateKey
import dev.remoteagent.data.api.AgentsClient
import dev.remoteagent.data.api.CreateClient
import dev.remoteagent.data.api.FoldersClient
import dev.remoteagent.data.api.MeClient
import dev.remoteagent.data.api.RunClient
import dev.remoteagent.data.credencial.AndroidKeystoreKeys
import dev.remoteagent.data.credencial.FileCredentialVault
import dev.remoteagent.data.credencial.FileMachineStore
import java.io.File
import java.time.ZoneId
import kotlin.concurrent.thread

class MainActivity : ComponentActivity() {
    private var session by mutableStateOf<Session>(Session.Key(KeyForm.idle()))
    private var listing: Boolean = false
    private lateinit var validateKey: ValidateKey
    private lateinit var deleteKey: DeleteKey
    private lateinit var listAgents: ListAgents
    private lateinit var openSettings: OpenSettings
    private lateinit var openCreate: OpenCreate
    private lateinit var createAgent: CreateAgent
    private lateinit var openRun: OpenRun
    private lateinit var openFolders: OpenFolders
    private lateinit var openConversation: OpenConversation
    private var watchToken: Int = 0
    private lateinit var runClient: RunClient
    private lateinit var vault: CredentialVault
    private var streamToken: Int = 0
    private val closeSettings = CloseSettings()
    private val closeCreate = CloseCreate()
    private val listActions = AgentListActions()
    private val repositoryMemory = RepositoryMemory()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vault = FileCredentialVault(File(filesDir, "credential.bin"), AndroidKeystoreKeys())
        validateKey = ValidateKey(MeClient(), vault)
        deleteKey = DeleteKey(vault, repositoryMemory)
        listAgents = ListAgents(vault, AgentsClient(), ZoneId.systemDefault())
        openSettings = OpenSettings(vault)
        val createClient = CreateClient()
        openCreate = OpenCreate(vault, createClient, repositoryMemory)
        createAgent = CreateAgent(vault, createClient, SystemElapsed())
        runClient = RunClient()
        openRun = OpenRun(vault, runClient, SystemElapsed())
        val machineStore = FileMachineStore(File(filesDir, "machine.bin"), AndroidKeystoreKeys())
        val foldersClient = FoldersClient()
        openFolders = OpenFolders(machineStore, foldersClient)
        openConversation = OpenConversation(machineStore, foldersClient)
        session = ReadInstallation(vault).execute()
        setContent {
            RemoteAgentTheme {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(Bg)
                            .statusBarsPadding()
                            .navigationBarsPadding(),
                ) {
                    when (val current = session) {
                        is Session.Key -> {
                            KeyScreen(
                                form = current.form,
                                onDraft = { draft -> updateDraft(draft) },
                                onValidate = { validate() },
                            )
                        }

                        is Session.Agents -> {
                            AgentsScreen(
                                form = current.form,
                                onRefresh = { refreshAgents(current.form) },
                                onMore = { fetchAgents(current.form, Fetch.More) },
                                onRetry = { fetchAgents(current.form, Fetch.Retry) },
                                onCreate = { openNewAgent(current.form) },
                                onMachine = { openMachine(current.form) },
                                onOpen = { line -> openAgent(current.form, line) },
                                onSettings = { session = openSettings.execute(current.form) },
                            )
                        }

                        is Session.Create -> {
                            CreateScreen(
                                form = current.form,
                                onRepository = { value -> editCreate { form -> form.copy(repositoryUrl = value, urlError = null) } },
                                onBranch = { value -> editCreate { form -> form.withBranch(value) } },
                                onPrompt = { value -> editCreate { form -> form.withPrompt(value) } },
                                onPickRepository = { url -> editCreate { form -> form.withRepository(url) } },
                                onPickModel = { id -> editCreate { form -> form.withModel(id) } },
                                onToggleModels = { editCreate { form -> form.toggleModelMenu() } },
                                onToggleParam = { id -> editCreate { form -> form.toggleParam(id) } },
                                onPickParam = { id, value -> editCreate { form -> form.withParam(id, value) } },
                                onPullRequest = { enabled -> editCreate { form -> form.withPullRequest(enabled) } },
                                onCreate = { submitCreate(current.form) },
                                onOpenConversation = { conversation -> openCreated(current.form, conversation) },
                                onBack = { session = closeCreate.fromForm(current.form) },
                            )
                        }

                        is Session.Run -> {
                            RunScreen(
                                form = current.form,
                                onContinuation = { value -> editRun { form -> form.followUp(value) } },
                                onSend = { sendRun(current.form) },
                                onCancel = { cancelRun(current.form) },
                                onBack = { leaveRun(current.form) },
                                onWeb = { openWeb(openRun.webUrl(current.form).orEmpty()) },
                            )
                        }

                        is Session.Folders -> {
                            FoldersScreen(
                                form = current.form,
                                onAddress = { value -> editFolders { form -> form.copy(addressDraft = value) } },
                                onSecret = { value -> editFolders { form -> form.copy(secretDraft = value) } },
                                onPath = { path -> editFolders { form -> form.choose(path) } },
                                onSave = { saveMachine(current.form) },
                                onRetry = { retryMachine(current.form) },
                                onDisconnect = { session = openFolders.disconnect(current.form) },
                                onSelect = { folder ->
                                    session = openConversation.begin(current.form, folder.name)
                                    loadCommands()
                                },
                                onOpenConversation = { conversation ->
                                    openListed(current.form, conversation)
                                },
                                onToggleModels = { editFolders { form -> form.toggleModelMenu() } },
                                onPickModel = { id -> saveLocalModel(current.form.withModel(id)) },
                                onToggleParam = { id -> editFolders { form -> form.toggleParam(id) } },
                                onPickParam = { id, value -> saveLocalModel(current.form.withParam(id, value)) },
                                onRefreshModels = { refreshLocalModels(current.form) },
                                onBack = { session = openFolders.close(current.form) },
                            )
                        }

                        is Session.Conversation -> {
                            ConversationScreen(
                                form = current.form,
                                onPrompt = { value ->
                                    session = openConversation.prompt(current.form, value)
                                },
                                onCommand = { name ->
                                    session = openConversation.pick(current.form, name)
                                },
                                onSend = { sendConversation() },
                                onBack = {
                                    watchToken += 1
                                    session = openConversation.close(current.form)
                                },
                            )
                        }

                        is Session.Settings -> {
                            SettingsScreen(
                                form = current.form,
                                onAskDelete = { askDelete() },
                                onCancelDelete = { cancelDelete() },
                                onConfirmDelete = { session = deleteKey.confirm() },
                                onBack = { session = closeSettings.execute(current.form) },
                            )
                        }
                    }
                }
            }
        }
        val opening = session
        if (opening is Session.Agents && opening.form.phase == AgentsForm.Phase.Loading) {
            fetchAgents(opening.form, Fetch.First)
        }
        window.decorView.post { prepareWindow() }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            prepareWindow()
        }
    }

    private fun prepareWindow() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return
        }
        val decor = window.peekDecorView() ?: return
        val controller = decor.windowInsetsController ?: return
        controller.hide(WindowInsets.Type.navigationBars())
        controller.systemBarsBehavior =
            WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.setSystemBarsAppearance(
            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
        }
        @Suppress("DEPRECATION")
        window.statusBarColor = 0xFFFAFAFA.toInt()
    }

    private fun updateDraft(draft: String) {
        val key = session as? Session.Key ?: return
        session = Session.Key(key.form.copy(draft = draft))
    }

    private fun validate() {
        val key = session as? Session.Key ?: return
        if (key.form.busy) {
            return
        }
        val draft = key.form.draft
        if (draft.isBlank()) {
            session = validateKey.execute(draft)
            return
        }
        session = Session.Key(KeyForm.validating(draft))
        thread(name = "validate-key") {
            val next = validateKey.execute(draft)
            runOnUiThread {
                if (isDestroyed) {
                    return@runOnUiThread
                }
                session = next
                if (next is Session.Agents) {
                    fetchAgents(next.form, Fetch.First)
                }
            }
        }
    }

    private fun refreshAgents(form: AgentsForm) {
        if (form.phase == AgentsForm.Phase.Loading) {
            return
        }
        fetchAgents(form, Fetch.Refresh)
    }

    private fun fetchAgents(
        form: AgentsForm,
        mode: Fetch,
    ) {
        if (listing) {
            return
        }
        listing = true
        if (session is Session.Agents) {
            session =
                Session.Agents(
                    when (mode) {
                        Fetch.First -> AgentsForm.loading(form.notice)
                        Fetch.Refresh -> form.copy(refreshing = true)
                        Fetch.More, Fetch.Retry -> form
                    },
                )
        }
        thread(name = "list-agents") {
            val next = listAgents.execute(form, mode)
            runOnUiThread {
                listing = false
                if (!isDestroyed) {
                    publish(next)
                }
            }
        }
    }

    private fun publish(next: Session) {
        when (val current = session) {
            is Session.Agents -> {
                session = next
            }

            is Session.Settings -> {
                session =
                    if (next is Session.Agents) {
                        Session.Settings(current.form.copy(agents = next.form))
                    } else {
                        next
                    }
            }

            is Session.Key, is Session.Create, is Session.Run, is Session.Folders, is Session.Conversation -> {
                return
            }
        }
    }

    private fun openNewAgent(form: AgentsForm) {
        val prepared = openCreate.prepare(form)
        session = prepared
        val opening = prepared as? Session.Create ?: return
        thread(name = "open-create") {
            val loaded = openCreate.load(opening.form)
            runOnUiThread {
                if (isDestroyed) {
                    return@runOnUiThread
                }
                val current = session as? Session.Create ?: return@runOnUiThread
                if (current.form.phase == CreateForm.Phase.Creating) {
                    return@runOnUiThread
                }
                session =
                    if (loaded is Session.Create) {
                        Session.Create(current.form.withLists(loaded.form.repositories, loaded.form.models))
                    } else {
                        loaded
                    }
            }
        }
    }

    private fun editCreate(change: (CreateForm) -> CreateForm) {
        val current = session as? Session.Create ?: return
        if (!current.form.fieldsEnabled) {
            return
        }
        session = Session.Create(change(current.form))
    }

    private fun openCreated(
        form: CreateForm,
        conversation: RemoteConversation,
    ) {
        val opened = form.enter(conversation) as? Session.Run ?: return
        session = opened
        loadRun(opened.form)
    }

    private fun submitCreate(form: CreateForm) {
        if (form.busy) {
            return
        }
        val blocked = createAgent.rejected(form)
        if (blocked != null) {
            session = blocked
            return
        }
        session = Session.Create(createAgent.creating(form))
        thread(name = "create-agent") {
            val next = createAgent.execute(form)
            runOnUiThread {
                if (!isDestroyed && session is Session.Create) {
                    session = next
                }
            }
        }
    }

    private fun openMachine(form: AgentsForm) {
        val prepared = openFolders.prepare(form)
        session = prepared
        val folders = prepared as? Session.Folders ?: return
        if (folders.form.showsAsk) {
            return
        }
        thread(name = "open-folders") {
            val loaded = openFolders.load(folders.form)
            runOnUiThread {
                if (!isDestroyed && session is Session.Folders) {
                    session = loaded
                }
            }
        }
    }

    private fun editFolders(change: (FoldersForm) -> FoldersForm) {
        val current = session as? Session.Folders ?: return
        session = Session.Folders(change(current.form))
    }

    private fun saveMachine(form: FoldersForm) {
        thread(name = "save-machine") {
            val next = openFolders.save(form)
            runOnUiThread {
                if (!isDestroyed && session is Session.Folders) {
                    session = next
                }
            }
        }
    }

    private fun retryMachine(form: FoldersForm) {
        thread(name = "retry-folders") {
            val next = openFolders.retry(form)
            runOnUiThread {
                if (!isDestroyed && session is Session.Folders) {
                    session = next
                }
            }
        }
    }

    private fun saveLocalModel(form: FoldersForm) {
        session = Session.Folders(form)
        thread(name = "save-model") {
            val next = openFolders.saveModel(form)
            runOnUiThread {
                if (!isDestroyed && session is Session.Folders) {
                    session = next
                }
            }
        }
    }

    private fun refreshLocalModels(form: FoldersForm) {
        thread(name = "refresh-models") {
            val next = openFolders.refreshModels(form)
            runOnUiThread {
                if (!isDestroyed && session is Session.Folders) {
                    session = next
                }
            }
        }
    }

    private fun openListed(
        form: FoldersForm,
        conversation: dev.remoteagent.domain.Conversation,
    ) {
        thread(name = "open-conversation") {
            val next =
                openConversation.open(
                    form,
                    ConversationRef(conversation.agentId, conversation.runId, conversation.folder, conversation.status),
                )
            runOnUiThread {
                if (!isDestroyed && session is Session.Folders) {
                    session = next
                    watchConversation(next)
                    loadCommands()
                }
            }
        }
    }

    private fun loadCommands() {
        val current = (session as? Session.Conversation)?.form ?: return
        thread(name = "conversation-commands") {
            val commands = openConversation.commands(current)
            runOnUiThread {
                if (isDestroyed) {
                    return@runOnUiThread
                }
                val shown = (session as? Session.Conversation)?.form ?: return@runOnUiThread
                if (shown.folder != current.folder) {
                    return@runOnUiThread
                }
                session = Session.Conversation(shown.copy(commands = commands, commandsReady = true))
            }
        }
    }

    private fun sendConversation() {
        val current = (session as? Session.Conversation)?.form ?: return
        if (current.canStop) {
            thread(name = "stop-conversation") {
                val next = openConversation.stop(current)
                runOnUiThread {
                    if (!isDestroyed && session is Session.Conversation) {
                        session = next
                    }
                }
            }
            return
        }
        if (!current.sendEnabled) {
            return
        }
        session = Session.Conversation(current.copy(sending = true))
        thread(name = "send-conversation") {
            val next = openConversation.send(current)
            runOnUiThread {
                if (!isDestroyed && session is Session.Conversation) {
                    val arrived = next as? Session.Conversation
                    session =
                        if (arrived != null) {
                            Session.Conversation(arrived.form.copy(sending = false))
                        } else {
                            next
                        }
                    watchConversation(session)
                }
            }
        }
    }

    private fun watchConversation(next: Session) {
        val form = (next as? Session.Conversation)?.form ?: return
        if (!form.keepsReading) {
            return
        }
        val token = ++watchToken
        thread(name = "watch-conversation") {
            Thread.sleep(2_000)
            runOnUiThread {
                if (isDestroyed || token != watchToken) {
                    return@runOnUiThread
                }
                val current = session as? Session.Conversation ?: return@runOnUiThread
                if (!current.form.keepsReading) {
                    return@runOnUiThread
                }
                thread(name = "follow-conversation") {
                    val followed = openConversation.follow(current.form)
                    runOnUiThread {
                        if (isDestroyed || token != watchToken || session !is Session.Conversation) {
                            return@runOnUiThread
                        }
                        session = followed
                        watchConversation(followed)
                    }
                }
            }
        }
    }

    private fun openAgent(
        form: AgentsForm,
        line: AgentLine,
    ) {
        val next = openRun.prepare(line.id, form)
        session = if (next is Session.Run) listActions.open(form, line) else next
        val run = session as? Session.Run ?: return
        loadRun(run.form)
    }

    private fun loadRun(form: RunForm) {
        val token = ++streamToken
        thread(name = "open-run") {
            val loaded = openRun.load(form)
            runOnUiThread {
                if (isDestroyed || token != streamToken) {
                    return@runOnUiThread
                }
                session = loaded
                val run = loaded as? Session.Run ?: return@runOnUiThread
                if (run.form.wantsStream) {
                    connect(run.form)
                }
            }
        }
    }

    private fun connect(start: RunForm) {
        val token = ++streamToken
        thread(name = "run-stream") {
            var form = start
            while (token == streamToken && form.wantsStream && form.runId != null) {
                val secret = vault.readSecret() ?: break
                val latest =
                    java.util.concurrent.atomic
                        .AtomicReference(form)
                val end =
                    runClient.stream(
                        secret = secret,
                        agentId = form.agentId,
                        runId = form.runId,
                        lastEventId = form.lastEventId,
                    ) { events ->
                        val next = openRun.apply(latest.get(), events)
                        latest.set(next)
                        runOnUiThread {
                            if (token == streamToken && session is Session.Run) {
                                session = Session.Run(next)
                            }
                        }
                    }
                if (token != streamToken) {
                    break
                }
                val step = openRun.finish(latest.get(), end)
                form = step.form
                runOnUiThread {
                    if (token == streamToken && session is Session.Run) {
                        session = Session.Run(step.form)
                    }
                }
                if (!step.again) {
                    break
                }
            }
        }
    }

    private fun editRun(change: (RunForm) -> RunForm) {
        val current = session as? Session.Run ?: return
        if (current.form.sending || current.form.cancelling) {
            return
        }
        session = Session.Run(change(current.form))
    }

    private fun sendRun(form: RunForm) {
        val blocked = openRun.rejected(form)
        if (blocked != null) {
            session = blocked
            return
        }
        session = Session.Run(form.busySend())
        thread(name = "continue-run") {
            val next = openRun.execute(form)
            runOnUiThread {
                if (isDestroyed || session !is Session.Run) {
                    return@runOnUiThread
                }
                session = next
                val run = next as? Session.Run ?: return@runOnUiThread
                if (run.form.wantsStream) {
                    connect(run.form)
                }
            }
        }
    }

    private fun cancelRun(form: RunForm) {
        if (!form.cancelVisible || form.cancelling) {
            return
        }
        streamToken += 1
        runClient.close()
        session = Session.Run(form.busyCancel())
        thread(name = "cancel-run") {
            val next = openRun.cancel(form)
            runOnUiThread {
                if (!isDestroyed && session is Session.Run) {
                    session = next
                }
            }
        }
    }

    private fun leaveRun(form: RunForm) {
        streamToken += 1
        session = openRun.close(form)
    }

    override fun onStop() {
        streamToken += 1
        val run = session as? Session.Run
        if (run != null) {
            session = Session.Run(openRun.leave(run.form))
        }
        super.onStop()
    }

    override fun onStart() {
        super.onStart()
        val run = session as? Session.Run ?: return
        if (run.form.name == null && run.form.notice == null) {
            loadRun(run.form)
            return
        }
        val resumed = openRun.resume(run.form)
        session = Session.Run(resumed)
        if (resumed.wantsStream) {
            connect(resumed)
        }
    }

    private fun openWeb(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (error: ActivityNotFoundException) {
            return
        }
    }

    private fun askDelete() {
        val settings = session as? Session.Settings ?: return
        session = Session.Settings(settings.form.copy(confirming = true))
    }

    private fun cancelDelete() {
        val settings = session as? Session.Settings ?: return
        session = deleteKey.cancel(settings.form)
    }
}
