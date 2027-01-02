package dev.remoteagent.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.ConversationForm
import dev.remoteagent.application.ConversationItem
import dev.remoteagent.application.Notices
import dev.remoteagent.application.toolStateLabel

@Composable
fun ConversationScreen(
    form: ConversationForm,
    onPrompt: (String) -> Unit,
    onSend: () -> Unit,
    onLink: () -> Unit,
    onModel: () -> Unit,
    onPick: (Int, Int) -> Unit,
    onWrite: (Int, String) -> Unit,
    onAnswer: (Boolean) -> Unit,
    onAllow: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Bg)
                .imePadding(),
    ) {
        AppBar(
            title = form.title,
            onBack = onBack,
            subtitle = form.subtitle,
            trailing = { LinkChip(link = form.link, dotOnly = true, onClick = onLink) },
        )
        val scroll = rememberScrollState()
        FollowTheEnd(scroll, form.items)
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .verticalScroll(scroll)
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            form.phrase?.let { phrase -> Phrase(phrase) }
            form.items.forEachIndexed { index, item ->
                key(index) {
                    when (item) {
                        is ConversationItem.Prompt -> UserPrompt(item.text)
                        is ConversationItem.Answer -> AnswerCard(item.text)
                        is ConversationItem.Asked -> AskedRows(item.rows)
                        is ConversationItem.Tools -> ToolSummary(item)
                        is ConversationItem.Noted -> Text(text = item.text, color = Muted, fontSize = 14.sp)
                    }
                }
            }
            form.question?.let { card ->
                QuestionCard(
                    form = card,
                    enabled = !form.sending,
                    onPick = onPick,
                    onWrite = onWrite,
                    onAnswer = onAnswer,
                )
            }
            form.permission?.let { card ->
                PermissionCard(form = card, enabled = !form.sending, onReply = onAllow)
            }
            if (form.keepsReading) {
                Live(form.liveLabel)
            }
            if (form.endLabel != null) {
                StatusBadge(form.status.orEmpty())
            }
            form.endReason?.let { reason -> Text(text = reason, color = Muted, fontSize = 14.sp) }
        }
        if (form.readOnly) {
            Text(
                text = Notices.READ_ONLY,
                color = Muted,
                fontSize = 14.sp,
                modifier = Modifier.padding(16.dp),
            )
        } else {
            Composer(form = form, onPrompt = onPrompt, onSend = onSend, onModel = onModel)
        }
        form.notice?.let { notice -> Notice(text = notice, error = form.noticeIsError) }
    }
}

/** Abre no fim da conversa e acompanha o que chega, a menos que a pessoa tenha subido a tela. */
@Composable
private fun FollowTheEnd(
    scroll: ScrollState,
    items: List<ConversationItem>,
) {
    var bottom by remember { mutableIntStateOf(0) }
    LaunchedEffect(scroll.maxValue, items.isEmpty()) {
        if (items.isNotEmpty() && scroll.maxValue != Int.MAX_VALUE) {
            if (scroll.value >= bottom) {
                scroll.scrollTo(scroll.maxValue)
            }
            bottom = scroll.maxValue
        }
    }
}

@Composable
private fun Composer(
    form: ConversationForm,
    onPrompt: (String) -> Unit,
    onSend: () -> Unit,
    onModel: () -> Unit,
) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (form.showsCommandMenu) {
            CommandMenu(commands = form.visibleCommands, notice = form.commandNotice, onCommand = onPrompt)
        }
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Surface)
                    .border(1.dp, Line, RoundedCornerShape(12.dp))
                    .padding(start = 12.dp, top = 12.dp, end = 8.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BasicTextField(
                value = form.prompt,
                onValueChange = onPrompt,
                enabled = !form.busy,
                textStyle = TextStyle(color = Fg, fontSize = 16.sp),
                cursorBrush = SolidColor(Fg),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 72.dp, max = 200.dp)
                        .semantics { contentDescription = form.promptLabel },
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (form.showsModel) {
                    ModelChip(label = form.model.label, enabled = !form.busy, onClick = onModel)
                }
                Spacer(Modifier.weight(1f))
                SendArrow(
                    description = if (form.canStop) form.stopLabel else form.sendLabel,
                    enabled = form.sendEnabled || (form.canStop && !form.sending),
                    busy = form.sending,
                    stop = form.canStop && !form.sending,
                    onClick = onSend,
                )
            }
        }
    }
}

@Composable
private fun ModelChip(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Text(
        text = "$label ▾",
        color = Fg,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        modifier =
            Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(Soft)
                .tap(enabled = enabled, onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

@Composable
private fun CommandMenu(
    commands: List<dev.remoteagent.domain.FolderCommand>,
    notice: String?,
    onCommand: (String) -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(max = 220.dp)
                .verticalScroll(rememberScrollState())
                .clip(RoundedCornerShape(12.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(12.dp)),
    ) {
        if (notice != null) {
            Text(
                text = notice,
                color = Muted,
                fontSize = 14.sp,
                modifier = Modifier.padding(12.dp),
            )
        }
        commands.forEach { command ->
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .tap { onCommand(command.name) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(text = command.name, color = Fg, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                if (command.description.isNotBlank()) {
                    Text(text = command.description, color = Muted, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun ToolSummary(item: ConversationItem.Tools) {
    var open by remember { mutableStateOf(false) }
    Column {
        Text(
            text = "${if (open) "▾" else "▸"} ${item.summary}",
            color = Muted,
            fontSize = 14.sp,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .tap { open = !open }
                    .padding(horizontal = 2.dp, vertical = 8.dp),
        )
        if (open) {
            item.uses.forEach { use ->
                Text(
                    text = "${use.name} · ${toolStateLabel(use.state)}",
                    color = Muted,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 2.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun UserPrompt(text: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Text(
            text = text,
            color = Fg,
            fontSize = 16.sp,
            modifier =
                Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Soft)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun SendArrow(
    description: String,
    enabled: Boolean,
    busy: Boolean,
    stop: Boolean,
    onClick: () -> Unit,
) {
    val ready = enabled || busy
    Box(
        modifier =
            Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (ready) Primary else Line)
                .tap(enabled = enabled, onDark = ready, onClick = onClick)
                .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        when {
            stop -> {
                Box(Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(PrimaryFg))
            }

            busy -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = PrimaryFg,
                )
            }

            else -> {
                ArrowUp(color = if (enabled) PrimaryFg else Muted)
            }
        }
    }
}

@Composable
private fun ArrowUp(color: Color) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val stroke =
            Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            )
        val path =
            Path().apply {
                moveTo(size.width / 2f, size.height * 0.82f)
                lineTo(size.width / 2f, size.height * 0.18f)
                moveTo(size.width * 0.22f, size.height * 0.42f)
                lineTo(size.width / 2f, size.height * 0.16f)
                lineTo(size.width * 0.78f, size.height * 0.42f)
            }
        drawPath(path, color = color, style = stroke)
    }
}
