package yug.ramoliya.studygenieai.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import yug.ramoliya.studygenieai.ui.viewmodel.PlanViewModel

@Composable
fun StudyPlanScreen(vm: PlanViewModel) {
    val plans by vm.plans.collectAsState()
    val (syllabus, examDate) = vm.inputState.collectAsState().value

    yug.ramoliya.studygenieai.ui.components.StudyGenieScaffold(
        title = "Study Plan",
        bottomBar = {
            androidx.compose.material3.Surface(shadowElevation = 8.dp) {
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentPadding = PaddingValues(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = syllabus,
                    onValueChange = { vm.setSyllabus(it) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Paste syllabus/topics here") },
                    minLines = 6
                )
            }
            item {
                OutlinedTextField(
                    value = examDate ?: "",
                    onValueChange = { vm.setExamDate(it.ifBlank { null }) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Exam date (optional, e.g. 2025-01-31)") }
                )
            }
            items(plans) { p ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(p.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        androidx.compose.material3.Divider(Modifier.padding(vertical = 8.dp))
                        Text(p.content)
                    }
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}
