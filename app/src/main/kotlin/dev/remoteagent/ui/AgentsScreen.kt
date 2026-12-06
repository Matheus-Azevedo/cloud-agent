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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.AgentLine
import dev.remoteagent.application.AgentsForm

@Composable
fun AgentsScreen(
    form: AgentsForm,
    onRefresh: () -> Unit,
    onMore: () -> Unit,
    onRetry: () -> Unit,
    onCreate: () -> Unit,
    onMachine: () -> Unit,
    onOpen: (AgentLine) -> Unit,
    onSettings: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Bg),
    ) {
        AppBar(
            title = form.title,
            onSettings = onSettings,
            settingsDescription = form.settingsLabel,
        )
        PullToRefreshBox(
            isRefreshing = form.refreshing,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Phrase(form.phrase)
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
                form.lines.forEach { line ->
                    AgentCard(line = line, onOpen = { onOpen(line) })
                }
                if (form.showsEmpty) {
                    Text(text = form.emptyCopy, color = Muted, fontSize = 14.sp)
                }
                if (form.showsMore) {
                    OutlineBlock(label = form.moreLabel, onClick = onMore)
                }
                if (form.showsRetry) {
                    OutlineBlock(label = form.retryLabel, onClick = onRetry)
                }
                if (form.showsCreate) {
                    PrimaryBlock(label = form.createLabel, onClick = onCreate)
                }
                if (form.showsMachine) {
                    OutlineBlock(label = form.machineLabel, onClick = onMachine)
                }
            }
        }
        val notice = form.notice
        if (notice != null) {
            Notice(text = notice, error = form.noticeIsError)
        }
    }
}

@Composable
private fun AgentCard(
    line: AgentLine,
    onOpen: () -> Unit,
) {
    val curso = line.stateLabel == "Em curso"
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(12.dp))
                .clickable(onClick = onOpen)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = line.name,
                modifier = Modifier.weight(1f),
                color = Fg,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = line.stateLabel,
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (curso) CursoBg else ParadoBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                color = if (curso) Curso else Parado,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Text(text = line.whenLabel, color = Muted, fontSize = 14.sp)
    }
}

@Composable
private fun PrimaryBlock(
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
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, color = PrimaryFg, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun OutlineBlock(
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(10.dp))
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, color = Fg, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}
