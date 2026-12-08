package dev.remoteagent.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import dev.remoteagent.application.toolStateLabel
import dev.remoteagent.domain.ConversationLine

@Composable
fun ConversationScreen(
    form: ConversationForm,
    onPrompt: (String) -> Unit,
    onSend: () -> Unit,
    onCommand: (String) -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Bg),
    ) {
        AppBar(title = form.title, onBack = onBack)
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MessageList(form.messages)
            if (form.showsProcessing) {
                Text(text = form.processingLabel, color = Muted, fontSize = 14.sp)
            }
        }
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (form.showsCommandMenu) {
                CommandMenu(
                    commands = form.visibleCommands,
                    notice = form.commandNotice,
                    onCommand = onCommand,
                )
            }
            Text(text = form.promptLabel, color = Fg, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Surface)
                        .border(1.dp, Line, RoundedCornerShape(12.dp))
                        .padding(start = 12.dp, top = 12.dp, end = 8.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.End,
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
                            .heightIn(min = 72.dp),
                )
                SendArrow(
                    description = if (form.canStop) form.stopLabel else form.sendLabel,
                    enabled = form.sendEnabled || form.canStop,
                    busy = form.busy && !form.canStop,
                    stop = form.canStop,
                    onClick = onSend,
                )
            }
        }
        val notice = form.notice
        if (notice != null) {
            Notice(text = notice, error = form.noticeIsError)
        }
    }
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
private fun MessageList(lines: List<ConversationLine>) {
    var index = 0
    while (index < lines.size) {
        val line = lines[index]
        if (line.kind == "user" && line.text.isNotBlank()) {
            UserPrompt(line.text)
            index += 1
            continue
        }
        if (line.kind == "assistant" && line.text.isNotBlank()) {
            AnswerCard(line.text)
            index += 1
            continue
        }
        if (line.kind == "tool") {
            val tools = mutableListOf<ConversationLine>()
            while (index < lines.size && lines[index].kind == "tool") {
                tools += lines[index]
                index += 1
            }
            ToolStrip(tools)
            continue
        }
        index += 1
    }
}

@Composable
private fun ToolStrip(lines: List<ConversationLine>) {
    val latest = linkedMapOf<String, String>()
    lines.forEach { line ->
        if (line.name.isNotBlank()) {
            latest[line.name] = line.state
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        latest.forEach { (name, state) ->
            Text(
                text = "$name · ${toolStateLabel(state)}",
                color = Muted,
                fontSize = 13.sp,
            )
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
