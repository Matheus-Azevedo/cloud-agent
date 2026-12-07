package dev.remoteagent.ui

import dev.remoteagent.repositoryFile
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OpeningManifestTest {
    @Test
    fun manifestIsPortraitWithInternet() {
        val text = repositoryFile("app/src/main/AndroidManifest.xml").readText()

        assertTrue(text.contains("android:screenOrientation=\"portrait\""))
        assertTrue(text.contains("android:configChanges=\"orientation|screenSize|screenLayout|smallestScreenSize|keyboardHidden\""))
        assertTrue(text.contains("android.permission.INTERNET"))
    }

    @Test
    fun manifestUsesTheAppIcon() {
        val text = repositoryFile("app/src/main/AndroidManifest.xml").readText()

        assertTrue(text.contains("android:icon=\"@mipmap/ic_launcher\""))
        assertFalse(text.contains("sym_def_app_icon"))
    }
}
