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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.remoteagent.application.DeleteKey
import dev.remoteagent.application.KeyForm
import dev.remoteagent.application.ReadInstallation
import dev.remoteagent.application.Session
import dev.remoteagent.application.ValidateKey
import dev.remoteagent.data.api.MeClient
import dev.remoteagent.data.credencial.AndroidKeystoreKeys
import dev.remoteagent.data.credencial.FileCredentialVault
import java.io.File
import kotlin.concurrent.thread

class MainActivity : ComponentActivity() {
    private var session by mutableStateOf<Session>(Session.Key(KeyForm.idle()))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val vault = FileCredentialVault(File(filesDir, "credential.bin"), AndroidKeystoreKeys())
        val validateKey = ValidateKey(MeClient(), vault)
        val deleteKey = DeleteKey(vault)
        session = ReadInstallation(vault).execute()
        setContent {
            RemoteAgentTheme {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .navigationBarsPadding(),
                ) {
                    when (val current = session) {
                        is Session.Key -> {
                            KeyScreen(
                                form = current.form,
                                onDraft = { draft -> updateDraft(draft) },
                                onValidate = { validate(validateKey) },
                            )
                        }

                        is Session.Settings -> {
                            SettingsScreen(
                                form = current.form,
                                onAskDelete = { askDelete() },
                                onCancelDelete = { cancelDelete(deleteKey) },
                                onConfirmDelete = { session = deleteKey.confirm() },
                            )
                        }
                    }
                }
            }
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

    private fun validate(validateKey: ValidateKey) {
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
                if (!isDestroyed) {
                    session = next
                }
            }
        }
    }

    private fun askDelete() {
        val settings = session as? Session.Settings ?: return
        session = Session.Settings(settings.form.copy(confirming = true))
    }

    private fun cancelDelete(deleteKey: DeleteKey) {
        val settings = session as? Session.Settings ?: return
        session = deleteKey.cancel(settings.form)
    }
}
