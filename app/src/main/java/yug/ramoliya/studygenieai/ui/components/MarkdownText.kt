package yug.ramoliya.studygenieai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Lightweight Markdown renderer tailored for our AI outputs.
 *
 * Supported (subset):
 * - Headings: #, ##, ###
 * - Lists: -, *, + and ordered lists "1)", "1." prefixes
 * - Bold: **text**  | Italic: *text*  | Inline code: `code`
 * - Fenced code blocks: ``` ... ```
 * - Horizontal rule: ---
 *
 * It purposefully renders line-by-line for performance and to avoid heavy deps.
 */
@Composable
fun MarkdownText(
    markdown: String,
    contentColor: Color = Color.Unspecified,
    codeBg: Color = Color(0xFF000000).copy(alpha = 0.25f),
) {
    val lines = remember(markdown) { markdown.replace("\r", "").split('\n') }
    var inCodeBlock = remember(markdown) { false }

    Column(modifier = Modifier.fillMaxWidth()) {
        lines.forEach { rawLine ->
            val line = rawLine
            if (line.trim().startsWith("```")) {
                inCodeBlock = !inCodeBlock
                return@forEach
            }
            if (inCodeBlock) {
                CodeLine(line = line, contentColor = contentColor, bg = codeBg)
                return@forEach
            }
            val t = line.trim()
            when {
                t.isEmpty() -> Spacer(Modifier.height(6.dp))
                t == "---" -> {
                    Surface(
                        color = contentColor.takeIf { it != Color.Unspecified }?.copy(alpha = 0.2f)
                            ?: MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                    ) {}
                    Spacer(Modifier.height(8.dp))
                }
                t.startsWith("### ") -> Heading(text = t.removePrefix("### "), level = 3, contentColor)
                t.startsWith("## ") -> Heading(text = t.removePrefix("## "), level = 2, contentColor)
                t.startsWith("# ") -> Heading(text = t.removePrefix("# "), level = 1, contentColor)
                t.matches(Regex("[0-9]+[\\.)].*")) -> ListLine(text = t.substringAfter(' '), ordered = true, contentColor = contentColor)
                t.startsWith("- ") || t.startsWith("* ") || t.startsWith("+ ") -> ListLine(text = t.substring(2), ordered = false, contentColor = contentColor)
                else -> BodyLine(text = t, contentColor = contentColor)
            }
        }
    }
}

@Composable
private fun Heading(text: String, level: Int, color: Color) {
    val style = when (level) {
        1 -> MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold)
        2 -> MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        else -> MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
    }
    Text(
        text = text,
        style = style.copy(color = resolveColor(color)),
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun ListLine(text: String, ordered: Boolean, contentColor: Color) {
    val bullet = if (ordered) "•" else "•"
    val styled = inlineStyles(text, resolveColor(contentColor))
    Text(
        text = buildAnnotatedString { append(bullet); append("  "); append(styled) },
        style = MaterialTheme.typography.bodyLarge,
        color = resolveColor(contentColor),
        modifier = Modifier.padding(vertical = 2.dp)
    )
}

@Composable
private fun BodyLine(text: String, contentColor: Color) {
    val styled = inlineStyles(text, resolveColor(contentColor))
    Text(
        text = styled,
        style = MaterialTheme.typography.bodyLarge,
        color = resolveColor(contentColor),
        modifier = Modifier.padding(vertical = 2.dp),
        maxLines = Int.MAX_VALUE,
        overflow = TextOverflow.Clip
    )
}

@Composable
private fun CodeLine(line: String, contentColor: Color, bg: Color) {
    val txt = if (line.isEmpty()) " " else line
    Text(
        text = txt,
        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MaterialTheme.typography.bodyMedium.fontFamily),
        color = resolveColor(contentColor),
        modifier = Modifier
            .fillMaxWidth()
            .background(bg, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    )
}

private fun inlineStyles(text: String, color: Color): AnnotatedString {
    // Basic inline markdown: **bold**, *italic*, `code`
    return buildAnnotatedString {
        var i = 0
        val n = text.length
        while (i < n) {
            when {
                text.startsWith("**", i) -> {
                    val end = text.indexOf("**", i + 2)
                    if (end != -1) {
                        pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = color))
                        append(text.substring(i + 2, end))
                        pop()
                        i = end + 2
                    } else {
                        append("*")
                        i++
                    }
                }
                text.startsWith("*", i) -> {
                    val end = text.indexOf("*", i + 1)
                    if (end != -1) {
                        pushStyle(SpanStyle(fontStyle = FontStyle.Italic, color = color))
                        append(text.substring(i + 1, end))
                        pop()
                        i = end + 1
                    } else {
                        append("*")
                        i++
                    }
                }
                text.startsWith("`", i) -> {
                    val end = text.indexOf("`", i + 1)
                    if (end != -1) {
                        pushStyle(SpanStyle(background = Color(0xFF000000).copy(alpha = 0.25f), color = color))
                        append(text.substring(i + 1, end))
                        pop()
                        i = end + 1
                    } else {
                        append("`")
                        i++
                    }
                }
                else -> {
                    append(text[i])
                    i++
                }
            }
        }
    }
}

@Composable
private fun resolveColor(c: Color): Color = if (c == Color.Unspecified) MaterialTheme.colorScheme.onSurface else c
