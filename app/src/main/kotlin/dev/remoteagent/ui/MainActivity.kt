package dev.remoteagent.ui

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
import dev.remoteagent.application.ConversationRef
import dev.remoteagent.application.FoldersForm
import dev.remoteagent.application.OpenConversation
import dev.remoteagent.application.OpenFolders
import dev.remoteagent.application.Session
import dev.remoteagent.data.api.FoldersClient
import dev.remoteagent.data.credencial.AndroidKeystoreKeys
import dev.remoteagent.data.credencial.FileMachineStore
import dev.remoteagent.data.credencial.LegacyCredential
import java.io.File
import kotlin.concurrent.thread

class MainActivity : ComponentActivity() {
    private var session by mutableStateOf<Session>(Session.Folders(FoldersForm.asking()))
    private lateinit var openFolders: OpenFolders
    private lateinit var openConversation: OpenConversation
    private var watchToken: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LegacyCredential(File(filesDir, "credential.bin")).discard()
        val machineStore = FileMachineStore(File(filesDir, "machine.bin"), AndroidKeystoreKeys())
        val foldersClient = FoldersClient()
        openFolders = OpenFolders(machineStore, foldersClient)
        openConversation = OpenConversation(machineStore, foldersClient)
        session = openFolders.prepare()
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
                    }
                }
            }
        }
        val opening = session as? Session.Folders
        if (opening != null && !opening.form.showsAsk) {
            loadFolders(opening.form)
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

    private fun loadFolders(form: FoldersForm) {
        thread(name = "open-folders") {
            val loaded = openFolders.load(form)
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
}
