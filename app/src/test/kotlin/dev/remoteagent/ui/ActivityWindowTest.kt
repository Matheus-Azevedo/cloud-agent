package dev.remoteagent.ui

import dev.remoteagent.repositoryFile
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityWindowTest {
    @Test
    fun activityHidesTheNavigationBar() {
        val source = repositoryFile("app/src/main/kotlin/dev/remoteagent/ui/MainActivity.kt").readText()

        assertTrue(source.contains("WindowInsets.Type.navigationBars()"))
        assertTrue(source.contains("controller.hide("))
        assertTrue(source.contains("navigationBarsPadding()"))
        assertTrue(source.contains("statusBarsPadding()"))
        assertTrue(source.contains("WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS"))
        assertTrue(source.contains("isStatusBarContrastEnforced = false"))
        assertFalse(source.contains("Type.statusBars()"))
        assertTrue(source.contains("peekDecorView()"))
    }

    /** Sem isto, até o Android 14 o teclado cobre o botão de enviar. */
    @Test
    fun keyboardPushesTheComposerUp() {
        val manifest = repositoryFile("app/src/main/AndroidManifest.xml").readText()

        assertTrue(manifest.contains("android:windowSoftInputMode=\"adjustResize\""))
    }
}
