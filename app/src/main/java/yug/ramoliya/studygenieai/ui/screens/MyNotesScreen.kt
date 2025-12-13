package yug.ramoliya.studygenieai.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import yug.ramoliya.studygenieai.data.entity.NoteEntity
import yug.ramoliya.studygenieai.ui.viewmodel.NotesViewModel

@Composable
fun MyNotesScreen(vm: NotesViewModel, onOpenNote: (NoteEntity) -> Unit) {
    val notes by vm.notes.collectAsState()

    yug.ramoliya.studygenieai.ui.components.StudyGenieScaffold(title = "My Notes") { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            items(notes) { n ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clickable { onOpenNote(n) }
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(n.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        androidx.compose.material3.Divider(Modifier.padding(vertical = 6.dp))
                        Text(n.content.take(400))
                    }
                }
            }
        }
    }
}
