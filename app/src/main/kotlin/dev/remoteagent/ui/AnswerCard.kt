package dev.remoteagent.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.AnswerBlock
import dev.remoteagent.application.AnswerPiece
import dev.remoteagent.application.answerBlocks

@Composable
fun AnswerCard(text: String) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Surface)
                .border(1.dp, Line, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        answerBlocks(text).forEach { block ->
            AnswerLine(block)
        }
    }
}

@Composable
private fun AnswerLine(block: AnswerBlock) {
    if (block.bullet) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "•", color = Fg, fontSize = 16.sp)
            Text(text = styled(block.pieces), color = Fg, fontSize = 16.sp, modifier = Modifier.weight(1f))
        }
    } else {
        Text(text = styled(block.pieces), color = Fg, fontSize = 16.sp)
    }
}

private fun styled(pieces: List<AnswerPiece>): AnnotatedString =
    buildAnnotatedString {
        pieces.forEach { piece ->
            withStyle(
                SpanStyle(
                    fontWeight = if (piece.bold) FontWeight.SemiBold else FontWeight.Normal,
                    fontFamily = if (piece.code) FontFamily.Monospace else FontFamily.Default,
                    background = if (piece.code) Soft else Color.Unspecified,
                ),
            ) {
                append(piece.text)
            }
        }
    }
