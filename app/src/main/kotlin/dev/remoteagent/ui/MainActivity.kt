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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.remoteagent.application.AgentListActions
import dev.remoteagent.application.AgentsForm
import dev.remoteagent.application.CloseCreate
import dev.remoteagent.application.CloseSettings
import dev.remoteagent.application.CreateAgent
import dev.remoteagent.application.CreateForm
import dev.remoteagent.application.DeleteKey
import dev.remoteagent.application.Fetch
import dev.remoteagent.application.KeyForm
import dev.remoteagent.application.ListAgents
import dev.remoteagent.application.OpenCreate
import dev.remoteagent.application.OpenSettings
import dev.remoteagent.application.ReadInstallation
import dev.remoteagent.application.RepositoryMemory
import dev.remoteagent.application.Session
import dev.remoteagent.application.SystemElapsed
import dev.remoteagent.application.ValidateKey
import dev.remoteagent.data.api.AgentsClient
import dev.remoteagent.data.api.CreateClient
import dev.remoteagent.data.api.MeClient
import dev.remoteagent.data.credencial.AndroidKeystoreKeys
import dev.remoteagent.data.credencial.FileCredentialVault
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
    private val closeSettings = CloseSettings()
    private val closeCreate = CloseCreate()
    private val listActions = AgentListActions()
    private val repositoryMemory = RepositoryMemory()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val vault = FileCredentialVault(File(filesDir, "credential.bin"), AndroidKeystoreKeys())
        validateKey = ValidateKey(MeClient(), vault)
        deleteKey = DeleteKey(vault, repositoryMemory)
        listAgents = ListAgents(vault, AgentsClient(), ZoneId.systemDefault())
        openSettings = OpenSettings(vault)
        val createClient = CreateClient()
        openCreate = OpenCreate(vault, createClient, repositoryMemory)
        createAgent = CreateAgent(vault, createClient, SystemElapsed())
        session = ReadInstallation(vault).execute()
        setContent {
            RemoteAgentTheme {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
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
                                onOpen = { session = listActions.open(current.form) },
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
                                onPullRequest = { enabled -> editCreate { form -> form.withPullRequest(enabled) } },
                                onCreate = { submitCreate(current.form) },
                                onBack = { session = closeCreate.fromForm(current.form) },
                            )
                        }

                        is Session.Created -> {
                            CreatedScreen(
                                form = current.form,
                                onBack = { session = closeCreate.fromCreated(current.form) },
                                onWeb = { openWeb(createAgent.webUrl(current.form)) },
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
        window.decorView.post { hideNavigationBar() }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideNavigationBar()
        }
    }

    private fun hideNavigationBar() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return
        }
        val decor = window.peekDecorView() ?: return
        val controller = decor.windowInsetsController ?: return
        controller.hide(WindowInsets.Type.navigationBars())
        controller.systemBarsBehavior =
            WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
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

            is Session.Key, is Session.Create, is Session.Created -> {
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
