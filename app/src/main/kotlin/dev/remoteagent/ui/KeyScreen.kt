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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.KeyForm

@Composable
fun KeyScreen(
    form: KeyForm,
    onDraft: (String) -> Unit,
    onValidate: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Bg),
    ) {
        AppBar(form.title)
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .padding(16.dp),
        ) {
            Phrase(form.phrase)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = form.label,
                color = Fg,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            KeyField(form = form, onDraft = onDraft)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = form.help,
                color = if (form.helpIsError) Falha else Muted,
                fontSize = 14.sp,
            )
            Spacer(modifier = Modifier.height(12.dp))
            ValidateButton(form = form, onValidate = onValidate)
        }
        val notice = form.notice
        if (notice != null) {
            Notice(text = notice, error = form.noticeIsError)
        }
    }
}

@Composable
private fun KeyField(
    form: KeyForm,
    onDraft: (String) -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Surface)
                .border(
                    width = 1.dp,
                    color = if (form.helpIsError) Falha else Line,
                    shape = RoundedCornerShape(10.dp),
                ).padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (form.draft.isEmpty() && !form.masked) {
            Text(
                text = form.placeholder,
                color = Muted,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
            )
        }
        BasicTextField(
            value = form.draft,
            onValueChange = onDraft,
            enabled = form.fieldEnabled,
            singleLine = true,
            visualTransformation =
                if (form.masked) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
            textStyle =
                TextStyle(
                    color = Fg,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                ),
            cursorBrush = SolidColor(Fg),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ValidateButton(
    form: KeyForm,
    onValidate: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Primary)
                .clickable(enabled = !form.busy, onClick = onValidate),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = form.buttonLabel,
            color = if (form.busy) Color.Transparent else PrimaryFg,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
        )
        if (form.busy) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = PrimaryFg,
            )
        }
    }
}
