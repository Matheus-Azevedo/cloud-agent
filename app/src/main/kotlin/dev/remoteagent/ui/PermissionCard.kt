package dev.remoteagent.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.PermissionForm

/** O Claude quer agir e espera. A resposta vale só para esta ação. */
@Composable
internal fun PermissionCard(
    form: PermissionForm,
    enabled: Boolean,
    onReply: (Boolean) -> Unit,
) {
    val free = enabled && form.sending == null
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Surface)
                .border(1.dp, Fg, RoundedCornerShape(12.dp))
                .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = form.permission.title, color = Fg, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        if (form.permission.where.isNotBlank()) {
            Text(text = form.permission.where, color = Muted, fontSize = 14.sp)
        }
        if (form.permission.preview.isNotBlank()) {
            Text(
                text = form.permission.preview,
                color = Fg,
                fontSize = 14.sp,
                fontFamily = FontFamily.Monospace,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Soft)
                        .heightIn(max = 280.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
            )
        }
        form.cutNotice?.let { notice -> Text(text = notice, color = Muted, fontSize = 14.sp) }
        Row(
            modifier = Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier.weight(1f)) {
                Block(
                    label = form.denyLabel,
                    enabled = free,
                    busy = form.sending == false,
                    onClick = { onReply(false) },
                )
            }
            Box(Modifier.weight(1f)) {
                Block(
                    label = form.allowLabel,
                    kind = ButtonKind.Primary,
                    enabled = free,
                    busy = form.sending == true,
                    onClick = { onReply(true) },
                )
            }
        }
    }
}
