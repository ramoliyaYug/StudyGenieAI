package yug.ramoliya.studygenieai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import yug.ramoliya.studygenieai.ui.viewmodel.PlanViewModel

@Composable
fun StudyPlanScreen(vm: PlanViewModel, onViewPast: () -> Unit, onOpenPlan: (Long) -> Unit) {
    val (syllabus, examDate) = vm.inputState.collectAsState().value

    val gradient = Brush.verticalGradient(colors = listOf(Color(0xFF0f2027), Color(0xFF203a43), Color(0xFF2c5364)))

    yug.ramoliya.studygenieai.ui.components.StudyGenieScaffold(
        title = "Study Plan",
        actions = {
            IconButton(onClick = onViewPast) {
                Icon(imageVector = Icons.Filled.History, contentDescription = "Past Plans")
            }
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { vm.createPlan(title = "Study Plan") },
                        enabled = syllabus.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) { Text("Generate Plan") }
                    Button(
                        onClick = { vm.createWeeklyRevision(title = "Weekly Revision", topics = syllabus) },
                        enabled = syllabus.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) { Text("Weekly Revision") }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Create a focused study plan",
                        style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )
                }
                item {
                    OutlinedTextField(
                        value = syllabus,
                        onValueChange = { vm.setSyllabus(it) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Paste syllabus/topics here") },
                        minLines = 6,
                        leadingIcon = { Icon(imageVector = Icons.Filled.Notes, contentDescription = null) }
                    )
                }
                item {
                    OutlinedTextField(
                        value = examDate ?: "",
                        onValueChange = { vm.setExamDate(it.ifBlank { null }) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Exam date (optional, e.g. 2025-01-31)") },
                        leadingIcon = { Icon(imageVector = Icons.Filled.CalendarMonth, contentDescription = null) }
                    )
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}
