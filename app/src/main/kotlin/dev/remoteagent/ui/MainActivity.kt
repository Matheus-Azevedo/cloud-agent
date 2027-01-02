package dev.remoteagent.ui

import android.os.Build
import android.os.Bundle
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.remoteagent.application.ConnectForm
import dev.remoteagent.application.ConversationForm
import dev.remoteagent.application.Link
import dev.remoteagent.application.MachineSheet
import dev.remoteagent.application.ModelForm
import dev.remoteagent.application.OpenConversation
import dev.remoteagent.application.OpenMachine
import dev.remoteagent.application.OpenSpaces
import dev.remoteagent.application.QuestionForm
import dev.remoteagent.application.QuestionOutcome
import dev.remoteagent.application.Session
import dev.remoteagent.application.SpaceForm
import dev.remoteagent.application.SpacesForm
import dev.remoteagent.data.api.FoldersClient
import dev.remoteagent.data.credencial.AndroidKeystoreKeys
import dev.remoteagent.data.credencial.FileMachineStore
import dev.remoteagent.data.credencial.LegacyCredential
import dev.remoteagent.domain.MachinePath
import java.io.File
import kotlin.concurrent.thread

class MainActivity : ComponentActivity() {
    private var session by mutableStateOf<Session>(Session.Connect(ConnectForm()))
    private val version: String by lazy { packageManager.getPackageInfo(packageName, 0).versionName.orEmpty() }
    private lateinit var machines: OpenMachine
    private lateinit var spaces: OpenSpaces
    private lateinit var conversations: OpenConversation

    /** Muda a cada navegação ou leitura de tela. Resposta de uma visita anterior é descartada. */
    private var visit: Int = 0
    private var watch: Int = 0
    private var visible: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LegacyCredential(File(filesDir, "credential.bin")).discard()
        val store = FileMachineStore(File(filesDir, "machine.bin"), AndroidKeystoreKeys())
        val catalog = FoldersClient(version)
        machines = OpenMachine(store, catalog)
        spaces = OpenSpaces(store, catalog, machines)
        conversations = OpenConversation(store, catalog, machines)
        session = machines.start()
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
                    Screen(session)
                }
            }
        }
        (session as? Session.Spaces)?.let { opening -> loadSpaces(opening.form) }
        window.decorView.post { prepareWindow() }
    }

    override fun onStart() {
        super.onStart()
        visible = true
        (session as? Session.Conversation)?.form?.takeIf { form -> form.keepsReading }?.let(::readConversation)
    }

    override fun onStop() {
        visible = false
        watch += 1
        super.onStop()
    }

    @Composable
    private fun Screen(current: Session) {
        BackHandler(enabled = current !is Session.Connect && canGoBack(current)) { goBack() }
        when (current) {
            is Session.Connect -> {
                ConnectScreen(
                    form = current.form,
                    onForm = { form -> session = Session.Connect(form) },
                    onConnect = { connect(current.form) },
                )
            }

            is Session.Spaces -> {
                SpacesScreen(
                    form = current.form,
                    onLink = ::openSheet,
                    onSecret = { session = session.withSheet(machines.sheet()?.replaceSecret(direct = true)) },
                    onRefresh = { loadSpaces(current.form) },
                    onOpen = { folder -> go(spaces.enter(current.form, folder)) },
                )
            }

            is Session.Space -> {
                SpaceScreen(
                    form = current.form,
                    onLink = ::openSheet,
                    onBack = ::goBack,
                    onOpen = { conversation -> enter(spaces.open(current.form, conversation)) },
                    onNew = { enter(spaces.create(current.form)) },
                )
                if (current.form.starting != null) {
                    StartSheet(
                        form = current.form,
                        onChoose = { index -> session = Session.Space(current.form.copy(starting = index)) },
                        onStart = { enter(spaces.startAt(current.form)) },
                        onDismiss = ::goBack,
                    )
                }
            }

            is Session.Conversation -> {
                ConversationScreen(
                    form = current.form,
                    onPrompt = { value -> editConversation { form -> form.withPrompt(value) } },
                    onSend = ::sendOrStop,
                    onLink = ::openSheet,
                    onModel = { editConversation { form -> form.copy(model = form.model.copy(open = true)) } },
                    onPick = { item, option -> editConversation { form -> form.pick(item, option) } },
                    onWrite = { item, text -> editConversation { form -> form.write(item, text) } },
                    onAnswer = ::answerQuestion,
                    onAllow = ::allowAction,
                    onBack = ::goBack,
                )
                if (current.form.model.open) {
                    ModelSheet(
                        model = current.form.model,
                        onModel = { model -> editConversation { form -> form.copy(model = model) } },
                        onPick = ::saveModel,
                    )
                }
            }
        }
        current.sheet?.let { sheet ->
            MachineSheetView(
                sheet = sheet,
                version = version,
                onSheet = { next -> session = session.withSheet(next) },
                onUse = ::usePath,
                onSaveAddress = { saveAddress(sheet) },
                onSaveSecret = { saveSecret(sheet) },
                onForget = { go(machines.forget()) },
            )
        }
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

    private fun <T> inBackground(
        name: String,
        work: () -> T,
        done: (T) -> Unit,
    ) {
        thread(name = name) {
            val result = work()
            runOnUiThread {
                if (!isDestroyed) {
                    done(result)
                }
            }
        }
    }

    // Navegação

    private fun go(next: Session) {
        visit += 1
        watch += 1
        session = next
    }

    private fun canGoBack(current: Session): Boolean = current.sheet != null || current !is Session.Spaces

    private fun goBack() {
        val current = session
        when {
            current.sheet != null -> {
                session = current.withSheet(null)
            }

            current is Session.Space && current.form.starting != null -> {
                go(Session.Space(current.form.copy(starting = null)))
            }

            current is Session.Space -> {
                go(spaces.leave(current.form))
            }

            current is Session.Conversation && current.form.model.open -> {
                editConversation { form -> form.copy(model = form.model.copy(open = false)) }
            }

            current is Session.Conversation -> {
                go(conversations.close(current.form))
            }
        }
    }

    // Máquina

    private fun connect(form: ConnectForm) {
        val started = ++visit
        session = Session.Connect(form.copy(connecting = true, notice = null))
        inBackground("connect", { machines.connect(form) }) { next ->
            if (started == visit) {
                session = next
                (next as? Session.Spaces)?.let { opened -> loadSpaces(opened.form) }
            }
        }
    }

    private fun openSheet() {
        val sheet = machines.sheet() ?: return
        session = session.withSheet(sheet)
        inBackground("probe-paths", { machines.answering() }) { answered ->
            session.sheet?.let { shown -> session = session.withSheet(shown.copy(answered = answered)) }
        }
    }

    private fun usePath(path: MachinePath) {
        if (machines.use(path)) {
            reloadThrough(path)
        }
    }

    private fun saveAddress(sheet: MachineSheet) {
        session = session.withSheet(sheet.copy(saving = true, notice = null))
        inBackground("save-address", { machines.saveAddress(sheet) }) { problem ->
            if (problem == null) {
                reloadThrough(sheet.editing)
            } else if (session.sheet?.step == MachineSheet.Step.Address) {
                session = session.withSheet(problem)
            }
        }
    }

    private fun saveSecret(sheet: MachineSheet) {
        session = session.withSheet(sheet.copy(saving = true, notice = null))
        inBackground("save-secret", { machines.saveSecret(sheet) }) { problem ->
            if (problem == null) {
                reloadThrough(sheet.active)
            } else if (session.sheet?.step == MachineSheet.Step.Secret) {
                session = session.withSheet(problem)
            }
        }
    }

    private fun reloadThrough(path: MachinePath) {
        session = session.withSheet(null)
        when (val current = session) {
            is Session.Connect -> {}

            is Session.Spaces -> {
                loadSpaces(current.form.copy(link = Link(path)))
            }

            is Session.Space -> {
                reloadSpace(current.form.copy(spaces = current.form.spaces.copy(link = Link(path))))
            }

            is Session.Conversation -> {
                val form = current.form.linked(Link(path))
                session = Session.Conversation(form)
                readConversation(form)
            }
        }
    }

    // Espaços

    private fun loadSpaces(form: SpacesForm) {
        val listed = form.phase == SpacesForm.Phase.Ready || form.phase == SpacesForm.Phase.Empty
        val waiting =
            form.copy(
                phase = if (listed) form.phase else SpacesForm.Phase.Loading,
                refreshing = listed,
                notice = null,
            )
        go(Session.Spaces(waiting, session.sheet))
        val started = visit
        inBackground("load-spaces", { spaces.load(waiting) }) { next -> arrive(started, next) }
    }

    private fun reloadSpace(form: SpaceForm) {
        go(Session.Space(form))
        val started = visit
        inBackground("reload-space", { spaces.reload(form) }) { next -> arrive(started, next) }
    }

    private fun arrive(
        started: Int,
        next: Session,
    ) {
        if (started == visit) {
            session = next.withSheet(session.sheet ?: next.sheet)
        }
    }

    // Conversa

    private fun enter(next: Session) {
        go(next)
        val form = (next as? Session.Conversation)?.form ?: return
        val started = visit
        if (!form.readOnly) {
            inBackground("conversation-commands", { conversations.commands(form) }) { commands ->
                editConversation(started) { shown -> shown.copy(commands = commands, commandsReady = true) }
            }
        }
        if (form.isNew) {
            inBackground("conversation-models", { conversations.models() }) { read ->
                editConversation(started) { shown -> shown.copy(model = shown.model.received(read)) }
            }
        } else {
            readConversation(form)
        }
    }

    private fun editConversation(
        started: Int = visit,
        change: (ConversationForm) -> ConversationForm,
    ) {
        val current = session as? Session.Conversation ?: return
        if (started == visit) {
            session = current.copy(form = change(current.form))
        }
    }

    private fun saveModel(model: ModelForm) {
        val before = (session as? Session.Conversation)?.form?.model ?: return
        if (before.saving) {
            return
        }
        val started = visit
        editConversation { form -> form.copy(model = model.copy(saving = true)) }
        inBackground("save-model", { conversations.saveModel(model) }) { saved ->
            editConversation(started) { form -> conversations.modelSaved(form, before, saved) }
        }
    }

    private fun sendOrStop() {
        val form = (session as? Session.Conversation)?.form ?: return
        if (form.sending || !(form.canStop || form.sendEnabled)) {
            return
        }
        // A leitura em andamento não pode desfazer o que esta ação mudar.
        watch += 1
        val started = visit
        editConversation { shown -> shown.copy(sending = true, notice = null) }
        val work = if (form.canStop) conversations::stop else conversations::send
        inBackground("send-conversation", { work(form) }) { next ->
            if (started == visit) {
                session = next.withSheet(session.sheet)
                (next as? Session.Conversation)?.form?.takeIf { shown -> shown.keepsReading }?.let(::watchConversation)
            }
        }
    }

    private fun allowAction(allow: Boolean) {
        val form = (session as? Session.Conversation)?.form ?: return
        val card = form.permission ?: return
        if (form.sending || card.sending != null) {
            return
        }
        // Uma leitura feita antes do envio traria o cartão de volta.
        watch += 1
        val started = visit
        editConversation { shown -> shown.copy(permission = card.copy(sending = allow), notice = null) }
        inBackground("allow-action", { conversations.allow(form, allow) }) { outcome ->
            editConversation(started) { shown -> conversations.allowed(shown, allow, outcome) }
            val shown = (session as? Session.Conversation)?.form
            if (started == visit && shown != null) {
                if (outcome == QuestionOutcome.Unreachable) watchConversation(shown) else readConversation(shown)
            }
        }
    }

    private fun answerQuestion(skip: Boolean) {
        val form = (session as? Session.Conversation)?.form ?: return
        val card = form.question ?: return
        if (form.sending || card.sending != null || !(skip || card.canAnswer)) {
            return
        }
        // Uma leitura feita antes do envio traria o cartão de volta.
        watch += 1
        val started = visit
        val sending = if (skip) QuestionForm.Sending.Skip else QuestionForm.Sending.Answer
        editConversation { shown -> shown.copy(question = card.copy(sending = sending), notice = null) }
        inBackground("answer-question", { conversations.answer(form, skip) }) { outcome ->
            editConversation(started) { shown -> conversations.answered(shown, skip, outcome) }
            val shown = (session as? Session.Conversation)?.form
            if (started == visit && shown != null) {
                if (outcome == QuestionOutcome.Unreachable) watchConversation(shown) else readConversation(shown)
            }
        }
    }

    private fun readConversation(form: ConversationForm) {
        val token = ++watch
        inBackground("read-conversation", { conversations.read(form) }) { reading ->
            val current = session as? Session.Conversation
            if (token == watch && reading != null && current != null) {
                val next = conversations.received(current.form, reading)
                session = next.withSheet(current.sheet ?: next.sheet)
                (next as? Session.Conversation)?.form?.takeIf { shown -> shown.keepsReading }?.let(::watchConversation)
            }
        }
    }

    private fun watchConversation(form: ConversationForm) {
        if (!visible) {
            return
        }
        val token = ++watch
        window.decorView.postDelayed(
            {
                if (token == watch && !isDestroyed) {
                    readConversation(form)
                }
            },
            READ_EVERY_MS,
        )
    }

    private companion object {
        const val READ_EVERY_MS: Long = 2_000
    }
}
