package dev.remoteagent.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Modifier.tap(
    enabled: Boolean = true,
    onDark: Boolean = false,
    onClick: () -> Unit,
): Modifier {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    return this
        .graphicsLayer { alpha = if (pressed && enabled) 0.72f else 1f }
        .clickable(
            interactionSource = interaction,
            indication = ripple(color = if (onDark) PrimaryFg else Fg),
            enabled = enabled,
            onClick = onClick,
        )
}

/** Toque sem ondulação, para o fundo de uma folha. */
@Composable
fun Modifier.plainTap(onClick: () -> Unit): Modifier =
    clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onClick,
    )

@Composable
fun AppBar(
    title: String,
    onBack: (() -> Unit)? = null,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Column {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .background(Surface),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBack != null) {
                    BarIcon(description = "Voltar", onClick = onBack) { BackIcon() }
                }
                Column(
                    modifier =
                        Modifier
                            .weight(1f)
                            .padding(start = if (onBack == null) 12.dp else 0.dp),
                ) {
                    Text(
                        text = title,
                        color = Fg,
                        fontSize = if (subtitle == null) 20.sp else 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            color = Muted,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (trailing != null) {
                    Box(modifier = Modifier.padding(start = 8.dp, end = 8.dp)) { trailing() }
                }
            }
        }
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Line),
        )
    }
}

@Composable
fun Phrase(text: String) {
    Text(
        text = text,
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Soft)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        color = Fg,
        fontSize = 16.sp,
    )
}

@Composable
fun Notice(
    text: String,
    error: Boolean,
    wait: Boolean = false,
) {
    val background =
        when {
            wait -> Curso
            error -> Falha
            else -> Fg
        }
    Text(
        text = text,
        modifier =
            Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(background)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        color = PrimaryFg,
        fontSize = 14.sp,
    )
}

@Composable
private fun BarIcon(
    description: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .tap(onClick = onClick)
                .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        icon()
    }
}

@Composable
private fun BackIcon() {
    Canvas(modifier = Modifier.size(22.dp)) {
        val stroke =
            Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            )
        val path =
            Path().apply {
                moveTo(size.width * 15f / 24f, size.height * 6f / 24f)
                lineTo(size.width * 9f / 24f, size.height * 12f / 24f)
                lineTo(size.width * 15f / 24f, size.height * 18f / 24f)
            }
        drawPath(path, color = Fg, style = stroke)
    }
}
