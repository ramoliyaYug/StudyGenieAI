package yug.ramoliya.studygenieai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import yug.ramoliya.studygenieai.data.entity.QuestionEntity
import yug.ramoliya.studygenieai.ui.viewmodel.NotesViewModel
import yug.ramoliya.studygenieai.ui.viewmodel.QuestionsViewModel

@Composable
fun QuestionsByNoteScreen(
    noteId: Long,
    questionsVm: QuestionsViewModel,
    notesVm: NotesViewModel,
    onOpenQuestion: (Int) -> Unit,
    onBack: () -> Unit
) {
    val note by androidx.compose.runtime.produceState(initialValue = null as yug.ramoliya.studygenieai.data.entity.NoteEntity?, key1 = noteId) { value = notesVm.getNote(noteId) }
    val mcqs by questionsVm.mcqs(noteId).collectAsState(initial = emptyList())
    val shorts by questionsVm.shorts(noteId).collectAsState(initial = emptyList())

    // Combine MCQs first then Shorts into a single flat list for indexing
    val combined: List<QuestionEntity> = mcqs + shorts

    val gradient = Brush.verticalGradient(colors = listOf(Color(0xFFFF512F), Color(0xFFF09819)))

    yug.ramoliya.studygenieai.ui.components.StudyGenieScaffold(
        title = note?.title ?: "Questions",
        onBack = onBack,
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("MCQs: ${mcqs.size} • Short: ${shorts.size}")
                    Text(note?.let { "From note #${it.id}" } ?: "")
                }
            }
        }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().background(gradient)) {
            if (combined.isEmpty()) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("No questions found for this note.", color = Color.White)
                    Text("Tip: Generate questions from the note content.", color = Color.White.copy(alpha = 0.8f))
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 12.dp))
                    androidx.compose.material3.Button(
                        onClick = { note?.let { questionsVm.generateForNote(it.id, it.content) } },
                        enabled = note != null
                    ) { Text("Generate Questions") }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    if (mcqs.isNotEmpty()) {
                        item { SectionHeader("MCQs") }
                        itemsIndexed(mcqs) { index, q ->
                            QuestionListCard(q, index, onOpenQuestion)
                        }
                    }
                    if (shorts.isNotEmpty()) {
                        item { SectionHeader("Short Answers") }
                        itemsIndexed(shorts) { sidx, q ->
                            val globalIndex = mcqs.size + sidx
                            QuestionListCard(q, globalIndex, onOpenQuestion)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold),
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun QuestionListCard(q: QuestionEntity, index: Int, onOpen: (Int) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen(index) },
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF).copy(alpha = 0.15f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text("#${index + 1} • ${q.type}", color = Color.White.copy(alpha = 0.9f))
            Divider(Modifier.padding(vertical = 6.dp), color = Color.White.copy(alpha = 0.2f))
            Text(q.question, color = Color.White, maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
    }
}
