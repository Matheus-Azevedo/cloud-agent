package dev.remoteagent.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.Link
import dev.remoteagent.application.conversationListLabel
import dev.remoteagent.application.conversationStatusLabel
import dev.remoteagent.domain.Conversation

internal enum class ButtonKind { Primary, Outline, Danger }

@Composable
internal fun Block(
    label: String,
    kind: ButtonKind = ButtonKind.Outline,
    enabled: Boolean = true,
    busy: Boolean = false,
    onClick: () -> Unit,
) {
    val primary = kind == ButtonKind.Primary
    val color =
        when (kind) {
            ButtonKind.Primary -> PrimaryFg
            ButtonKind.Outline -> Fg
            ButtonKind.Danger -> Falha
        }
    val border =
        when (kind) {
            ButtonKind.Primary -> Primary
            ButtonKind.Outline -> Line
            ButtonKind.Danger -> DangerBorder
        }
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = if (enabled || busy) 1f else 0.45f }
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (primary) Primary else Surface)
                .border(1.dp, border, RoundedCornerShape(10.dp))
                .tap(enabled = enabled && !busy, onDark = primary, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (busy) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = color)
        } else {
            Text(text = label, color = color, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
internal fun Field(
    label: String,
    value: String,
    secret: Boolean = false,
    enabled: Boolean = true,
    onValue: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = label, color = Fg, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        BasicTextField(
            value = value,
            onValueChange = onValue,
            enabled = enabled,
            singleLine = true,
            visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
            textStyle = TextStyle(color = Fg, fontFamily = FontFamily.Monospace, fontSize = 14.sp),
            cursorBrush = SolidColor(Fg),
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
            // A caixa faz parte do campo, para o toque valer nela inteira.
            decorationBox = { text ->
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Surface)
                            .border(1.dp, Line, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) { text() }
            },
        )
    }
}

@Composable
internal fun Badge(
    label: String,
    color: Color = Muted,
    background: Color = Soft,
) {
    Text(
        text = label,
        color = color,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        modifier =
            Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(background)
                .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

@Composable
internal fun StatusBadge(status: String) {
    val label = conversationStatusLabel(status)
    when (status) {
        "running" -> Live(label)
        "finished" -> Badge(label, Ok, OkBg)
        "error", "failed" -> Badge(label, Falha, FalhaBg)
        else -> Badge(label, Parado, ParadoBg)
    }
}

@Composable
internal fun ListBadge(item: Conversation) {
    val label = conversationListLabel(item)
    when {
        item.running || item.failed || item.open == null -> StatusBadge(item.status)
        item.open -> Badge(label, Ok, OkBg)
        else -> Badge(label, Parado, ParadoBg)
    }
}

@Composable
internal fun Live(label: String) {
    val transition = rememberInfiniteTransition(label = "ao-vivo")
    val glow by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "ponto",
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier
                .size(8.dp)
                .graphicsLayer { alpha = glow }
                .clip(CircleShape)
                .background(Run),
        )
        Text(text = label, color = Run, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** O caminho em uso. Na Conversa só o ponto, para sobrar espaço para o título. */
@Composable
internal fun LinkChip(
    link: Link,
    dotOnly: Boolean = false,
    onClick: () -> Unit,
) {
    val state = if (link.up) "respondendo" else "sem resposta"
    Box(
        modifier =
            Modifier
                .then(if (dotOnly) Modifier.size(32.dp) else Modifier.height(32.dp))
                .clip(RoundedCornerShape(999.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(999.dp))
                .tap(onClick = onClick)
                .semantics { contentDescription = "Caminho em uso: ${link.path.label}, $state" },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (dotOnly) 0.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(if (link.up) Ok else Falha))
            if (!dotOnly) {
                Text(text = link.path.label, color = Fg, fontSize = 14.sp)
            }
        }
    }
}

/** Folha presa ao fim da tela. Tocar fora fecha. */
@Composable
internal fun Sheet(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Scrim)
                .plainTap(onDismiss),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier =
                Modifier
                    .imePadding()
                    .padding(12.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Surface)
                    .plainTap {}
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = title, color = Fg, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            content()
        }
    }
}

@Composable
internal fun Card(
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(12.dp))
                .tap(onClick = onClick),
    ) { content() }
}
