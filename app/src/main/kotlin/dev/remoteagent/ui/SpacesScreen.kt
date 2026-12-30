package dev.remoteagent.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.SpaceCard
import dev.remoteagent.application.SpacesForm
import dev.remoteagent.application.providerLabel
import dev.remoteagent.domain.Folder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpacesScreen(
    form: SpacesForm,
    onLink: () -> Unit,
    onSecret: () -> Unit,
    onRefresh: () -> Unit,
    onOpen: (Folder) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().background(Bg)) {
        AppBar(title = form.title, trailing = { LinkChip(link = form.link, onClick = onLink) })
        PullToRefreshBox(
            isRefreshing = form.refreshing,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (form.phase) {
                    SpacesForm.Phase.Loading -> {
                        items(3) { Skeleton() }
                    }

                    SpacesForm.Phase.Ready -> {
                        items(form.cards) { card -> SpaceCardView(card) { onOpen(card.folder) } }
                    }

                    SpacesForm.Phase.Empty -> {
                        item { Phrase(form.emptyCopy) }
                    }

                    SpacesForm.Phase.Down -> {
                        item { Phrase(form.downCopy) }
                        if (form.refused) {
                            item { Block(label = "Trocar segredo", kind = ButtonKind.Primary, onClick = onSecret) }
                        }
                        item { Block(label = "Tentar de novo", onClick = onRefresh) }
                        item { Block(label = "Trocar de caminho", onClick = onLink) }
                    }
                }
            }
        }
        form.notice?.let { notice -> Notice(text = notice, error = true) }
    }
}

@Composable
private fun Skeleton() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Soft),
    )
}

@Composable
private fun SpaceCardView(
    card: SpaceCard,
    onClick: () -> Unit,
) {
    Card(onClick = onClick) {
        Row(
            modifier = Modifier.height(IntrinsicSize.Min).padding(top = 12.dp, bottom = 12.dp, end = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                    .background(spaceColor(card.folder.color)),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = card.folder.name,
                        modifier = Modifier.weight(1f),
                        color = Fg,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (card.running) {
                        Live("Rodando")
                    }
                }
                SpaceMeta(folder = card.folder, last = card.count)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SpaceMeta(
    folder: Folder,
    last: String? = null,
) {
    val texts = listOfNotNull(folder.accountLabel, last)
    val provider = folder.provider
    if (texts.isEmpty() && provider == null) {
        return
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        if (provider != null) {
            Badge(providerLabel(provider))
        }
        if (texts.isNotEmpty()) {
            Text(text = texts.joinToString(" · "), color = Muted, fontSize = 13.sp)
        }
    }
}

/** A cor chega como `#rrggbb`. Ausente ou ilegível, vale a cor padrão. */
internal fun spaceColor(value: String?): Color {
    val digits = value?.removePrefix("#")?.takeIf { text -> text.length == 6 } ?: return Muted
    val rgb = digits.toLongOrNull(16) ?: return Muted
    return Color(0xFF000000 or rgb)
}
