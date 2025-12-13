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
import yug.ramoliya.studygenieai.data.entity.StudyPlanEntity
import yug.ramoliya.studygenieai.ui.viewmodel.PlanViewModel

@Composable
fun PlanDetailScreen(planId: Long, vm: PlanViewModel, onBack: () -> Unit) {
    val plan by produceState<StudyPlanEntity?>(initialValue = null, key1 = planId) {
        value = vm.getPlan(planId)
    }

    val gradient = Brush.verticalGradient(colors = listOf(Color(0xFF11998E), Color(0xFF38EF7D)))

    yug.ramoliya.studygenieai.ui.components.StudyGenieScaffold(
        title = plan?.title ?: "Plan",
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Back") }
                    Button(onClick = { plan?.let { vm.deletePlan(it.id); onBack() } }, modifier = Modifier.weight(1f)) { Text("Delete") }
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
                val p = plan
                if (p != null) {
                    Text(p.title, style = MaterialTheme.typography.headlineSmall.copy(color = Color.White, fontWeight = FontWeight.Bold))
                    androidx.compose.material3.Divider(Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = 0.25f))
                    yug.ramoliya.studygenieai.ui.components.MarkdownText(markdown = p.content, contentColor = Color.White)
                } else {
                    Text("Loading...", color = Color.White)
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(bottom = 100.dp))
            }
        }
    }
}
