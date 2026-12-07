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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.FoldersForm
import dev.remoteagent.application.MachinePath
import dev.remoteagent.application.conversationStatusLabel
import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.Folder

@Composable
fun FoldersScreen(
    form: FoldersForm,
    onAddress: (String) -> Unit,
    onSecret: (String) -> Unit,
    onPath: (MachinePath) -> Unit,
    onSave: () -> Unit,
    onRetry: () -> Unit,
    onDisconnect: () -> Unit,
    onSelect: (Folder) -> Unit,
    onOpenConversation: (Conversation) -> Unit,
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
            if (form.showsAsk) {
                PathChoices(form = form, onPath = onPath)
                Text(text = form.pathHelp, color = Muted, fontSize = 14.sp)
                Field(label = form.addressLabel, value = form.addressDraft, secret = false, onValue = onAddress)
                Field(label = form.secretLabel, value = form.secretDraft, secret = true, onValue = onSecret)
                Block(label = form.saveLabel, primary = true, onClick = onSave)
            }
            if (form.showsDisconnect) {
                Text(text = form.connectedLine, color = Fg, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                if (form.showsRefresh) {
                    Block(label = form.refreshLabel, primary = false, onClick = onRetry)
                }
                Block(label = form.disconnectLabel, primary = false, onClick = onDisconnect)
            }
            if (form.showsFolders || form.showsEmpty) {
                SectionLabel(form.foldersLabel)
            }
            if (form.showsFolders) {
                form.folders.forEach { folder ->
                    FolderRow(folder = folder, onSelect = { onSelect(folder) })
                }
            }
            if (form.showsEmpty) {
                Text(text = form.emptyCopy, color = Muted, fontSize = 14.sp)
            }
            if (form.showsConversationList) {
                SectionLabel(form.conversationsLabel)
                if (form.conversations.isEmpty()) {
                    Text(text = form.emptyConversations, color = Muted, fontSize = 14.sp)
                }
                form.conversations.forEach { conversation ->
                    ConversationRow(conversation = conversation, onSelect = { onOpenConversation(conversation) })
                }
            }
            if (form.showsRetry) {
                Block(label = form.retryLabel, primary = false, onClick = onRetry)
            }
        }
        val notice = form.notice
        if (notice != null) {
            Notice(text = notice, error = form.noticeIsError)
        }
    }
}

@Composable
private fun SectionLabel(label: String) {
    Text(text = label, color = Fg, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun PathChoices(
    form: FoldersForm,
    onPath: (MachinePath) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PathChip(form.cableLabel, form.path == MachinePath.Cable, Modifier.weight(1f)) {
            onPath(MachinePath.Cable)
        }
        PathChip(form.wifiLabel, form.path == MachinePath.Wifi, Modifier.weight(1f)) {
            onPath(MachinePath.Wifi)
        }
        PathChip(form.tunnelLabel, form.path == MachinePath.Tunnel, Modifier.weight(1f)) {
            onPath(MachinePath.Tunnel)
        }
    }
}

@Composable
private fun PathChip(
    label: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            modifier
                .height(40.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (selected) Primary else Surface)
                .border(1.dp, if (selected) Primary else Line, RoundedCornerShape(999.dp))
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) PrimaryFg else Fg,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun FolderRow(
    folder: Folder,
    onSelect: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(12.dp))
                .clickable(onClick = onSelect)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(text = folder.name, color = Fg, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(text = folder.path, color = Muted, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
    }
}

@Composable
private fun ConversationRow(
    conversation: Conversation,
    onSelect: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(12.dp))
                .clickable(onClick = onSelect)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(text = conversation.folder, color = Fg, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(text = conversationStatusLabel(conversation.status), color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    secret: Boolean,
    onValue: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = label, color = Fg, fontSize = 14.sp, fontWeight = FontWeight.Medium)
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
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValue,
                singleLine = true,
                visualTransformation =
                    if (secret) {
                        PasswordVisualTransformation()
                    } else {
                        VisualTransformation.None
                    },
                textStyle = TextStyle(color = Fg, fontFamily = FontFamily.Monospace, fontSize = 14.sp),
                cursorBrush = SolidColor(Fg),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun Block(
    label: String,
    primary: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (primary) Primary else Surface)
                .border(1.dp, if (primary) Primary else Line, RoundedCornerShape(10.dp))
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (primary) PrimaryFg else Fg,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
