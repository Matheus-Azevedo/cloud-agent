package dev.remoteagent.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.ConversationForm
import dev.remoteagent.domain.ConversationLine

@Composable
fun ConversationScreen(
    form: ConversationForm,
    onPrompt: (String) -> Unit,
    onSend: () -> Unit,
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
            form.lines.forEach { line ->
                LineText(line)
            }
            if (form.showsProcessing) {
                Text(text = form.processingLabel, color = Muted, fontSize = 14.sp)
            }
        }
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = form.promptLabel, color = Fg, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Surface)
                        .border(1.dp, Line, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                contentAlignment = Alignment.TopStart,
            ) {
                BasicTextField(
                    value = form.prompt,
                    onValueChange = onPrompt,
                    textStyle = TextStyle(color = Fg, fontSize = 16.sp),
                    cursorBrush = SolidColor(Fg),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 96.dp),
                )
            }
            Block(label = form.sendLabel, onClick = onSend)
        }
        val notice = form.notice
        if (notice != null) {
            Notice(text = notice, error = form.noticeIsError)
        }
    }
}

@Composable
private fun LineText(line: ConversationLine) {
    when (line.kind) {
        "assistant" -> {
            if (line.text.isNotBlank()) {
                Text(text = line.text, color = Fg, fontSize = 16.sp)
            }
        }

        "tool" -> {
            Text(text = "${line.name} ${line.state}".trim(), color = Muted, fontSize = 14.sp)
        }
    }
}

@Composable
private fun Block(
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Primary)
                .border(1.dp, Primary, RoundedCornerShape(10.dp))
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, color = PrimaryFg, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}
