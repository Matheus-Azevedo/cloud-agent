package dev.remoteagent.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.remoteagent.application.AnswerBlock
import dev.remoteagent.application.AnswerPiece
import dev.remoteagent.application.answerBlocks

@Composable
fun AnswerCard(text: String) {
    val blocks = remember(text) { answerBlocks(text) }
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
        blocks.forEach { block -> AnswerLine(block) }
    }
}

@Composable
private fun AnswerLine(block: AnswerBlock) {
    when (block) {
        is AnswerBlock.Paragraph -> Body(block.pieces, Modifier.padding(start = indent(block.depth)))
        is AnswerBlock.Heading -> Heading(block)
        is AnswerBlock.Item -> Item(block)
        is AnswerBlock.Quote -> Quote(block)
        is AnswerBlock.Code -> CodeBox(block.text)
        is AnswerBlock.Table -> TableRows(block)
        AnswerBlock.Rule -> Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
    }
}

// Depois do terceiro nível o recuo para, para sobrar largura.
private fun indent(depth: Int) = (minOf(depth, 3) * 18).dp

@Composable
private fun Body(
    pieces: List<AnswerPiece>,
    modifier: Modifier = Modifier,
    color: Color = Fg,
) {
    Text(text = styled(pieces), color = color, fontSize = 16.sp, modifier = modifier)
}

@Composable
private fun Heading(block: AnswerBlock.Heading) {
    Text(
        text = styled(block.pieces),
        color = Fg,
        fontSize = if (block.level <= 2) 19.sp else 17.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 4.dp).semantics { heading() },
    )
}

@Composable
private fun Item(block: AnswerBlock.Item) {
    Row(
        modifier = Modifier.padding(start = indent(block.depth)),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = block.mark,
            color = Fg,
            fontSize = 16.sp,
            modifier = if (block.mark == "•") Modifier else Modifier.widthIn(min = 22.dp),
        )
        Body(block.pieces, Modifier.weight(1f))
    }
}

@Composable
private fun Quote(block: AnswerBlock.Quote) {
    Body(
        pieces = block.pieces,
        color = Muted,
        modifier =
            Modifier
                .drawBehind { drawRect(Line, size = size.copy(width = 3.dp.toPx())) }
                .padding(start = 12.dp),
    )
}

@Composable
private fun CodeBox(text: String) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Soft)
                .border(1.dp, Line, RoundedCornerShape(8.dp))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(text = text, color = Fg, fontSize = 13.sp, fontFamily = FontFamily.Monospace, softWrap = false)
    }
}

/** Cada linha da tabela vira um bloco com o nome da coluna e o valor: as colunas não cabem no celular. */
@Composable
private fun TableRows(table: AnswerBlock.Table) {
    val rows = table.rows.ifEmpty { listOf(table.header.map { emptyList() }) }
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, Line, RoundedCornerShape(8.dp)),
    ) {
        rows.forEachIndexed { index, row ->
            if (index > 0) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
            }
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(if (index % 2 == 0) Surface else Bg)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                table.header.forEachIndexed { column, name ->
                    if (row[column].isNotEmpty() || table.rows.isEmpty()) {
                        TableCell(name, row[column])
                    }
                }
            }
        }
    }
}

@Composable
private fun TableCell(
    name: List<AnswerPiece>,
    value: List<AnswerPiece>,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (name.isNotEmpty()) {
            Text(
                text = styled(name),
                color = Muted,
                fontSize = 14.sp,
                modifier = Modifier.width(92.dp).alignByBaseline(),
            )
        }
        Text(text = styled(value), color = Fg, fontSize = 15.sp, modifier = Modifier.weight(1f).alignByBaseline())
    }
}

private val LinkStyles = TextLinkStyles(SpanStyle(color = Run, textDecoration = TextDecoration.Underline))

private fun styled(pieces: List<AnswerPiece>): AnnotatedString =
    buildAnnotatedString {
        pieces.forEach { piece ->
            val style =
                SpanStyle(
                    fontWeight = if (piece.bold) FontWeight.SemiBold else null,
                    fontStyle = if (piece.italic) FontStyle.Italic else null,
                    fontFamily = if (piece.code) FontFamily.Monospace else null,
                    background = if (piece.code) Soft else Color.Unspecified,
                )
            val link = piece.link
            if (link == null) {
                withStyle(style) { append(piece.text) }
            } else {
                withLink(LinkAnnotation.Url(link, LinkStyles)) { withStyle(style) { append(piece.text) } }
            }
        }
    }
