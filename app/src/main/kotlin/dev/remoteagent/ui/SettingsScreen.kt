package dev.remoteagent.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.SettingsForm

@Composable
fun SettingsScreen(
    form: SettingsForm,
    onAskDelete: () -> Unit,
    onCancelDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    onBack: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Bg),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AppBar(title = form.title, onBack = if (form.showsBack) onBack else null)
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(16.dp),
            ) {
                Phrase(form.phrase)
                Spacer(modifier = Modifier.height(12.dp))
                AccountCard(form)
                Spacer(modifier = Modifier.height(12.dp))
                Phrase(form.about)
                Spacer(modifier = Modifier.height(12.dp))
                DangerButton(label = form.deleteLabel, onClick = onAskDelete)
            }
            val notice = form.notice
            if (notice != null) {
                Notice(text = notice, error = false)
            }
        }
        if (form.confirming) {
            ConfirmSheet(form = form, onCancel = onCancelDelete, onConfirm = onConfirmDelete)
        }
    }
}

@Composable
private fun AccountCard(form: SettingsForm) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(10.dp))
                .padding(16.dp),
    ) {
        Text(text = "Chave", color = Muted, fontSize = 14.sp)
        Text(
            text = form.keyName,
            color = Fg,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (form.email != null) {
            Text(text = "Conta", color = Muted, fontSize = 14.sp)
            Text(text = form.email, color = Fg, fontSize = 16.sp)
        } else {
            Text(text = form.missingEmail, color = Muted, fontSize = 14.sp)
        }
    }
}

@Composable
private fun DangerButton(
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
                .border(1.dp, DangerBorder, RoundedCornerShape(10.dp))
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, color = Falha, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ConfirmSheet(
    form: SettingsForm,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Scrim)
                .padding(12.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Surface)
                    .padding(16.dp),
        ) {
            Text(
                text = form.confirmTitle,
                color = Fg,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = form.confirmBody, color = Fg, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(12.dp))
            OutlineButton(label = form.cancelLabel, onClick = onCancel)
            Spacer(modifier = Modifier.height(12.dp))
            DangerButton(label = form.deleteLabel, onClick = onConfirm)
        }
    }
}

@Composable
private fun OutlineButton(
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
