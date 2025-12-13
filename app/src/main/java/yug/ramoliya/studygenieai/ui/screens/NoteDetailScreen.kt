package yug.ramoliya.studygenieai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import yug.ramoliya.studygenieai.data.entity.NoteEntity
import yug.ramoliya.studygenieai.ui.viewmodel.NotesViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NoteDetailScreen(
    noteId: Long,
    notesVm: NotesViewModel,
    onBack: () -> Unit,
    onGenerateQuestions: (NoteEntity) -> Unit
) {
    val noteState by produceState<NoteEntity?>(initialValue = null, key1 = noteId) {
        value = notesVm.getNote(noteId)
    }

    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFFfc4a1a), Color(0xFFf7b733))
    )

    yug.ramoliya.studygenieai.ui.components.StudyGenieScaffold(
        title = noteState?.title ?: "Note",
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Back") }
                    Button(onClick = { noteState?.let { onGenerateQuestions(it) } }, modifier = Modifier.weight(1f), enabled = noteState != null) {
                        Text("Generate Questions")
                    }
                    OutlinedButton(onClick = { noteState?.let { notesVm.deleteNote(it.id); onBack() } }, modifier = Modifier.weight(1f)) {
                        Text("Delete")
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                val n = noteState
                if (n != null) {
                    val date = SimpleDateFormat("dd MMM, yyyy • HH:mm", Locale.getDefault()).format(Date(n.createdAt))
                    Text(n.title, style = MaterialTheme.typography.headlineSmall.copy(color = Color.White, fontWeight = FontWeight.Bold))
                    Text(date, style = MaterialTheme.typography.labelMedium.copy(color = Color.White.copy(alpha = 0.85f)))
                    androidx.compose.material3.Divider(Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = 0.25f))
                    yug.ramoliya.studygenieai.ui.components.MarkdownText(markdown = n.content, contentColor = Color.White)
                } else {
                    Text("Loading...", color = Color.White)
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(bottom = 100.dp))
            }
        }
    }
}
