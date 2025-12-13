package yug.ramoliya.studygenieai.ui.screens

import android.graphics.Bitmap
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import yug.ramoliya.studygenieai.ui.viewmodel.ScanNotesViewModel

@Composable
fun ScanNotesScreen(
    vm: ScanNotesViewModel,
    onNotesReady: (String) -> Unit
) {
    val image by vm.imagePreview.collectAsState()
    val notes by vm.generatedNotes.collectAsState()
    val loading by vm.loading.collectAsState()
    val context = LocalContext.current

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri: Uri? ->
            if (uri != null) {
                val bmp = loadBitmapFromUri(context, uri)
                if (bmp != null) vm.setImage(bmp)
            }
        }
    )

    yug.ramoliya.studygenieai.ui.components.StudyGenieScaffold(
        title = "Scan Notes",
        bottomBar = {
            androidx.compose.material3.Surface(shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { vm.generateQuestionsForCurrent(null) },
                        enabled = notes.isNotBlank() && !loading,
                        modifier = Modifier.weight(1f)
                    ) { Text("Generate Questions") }
                    Button(
                        onClick = { vm.saveNotes(title = "Scanned Notes") { onNotesReady(notes) } },
                        enabled = notes.isNotBlank() && !loading,
                        modifier = Modifier.weight(1f)
                    ) { Text("Save Notes") }
                }
            }
        }
    ) { innerPadding ->
        val gradient = androidx.compose.ui.graphics.Brush.verticalGradient(
            colors = listOf(androidx.compose.ui.graphics.Color(0xFF00F260), androidx.compose.ui.graphics.Color(0xFF0575E6))
        )
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
        ) {
            androidx.compose.foundation.lazy.LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }) { Text("Pick Image") }
                        // TODO: Replace with CameraX preview and capture
                        Button(enabled = image != null && !loading, onClick = { vm.generateNotesFromImage() }) {
                            Text("Generate Notes")
                        }
                    }
                }
                item {
                    androidx.compose.material3.Card(colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.15f)), elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 6.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (image != null) {
                                Image(bitmap = image!!.asImageBitmap(), contentDescription = null)
                            } else {
                                Text("Image preview appears here", color = androidx.compose.ui.graphics.Color.White)
                            }
                        }
                    }
                }
                if (loading) {
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            CircularProgressIndicator(color = androidx.compose.ui.graphics.Color.White)
                        }
                    }
                }
                if (notes.isNotBlank()) {
                    item {
                        androidx.compose.material3.Card(colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.15f)), elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 6.dp)) {
                            Column(Modifier.padding(16.dp)) {
                                Text("Generated Notes", color = androidx.compose.ui.graphics.Color.White, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                yug.ramoliya.studygenieai.ui.components.MarkdownText(markdown = notes, contentColor = androidx.compose.ui.graphics.Color.White)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

private fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= 28) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source)
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    } catch (e: Exception) {
        null
    }
}
