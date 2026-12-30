package dev.remoteagent.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.SpaceForm
import dev.remoteagent.domain.Conversation
import dev.remoteagent.domain.ConversationRow
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun SpaceScreen(
    form: SpaceForm,
    onLink: () -> Unit,
    onBack: () -> Unit,
    onOpen: (Conversation) -> Unit,
    onNew: () -> Unit,
) {
    val groups = form.groups(LocalDate.now(), ZoneId.systemDefault())
    Column(modifier = Modifier.fillMaxSize().background(Bg)) {
        AppBar(
            title = form.title,
            onBack = onBack,
            trailing = { LinkChip(link = form.spaces.link, onClick = onLink) },
        )
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SpaceMeta(form.folder)
                    Text(
                        text = form.folder.path,
                        color = Muted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                    )
                }
            }
            form.emptyCopy?.let { copy -> item { Phrase(copy) } }
            groups.forEach { group ->
                group.label?.let { label ->
                    item {
                        Text(
                            text = label.uppercase(),
                            color = Muted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                items(group.rows) { row -> ConversationCard(row) { onOpen(row.conversation) } }
            }
        }
        if (form.showsNew) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
            Box(Modifier.background(Surface).padding(horizontal = 16.dp, vertical = 12.dp)) {
                Block(label = "Nova conversa", kind = ButtonKind.Primary, onClick = onNew)
            }
        }
    }
}

@Composable
private fun ConversationCard(
    row: ConversationRow,
    onClick: () -> Unit,
) {
    Card(onClick = onClick) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = row.conversation.title ?: row.conversation.folder,
                color = Fg,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = row.time.orEmpty(),
                    modifier = Modifier.weight(1f),
                    color = Muted,
                    fontSize = 14.sp,
                )
                StatusBadge(row.conversation.status)
            }
        }
    }
}

@Composable
fun StartSheet(
    form: SpaceForm,
    onChoose: (Int) -> Unit,
    onStart: () -> Unit,
    onDismiss: () -> Unit,
) {
    Sheet(title = "Onde começar", onDismiss = onDismiss) {
        form.choices.forEachIndexed { index, choice ->
            ModelRow(
                label = choice.label,
                selected = index == form.starting,
                detail = choice.path,
                onPick = { onChoose(index) },
            )
        }
        Block(label = "Abrir conversa", kind = ButtonKind.Primary, onClick = onStart)
    }
}
