package dev.remoteagent.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.MachineSheet
import dev.remoteagent.domain.MachinePath

@Composable
fun MachineSheetView(
    sheet: MachineSheet,
    version: String,
    onSheet: (MachineSheet?) -> Unit,
    onUse: (MachinePath) -> Unit,
    onSaveAddress: () -> Unit,
    onSaveSecret: () -> Unit,
    onForget: () -> Unit,
) {
    when (sheet.step) {
        MachineSheet.Step.Paths -> {
            Sheet(title = "Máquina", onDismiss = { onSheet(null) }) {
                sheet.rows.forEach { row ->
                    ModelRow(
                        label = row.path.label,
                        selected = row.active,
                        detail = row.detail,
                        mono = row.address != null,
                        badge = row.badge,
                        onPick = { if (row.address == null) onSheet(sheet.edit(row.path)) else onUse(row.path) },
                    )
                }
                Block(label = "Editar endereço") { onSheet(sheet.edit(sheet.active)) }
                Block(label = "Trocar segredo") { onSheet(sheet.replaceSecret()) }
                Block(label = "Esquecer esta máquina", kind = ButtonKind.Danger) {
                    onSheet(sheet.copy(step = MachineSheet.Step.Forget))
                }
                Text(
                    text = "Versão do app: $version",
                    color = Muted,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        MachineSheet.Step.Address -> {
            Sheet(title = sheet.addressTitle, onDismiss = { onSheet(null) }) {
                Text(text = sheet.addressHelp, color = Muted, fontSize = 14.sp)
                Field(
                    label = "Endereço",
                    value = sheet.draft,
                    enabled = !sheet.saving,
                    onValue = { value -> onSheet(sheet.copy(draft = value)) },
                )
                sheet.notice?.let { notice -> Text(text = notice, color = Falha, fontSize = 14.sp) }
                Block(
                    label = "Salvar e usar",
                    kind = ButtonKind.Primary,
                    enabled = sheet.canSave,
                    busy = sheet.saving,
                    onClick = onSaveAddress,
                )
                Block(label = "Voltar") { onSheet(sheet.paths()) }
            }
        }

        MachineSheet.Step.Secret -> {
            Sheet(title = "Trocar segredo", onDismiss = { onSheet(null) }) {
                Text(
                    text = "Copie o segredo da página Celular. Ele vale para os três caminhos. Os endereços continuam os mesmos.",
                    color = Muted,
                    fontSize = 14.sp,
                )
                Field(
                    label = "Segredo",
                    value = sheet.secret,
                    secret = true,
                    enabled = !sheet.saving,
                    onValue = { value -> onSheet(sheet.copy(secret = value)) },
                )
                sheet.notice?.let { notice -> Text(text = notice, color = Falha, fontSize = 14.sp) }
                Block(
                    label = "Salvar e usar",
                    kind = ButtonKind.Primary,
                    enabled = sheet.canSaveSecret,
                    busy = sheet.saving,
                    onClick = onSaveSecret,
                )
                Block(label = "Voltar") { onSheet(sheet.back()) }
            }
        }

        MachineSheet.Step.Fallen -> {
            val other = sheet.alternative ?: return
            Sheet(title = sheet.fallenTitle, onDismiss = { onSheet(null) }) {
                Text(
                    text = "O ${other.label} está no ar. Quer usar o ${other.label}?",
                    color = Muted,
                    fontSize = 14.sp,
                )
                Block(label = "Usar ${other.label}", kind = ButtonKind.Primary) { onUse(other) }
                Block(label = "Continuar no ${sheet.active.label}") { onSheet(null) }
            }
        }

        MachineSheet.Step.Forget -> {
            Sheet(title = "Esquecer esta máquina?", onDismiss = { onSheet(null) }) {
                Text(
                    text = "O segredo e os endereços saem deste celular. Para voltar, copie de novo da página Celular.",
                    color = Muted,
                    fontSize = 14.sp,
                )
                Block(label = "Esquecer", kind = ButtonKind.Danger, onClick = onForget)
                Block(label = "Cancelar") { onSheet(sheet.paths()) }
            }
        }
    }
}
