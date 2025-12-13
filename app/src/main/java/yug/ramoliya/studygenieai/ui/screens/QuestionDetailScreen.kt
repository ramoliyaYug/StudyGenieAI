package yug.ramoliya.studygenieai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import yug.ramoliya.studygenieai.data.entity.QuestionEntity
import yug.ramoliya.studygenieai.ui.viewmodel.QuestionsViewModel

@Composable
fun QuestionDetailScreen(
    noteId: Long,
    startIndex: Int,
    questionsVm: QuestionsViewModel,
    onBack: () -> Unit,
    onJumpTo: (Int) -> Unit
) {
    val mcqs by questionsVm.mcqs(noteId).collectAsState(initial = emptyList())
    val shorts by questionsVm.shorts(noteId).collectAsState(initial = emptyList())
    val questions: List<QuestionEntity> = mcqs + shorts
    val currentIndex = startIndex.coerceIn(0, (questions.size - 1).coerceAtLeast(0))
    val q = questions.getOrNull(currentIndex)

    val gradient = Brush.verticalGradient(colors = listOf(Color(0xFF8360c3), Color(0xFF2ebf91)))

    yug.ramoliya.studygenieai.ui.components.StudyGenieScaffold(
        title = "Question ${currentIndex + 1}/${questions.size}",
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Back") }
                    OutlinedButton(onClick = { onJumpTo((currentIndex - 1).coerceAtLeast(0)) }, enabled = currentIndex > 0, modifier = Modifier.weight(1f)) { Text("Previous") }
                    Button(onClick = { onJumpTo((currentIndex + 1).coerceAtMost(questions.lastIndex)) }, enabled = currentIndex < questions.lastIndex, modifier = Modifier.weight(1f)) { Text("Next") }
                }
            }
        }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().background(gradient)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                if (q == null) {
                    Text("No questions yet.", color = Color.White)
                } else {
                    QuestionDetailCard(q)
                }
            }
        }
    }
}

@Composable
private fun QuestionDetailCard(q: QuestionEntity) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF).copy(alpha = 0.15f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(q.type, style = MaterialTheme.typography.labelLarge.copy(color = Color.White))
            Divider(Modifier.padding(vertical = 6.dp), color = Color.White.copy(alpha = 0.2f))
            yug.ramoliya.studygenieai.ui.components.MarkdownText(markdown = q.question, contentColor = Color.White)
            if (q.type == "MCQ" && !q.options.isNullOrBlank()) {
                Divider(Modifier.padding(vertical = 6.dp), color = Color.White.copy(alpha = 0.2f))
                val opts = q.options.split("|")
                val labels = listOf("A", "B", "C", "D")
                opts.forEachIndexed { idx, s ->
                    val label = labels.getOrNull(idx) ?: ""
                    val isCorrect = q.answer.trim().equals(label, ignoreCase = true) || q.answer.trim() == s.trim()
                    val color = if (isCorrect) Color(0xFF00E676) else Color.White
                    androidx.compose.material3.AssistChip(
                        onClick = {},
                        label = { Text("$label) $s", color = color) }
                    )
                }
            }
            Divider(Modifier.padding(vertical = 6.dp), color = Color.White.copy(alpha = 0.2f))
            Text("Answer: ${q.answer}", color = Color(0xFF00E676))
            if (!q.explanation.isNullOrBlank()) {
                            Divider(Modifier.padding(vertical = 6.dp), color = Color.White.copy(alpha = 0.2f))
                            Text("Explanation:", style = MaterialTheme.typography.titleSmall.copy(color = Color.White))
                            yug.ramoliya.studygenieai.ui.components.MarkdownText(markdown = q.explanation ?: "", contentColor = Color.White)
                        }
        }
    }
}
