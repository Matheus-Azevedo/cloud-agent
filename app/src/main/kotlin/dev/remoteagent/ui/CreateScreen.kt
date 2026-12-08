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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.CreateForm
import dev.remoteagent.application.RemoteConversation
import dev.remoteagent.domain.ListedRepository

@Composable
fun CreateScreen(
    form: CreateForm,
    onRepository: (String) -> Unit,
    onBranch: (String) -> Unit,
    onPrompt: (String) -> Unit,
    onPickRepository: (String) -> Unit,
    onPickModel: (String?) -> Unit,
    onToggleModels: () -> Unit,
    onToggleParam: (String) -> Unit,
    onPickParam: (String, String) -> Unit,
    onPullRequest: (Boolean) -> Unit,
    onCreate: () -> Unit,
    onOpenConversation: (RemoteConversation) -> Unit,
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
            Phrase(form.phrase)
            FormField(
                label = form.repositoryField,
                value = form.repositoryUrl,
                placeholder = form.urlPlaceholder,
                help = form.urlError ?: form.repositoryHelp,
                helpIsError = form.urlError != null,
                mono = true,
                singleLine = true,
                enabled = form.fieldsEnabled,
                onValue = onRepository,
            )
            if (form.showsRepoSkeleton) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Soft),
                )
            }
            if (form.showsRepositories) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    form.repositories.forEach { repository ->
                        RepositoryRow(
                            repository = repository,
                            selected = repository.url == form.selectedUrl,
                            onPick = { onPickRepository(repository.url) },
                        )
                    }
                }
            }
            if (form.showsExtras) {
                FormField(
                    label = form.branchField,
                    value = form.branch,
                    placeholder = "",
                    help = form.branchHelp,
                    helpIsError = false,
                    mono = true,
                    singleLine = true,
                    enabled = form.fieldsEnabled,
                    onValue = onBranch,
                )
                FormField(
                    label = form.promptField,
                    value = form.prompt,
                    placeholder = "",
                    help = null,
                    helpIsError = false,
                    mono = false,
                    singleLine = false,
                    enabled = form.fieldsEnabled,
                    onValue = onPrompt,
                )
                ModelBox(
                    form = form,
                    onToggleModels = onToggleModels,
                    onPickModel = onPickModel,
                    onToggleParam = onToggleParam,
                    onPickParam = onPickParam,
                )
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Surface)
                            .border(1.dp, Line, RoundedCornerShape(12.dp))
                            .tap(enabled = form.fieldsEnabled) { onPullRequest(!form.autoCreatePr) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = form.pullRequestField, color = Fg, fontSize = 16.sp, modifier = Modifier.weight(1f))
                    SwitchMark(on = form.autoCreatePr)
                }
            }
            CreateButton(label = form.createLabel, busy = form.busy, onClick = onCreate)
            Text(
                text = form.conversationsLabel,
                color = Fg,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            if (form.conversations.isEmpty()) {
                Text(text = form.emptyConversations, color = Muted, fontSize = 14.sp)
            }
            form.conversations.forEach { conversation ->
                CreatedConversation(conversation = conversation, onOpen = { onOpenConversation(conversation) })
            }
        }
        val notice = form.notice
        if (notice != null) {
            Notice(text = notice, error = !form.noticeWait, wait = form.noticeWait)
        }
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    placeholder: String,
    help: String?,
    helpIsError: Boolean,
    mono: Boolean,
    singleLine: Boolean,
    enabled: Boolean,
    onValue: (String) -> Unit,
) {
    Column {
        Text(text = label, color = Fg, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Box(
            modifier =
                Modifier
                    .padding(top = 6.dp)
                    .fillMaxWidth()
                    .height(if (singleLine) 48.dp else 96.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Surface)
                    .border(1.dp, if (helpIsError) Falha else Line, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(text = placeholder, color = Muted, fontFamily = FontFamily.Monospace, fontSize = 14.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onValue,
                enabled = enabled,
                singleLine = singleLine,
                textStyle =
                    TextStyle(
                        color = Fg,
                        fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
                        fontSize = if (mono) 14.sp else 16.sp,
                    ),
                cursorBrush = SolidColor(Fg),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (help != null) {
            Text(
                text = help,
                modifier = Modifier.padding(top = 4.dp),
                color = if (helpIsError) Falha else Muted,
                fontSize = 14.sp,
            )
        }
    }
}

@Composable
private fun RepositoryRow(
    repository: ListedRepository,
    selected: Boolean,
    onPick: () -> Unit,
) {
    Text(
        text = repository.label,
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Surface)
                .border(1.dp, if (selected) Fg else Line, RoundedCornerShape(10.dp))
                .tap(onClick = onPick)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        color = Fg,
        fontFamily = FontFamily.Monospace,
        fontSize = 13.sp,
    )
}

@Composable
private fun ModelBox(
    form: CreateForm,
    onToggleModels: () -> Unit,
    onPickModel: (String?) -> Unit,
    onToggleParam: (String) -> Unit,
    onPickParam: (String, String) -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(12.dp))
                .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = form.modelField, color = Fg, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        SelectorRow(
            label = form.currentModelLabel,
            enabled = form.fieldsEnabled,
            open = form.modelMenuOpen,
            onToggle = onToggleModels,
        )
        Text(text = form.modelHelp, color = Muted, fontSize = 14.sp)
        if (form.modelMenuOpen) {
            ModelRow(label = form.defaultModel, selected = form.selectedModelId == null, onPick = { onPickModel(null) })
            form.models.forEach { model ->
                ModelRow(
                    label = model.displayName,
                    selected = form.selectedModelId == model.id,
                    onPick = { onPickModel(model.id) },
                )
            }
        }
        form.parameterRows.forEach { row ->
            if (row.switch) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .tap(enabled = form.fieldsEnabled) { onPickParam(row.id, row.flipped()) }
                            .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = row.label, color = Fg, fontSize = 16.sp, modifier = Modifier.weight(1f))
                    SwitchMark(on = row.switchedOn)
                }
            } else {
                Text(text = row.label, color = Fg, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                SelectorRow(
                    label = row.valueLabel,
                    enabled = form.fieldsEnabled,
                    open = row.open,
                    onToggle = { onToggleParam(row.id) },
                )
                if (row.open) {
                    row.options.forEach { option ->
                        ModelRow(
                            label = option.displayName,
                            selected = option.value == row.value,
                            onPick = { onPickParam(row.id, option.value) },
                        )
                    }
                }
            }
        }
    }
}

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
    onPick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Surface)
                .border(1.dp, if (selected) Fg else Line, RoundedCornerShape(10.dp))
                .tap(onClick = onPick)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(18.dp)
                    .border(2.dp, if (selected) Fg else Line, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    modifier =
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Fg),
                )
            }
        }
        Text(text = label, color = Fg, fontSize = 16.sp)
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

@Composable
private fun CreatedConversation(
    conversation: RemoteConversation,
    onOpen: () -> Unit,
) {
    Text(
        text = conversation.name,
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(12.dp))
                .tap(onClick = onOpen)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        color = Fg,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun CreateButton(
    label: String,
    busy: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Primary)
                .tap(enabled = !busy, onDark = true, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (busy) Color.Transparent else PrimaryFg,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
        )
        if (busy) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = PrimaryFg,
            )
        }
    }
}
