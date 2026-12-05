package dev.remoteagent.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AppBar(
    title: String,
    onBack: (() -> Unit)? = null,
    onSettings: (() -> Unit)? = null,
    settingsDescription: String = "Configurações",
) {
    Column {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(Surface),
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBack != null) {
                    BarIcon(description = "Voltar", onClick = onBack) { BackIcon() }
                }
                Text(
                    text = title,
                    modifier =
                        Modifier
                            .weight(1f)
                            .padding(start = if (onBack == null) 12.dp else 0.dp),
                    color = Fg,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                if (onSettings != null) {
                    BarIcon(description = settingsDescription, onClick = onSettings) { SettingsIcon() }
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
) {
    Text(
        text = text,
        modifier =
            Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (error) Falha else Fg)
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
                .clickable(onClick = onClick)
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

@Composable
private fun SettingsIcon() {
    Canvas(modifier = Modifier.size(22.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outer = size.minDimension / 2f
        val tooth = 5.dp.toPx()
        repeat(8) { index ->
            rotate(degrees = index * 45f, pivot = center) {
                drawRoundRect(
                    color = Fg,
                    topLeft = Offset(center.x - tooth / 2f, center.y - outer),
                    size = Size(tooth, outer * 0.46f),
                    cornerRadius = CornerRadius(tooth / 3f, tooth / 3f),
                )
            }
        }
        drawCircle(color = Fg, radius = outer * 0.62f, center = center)
        drawCircle(color = Surface, radius = outer * 0.28f, center = center)
    }
}
