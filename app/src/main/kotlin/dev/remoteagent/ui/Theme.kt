package dev.remoteagent.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFFFAFAFA)
val Surface = Color(0xFFFFFFFF)
val Fg = Color(0xFF18181B)
val Muted = Color(0xFF71717A)
val Line = Color(0xFFE4E4E7)
val Soft = Color(0xFFF4F4F5)
val Primary = Color(0xFF18181B)
val PrimaryFg = Color(0xFFFAFAFA)
val Falha = Color(0xFFB91C1C)
val FalhaBg = Color(0xFFFEE2E2)
val Ok = Color(0xFF15803D)
val OkBg = Color(0xFFDCFCE7)
val DangerBorder = Color(0xFFFECACA)
val Scrim = Color(0x7318181B)
val Parado = Color(0xFF52525B)
val ParadoBg = Color(0xFFF4F4F5)
val Curso = Color(0xFFB45309)
val CursoBg = Color(0xFFFEF3C7)
val Run = Color(0xFF2563EB)
val RunBg = Color(0xFFDBEAFE)

@Composable
fun RemoteAgentTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme =
            lightColorScheme(
                primary = Primary,
                onPrimary = PrimaryFg,
                background = Bg,
                surface = Surface,
                onSurface = Fg,
                error = Falha,
            ),
        content = content,
    )
}
