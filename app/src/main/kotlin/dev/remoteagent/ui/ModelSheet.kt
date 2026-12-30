package dev.remoteagent.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.ModelForm

/** `onModel` só muda a folha. `onPick` também grava a escolha no computador. */
@Composable
fun ModelSheet(
    model: ModelForm,
    onModel: (ModelForm) -> Unit,
    onPick: (ModelForm) -> Unit,
) {
    Sheet(title = "Modelo", onDismiss = { onModel(model.copy(open = false)) }) {
        Text(text = model.help, color = Muted, fontSize = 14.sp)
        model.problem?.let { problem -> Text(text = problem, color = Muted, fontSize = 14.sp) }
        ModelRow(
            label = ModelForm.AUTO,
            selected = model.models.none { item -> item.id == model.selectedId },
            onPick = { onPick(model.pick(null)) },
        )
        model.models.forEach { item ->
            ModelRow(
                label = item.displayName,
                selected = model.selectedId == item.id,
                onPick = { onPick(model.pick(item.id)) },
            )
        }
        model.rows.forEach { row ->
            if (row.switch) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .tap { onPick(model.pickParam(row.id, row.flipped())) }
                            .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = row.label, color = Fg, fontSize = 16.sp)
                    SwitchMark(on = row.switchedOn)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = row.label, color = Fg, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    SelectorRow(
                        label = row.valueLabel,
                        enabled = true,
                        open = row.open,
                        onToggle = { onModel(model.toggleParam(row.id)) },
                    )
                    if (row.open) {
                        row.options.forEach { option ->
                            ModelRow(
                                label = option.displayName,
                                selected = option.value == row.value,
                                onPick = { onPick(model.pickParam(row.id, option.value)) },
                            )
                        }
                    }
                }
            }
        }
    }
}
