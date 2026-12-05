package dev.remoteagent.ui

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
import dev.remoteagent.application.CloseSettings
import dev.remoteagent.application.DeleteKey
import dev.remoteagent.application.Fetch
import dev.remoteagent.application.KeyForm
import dev.remoteagent.application.ListAgents
import dev.remoteagent.application.OpenSettings
import dev.remoteagent.application.ReadInstallation
import dev.remoteagent.application.Session
import dev.remoteagent.application.ValidateKey
import dev.remoteagent.data.api.AgentsClient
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
    private val closeSettings = CloseSettings()
    private val listActions = AgentListActions()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val vault = FileCredentialVault(File(filesDir, "credential.bin"), AndroidKeystoreKeys())
        validateKey = ValidateKey(MeClient(), vault)
        deleteKey = DeleteKey(vault)
        listAgents = ListAgents(vault, AgentsClient(), ZoneId.systemDefault())
        openSettings = OpenSettings(vault)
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
                                onCreate = { session = listActions.create(current.form) },
                                onOpen = { session = listActions.open(current.form) },
                                onSettings = { session = openSettings.execute(current.form) },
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

            is Session.Key -> {
                return
            }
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
