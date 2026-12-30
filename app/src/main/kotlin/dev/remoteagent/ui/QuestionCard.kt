package dev.remoteagent.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.AnswerRow
import dev.remoteagent.application.QuestionForm

/** A pergunta que segura a run. Marcar uma opção não envia: quem envia é `Continuar`. */
@Composable
internal fun QuestionCard(
    form: QuestionForm,
    enabled: Boolean,
    onPick: (Int, Int) -> Unit,
    onAnswer: (Boolean) -> Unit,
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
        form.title?.let { title -> Text(text = title, color = Muted, fontSize = 14.sp) }
        form.question.items.forEachIndexed { index, item ->
            Text(text = item.prompt, color = Fg, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            if (item.multiple) {
                Text(text = form.multipleHint, color = Muted, fontSize = 14.sp)
            }
            item.options.forEachIndexed { option, label ->
                ModelRow(
                    label = label,
                    selected = option in form.picked[index].orEmpty(),
                    square = item.multiple,
                    enabled = free,
                    onPick = { onPick(index, option) },
                )
            }
        }
        Row(
            modifier = Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier.weight(1f)) {
                Block(
                    label = form.skipLabel,
                    enabled = free,
                    busy = form.sending == QuestionForm.Sending.Skip,
                    onClick = { onAnswer(true) },
                )
            }
            Box(Modifier.weight(1f)) {
                Block(
                    label = form.continueLabel,
                    kind = ButtonKind.Primary,
                    enabled = enabled && form.canAnswer,
                    busy = form.sending == QuestionForm.Sending.Answer,
                    onClick = { onAnswer(false) },
                )
            }
        }
    }
}

@Composable
internal fun AskedRows(rows: List<AnswerRow>) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Soft)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        rows.forEach { row ->
            Column {
                Text(text = row.prompt, color = Muted, fontSize = 14.sp)
                row.answer?.let { answer -> Text(text = answer, color = Fg, fontSize = 16.sp) }
            }
        }
    }
}
