package dev.remoteagent.ui

import dev.remoteagent.repositoryFile
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OpeningManifestTest {
    @Test
    fun manifestIsPortraitWithoutInternet() {
        val text = repositoryFile("app/src/main/AndroidManifest.xml").readText()

        assertTrue(text.contains("android:screenOrientation=\"portrait\""))
        assertFalse(text.contains("android.permission.INTERNET"))
    }

    @Test
    fun manifestUsesTheAppIcon() {
        val text = repositoryFile("app/src/main/AndroidManifest.xml").readText()

        assertTrue(text.contains("android:icon=\"@mipmap/ic_launcher\""))
        assertFalse(text.contains("sym_def_app_icon"))
    }
}
