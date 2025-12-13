package yug.ramoliya.studygenieai.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import yug.ramoliya.studygenieai.data.entity.NoteEntity
import yug.ramoliya.studygenieai.ui.viewmodel.NotesViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MyNotesScreen(vm: NotesViewModel, onOpenNote: (NoteEntity) -> Unit) {
    val notes by vm.notes.collectAsState()

    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF7F00FF), Color(0xFFE100FF))
    )

    yug.ramoliya.studygenieai.ui.components.StudyGenieScaffold(title = "My Notes") { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(12.dp),
                contentPadding = PaddingValues(bottom = 100.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(notes, key = { it.id }) { n ->
                    NoteGridCard(n, onOpen = { onOpenNote(n) }, onDelete = { vm.deleteNote(n.id) })
                }
            }
        }
    }
}

@Composable
private fun NoteGridCard(note: NoteEntity, onOpen: () -> Unit, onDelete: () -> Unit) {
    val showDialog: MutableState<Boolean> = remember { mutableStateOf(false) }
    if (showDialog.value) {
        AlertDialog(
            onDismissRequest = { showDialog.value = false },
            title = { Text("Delete note?") },
            text = { Text("This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { showDialog.value = false; onDelete() }) { Text("Delete", color = Color.Red) }
            },
            dismissButton = { TextButton(onClick = { showDialog.value = false }) { Text("Cancel") } }
        )
    }

    val date = remember(note.createdAt) {
        SimpleDateFormat("dd MMM, yyyy", Locale.getDefault()).format(Date(note.createdAt))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clickable { onOpen() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF).copy(alpha = 0.15f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.padding(12.dp)) {
                Text(note.title, style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontSize = 18.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.CalendarMonth, contentDescription = null, tint = Color(0xFFE0E0E0))
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text(date, style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFE0E0E0)))
                }
                androidx.compose.material3.Divider(Modifier.padding(vertical = 6.dp), color = Color.White.copy(alpha = 0.2f))
                Text(note.content.take(120) + if (note.content.length > 120) "…" else "", color = Color.White)
            }
            IconButton(onClick = { showDialog.value = true }, modifier = Modifier.align(Alignment.TopEnd)) {
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.Delete,
                    contentDescription = "Delete note",
                    tint = Color(0xFFFF8A80)
                )
            }
        }
    }
}
