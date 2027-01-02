package dev.remoteagent.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun SelectorRow(
    label: String,
    enabled: Boolean,
    open: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(10.dp))
                .tap(enabled = enabled, onClick = onToggle)
                .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, modifier = Modifier.weight(1f), color = Fg, fontSize = 16.sp)
        Chevron(open = open)
    }
}

@Composable
internal fun Chevron(open: Boolean) {
    Canvas(
        modifier =
            Modifier
                .size(18.dp)
                .graphicsLayer { rotationZ = if (open) 180f else 0f },
    ) {
        val stroke =
            Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            )
        val path =
            Path().apply {
                moveTo(size.width * 0.22f, size.height * 0.38f)
                lineTo(size.width * 0.5f, size.height * 0.66f)
                lineTo(size.width * 0.78f, size.height * 0.38f)
            }
        drawPath(path, color = Muted, style = stroke)
    }
}

@Composable
internal fun ModelRow(
    label: String,
    selected: Boolean,
    detail: String? = null,
    mono: Boolean = true,
    badge: String? = null,
    /** Marca discreta ao lado do nome. */
    tag: String? = null,
    /** Explicação da opção, abaixo do nome. */
    note: String? = null,
    /** Caixa quadrada, para lista que aceita várias opções. */
    square: Boolean = false,
    enabled: Boolean = true,
    onPick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Surface)
                .border(1.dp, if (selected) Fg else Line, RoundedCornerShape(10.dp))
                .tap(enabled = enabled, onClick = onPick)
                .semantics {
                    this.selected = selected
                    role = if (square) Role.Checkbox else Role.RadioButton
                }.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(18.dp)
                    .border(2.dp, if (selected) Fg else Line, if (square) RoundedCornerShape(4.dp) else CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    modifier =
                        Modifier
                            .size(8.dp)
                            .clip(if (square) RoundedCornerShape(2.dp) else CircleShape)
                            .background(Fg),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = label,
                    color = Fg,
                    fontSize = 16.sp,
                    fontWeight = if (detail == null) FontWeight.Normal else FontWeight.SemiBold,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (tag != null) {
                    Text(
                        text = tag,
                        color = Muted,
                        fontSize = 12.sp,
                        modifier =
                            Modifier
                                .border(1.dp, Line, RoundedCornerShape(9.dp))
                                .padding(horizontal = 7.dp, vertical = 1.dp),
                    )
                }
            }
            if (note != null) {
                Text(text = note, color = Muted, fontSize = 14.sp)
            }
            if (detail != null) {
                Text(
                    text = detail,
                    color = Muted,
                    fontSize = 14.sp,
                    fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
                )
            }
        }
        if (badge != null) {
            Badge(badge, Ok, OkBg)
        }
    }
}

@Composable
internal fun SwitchMark(on: Boolean) {
    Box(
        modifier =
            Modifier
                .width(48.dp)
                .height(28.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (on) Fg else Color(0xFFD4D4D8)),
    ) {
        Box(
            modifier =
                Modifier
                    .padding(3.dp)
                    .size(22.dp)
                    .offset(x = if (on) 20.dp else 0.dp)
                    .clip(CircleShape)
                    .background(Surface),
        )
    }
}
