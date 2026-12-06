package dev.remoteagent.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.RunForm

@Composable
fun RunScreen(
    form: RunForm,
    onContinuation: (String) -> Unit,
    onSend: () -> Unit,
    onCancel: () -> Unit,
    onBack: () -> Unit,
    onWeb: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Bg),
    ) {
        AppBar(
            title = form.title,
            onBack = onBack,
            onWeb = if (form.showsWeb) onWeb else null,
            webDescription = form.webLabel,
        )
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (form.showsSkeleton) {
                repeat(form.skeletonCount) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Soft),
                    )
                }
            }
            form.phrase?.let { phrase -> Phrase(phrase) }
            if (form.badge != null || form.complement != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    form.badge?.let { badge -> RunBadge(badge) }
                    form.complement?.let { complement ->
                        Text(text = complement, color = Muted, fontSize = 14.sp)
                    }
                }
            }
            if (form.bubble.isNotEmpty()) {
                Text(
                    text = form.bubble,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Surface)
                            .border(1.dp, Line, RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    color = Fg,
                    fontSize = 16.sp,
                )
            }
            form.tools.forEach { tool ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ToolBadge(tool.badge)
                    Text(text = tool.name, color = Muted, fontSize = 14.sp)
                }
            }
            form.branch?.let { branch ->
                Text(
                    text = branch,
                    color = Fg,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                )
            }
            form.pullRequestLabel?.let { label ->
                Text(
                    text = label,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Surface)
                            .border(1.dp, Line, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    color = Fg,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                )
            }
            if (form.showsField) {
                Text(text = form.fieldLabel, color = Fg, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                BasicTextField(
                    value = form.continuation,
                    onValueChange = onContinuation,
                    enabled = !form.sending,
                    textStyle = TextStyle(color = Fg, fontSize = 16.sp),
                    cursorBrush = SolidColor(Fg),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(96.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Surface)
                            .border(1.dp, Line, RoundedCornerShape(10.dp))
                            .padding(12.dp),
                    decorationBox = { inner ->
                        Box {
                            if (form.continuation.isEmpty()) {
                                Text(text = form.placeholder, color = Muted, fontSize = 16.sp)
                            }
                            inner()
                        }
                    },
                )
                ActionButton(
                    label = form.sendLabel,
                    background = Primary,
                    content = PrimaryFg,
                    enabled = form.sendEnabled,
                    busy = form.sending,
                    onClick = onSend,
                )
            }
            if (form.cancelVisible) {
                ActionButton(
                    label = form.cancelLabel,
                    background = Falha,
                    content = PrimaryFg,
                    enabled = !form.cancelling,
                    busy = form.cancelling,
                    onClick = onCancel,
                )
            }
        }
        form.notice?.let { notice ->
            Notice(text = notice, error = form.noticeError, wait = form.noticeWait)
        }
    }
}

@Composable
private fun RunBadge(text: String) {
    val failed = text == "Falhou"
    val done = text == "Concluída"
    val cancelled = text == "Cancelada"
    val background =
        when {
            failed -> FalhaBg
            done -> OkBg
            cancelled -> ParadoBg
            else -> RunBg
        }
    val color =
        when {
            failed -> Falha
            done -> Ok
            cancelled -> Parado
            else -> Run
        }
    Text(
        text = text,
        modifier =
            Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(background)
                .padding(horizontal = 8.dp, vertical = 4.dp),
        color = color,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun ToolBadge(text: String) {
    val done = text == "concluída"
    Text(
        text = text,
        modifier =
            Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(if (done) OkBg else RunBg)
                .padding(horizontal = 8.dp, vertical = 4.dp),
        color = if (done) Ok else Run,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun ActionButton(
    label: String,
    background: Color,
    content: Color,
    enabled: Boolean,
    busy: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(background)
                .clickable(enabled = enabled && !busy, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (busy) Color.Transparent else content,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
        )
        if (busy) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = content,
            )
        }
    }
}
