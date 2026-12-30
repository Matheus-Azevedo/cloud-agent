package dev.remoteagent.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.ConnectForm
import dev.remoteagent.domain.MachinePath

@Composable
fun ConnectScreen(
    form: ConnectForm,
    onForm: (ConnectForm) -> Unit,
    onConnect: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().background(Bg).imePadding()) {
        AppBar(title = form.title)
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Phrase(form.phrase)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MachinePath.entries.forEach { path ->
                    PathTab(
                        label = path.label,
                        selected = path == form.path,
                        modifier = Modifier.weight(1f),
                        onClick = { onForm(form.choose(path)) },
                    )
                }
            }
            Text(text = form.help, color = Muted, fontSize = 14.sp)
            Field(
                label = "Endereço",
                value = form.address,
                enabled = !form.connecting,
                onValue = { value -> onForm(form.copy(address = value)) },
            )
            Field(
                label = "Segredo",
                value = form.secret,
                secret = true,
                enabled = !form.connecting,
                onValue = { value -> onForm(form.copy(secret = value)) },
            )
            Block(
                label = "Conectar",
                kind = ButtonKind.Primary,
                enabled = form.ready,
                busy = form.connecting,
                onClick = onConnect,
            )
        }
        form.notice?.let { notice -> Notice(text = notice, error = true) }
    }
}

@Composable
private fun PathTab(
    label: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            modifier
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (selected) Primary else Surface)
                .border(1.dp, if (selected) Primary else Line, RoundedCornerShape(10.dp))
                .tap(onDark = selected, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) PrimaryFg else Fg,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
