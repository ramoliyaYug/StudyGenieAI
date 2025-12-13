package yug.ramoliya.studygenieai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import yug.ramoliya.studygenieai.data.entity.StudyPlanEntity
import yug.ramoliya.studygenieai.ui.viewmodel.PlanViewModel

@Composable
fun PastPlansScreen(vm: PlanViewModel, onOpen: (Long) -> Unit, onBack: () -> Unit) {
    val plans by vm.plans.collectAsState()
    val gradient = Brush.verticalGradient(colors = listOf(Color(0xFF00c6ff), Color(0xFF0072ff)))

    yug.ramoliya.studygenieai.ui.components.StudyGenieScaffold(title = "Past Plans", bottomBar = {
        Surface(shadowElevation = 8.dp) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back") }
            }
        }
    }) { innerPadding ->
        Box(Modifier.fillMaxSize().background(gradient)) {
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
                items(plans, key = { it.id }) { p ->
                    PlanTile(p) { onOpen(p.id) }
                }
            }
        }
    }
}

@Composable
private fun PlanTile(p: StudyPlanEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF).copy(alpha = 0.15f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        androidx.compose.foundation.layout.Column(Modifier.padding(12.dp)) {
            Text(p.title, color = Color.White, fontSize = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            androidx.compose.material3.Divider(Modifier.padding(vertical = 6.dp), color = Color.White.copy(alpha = 0.2f))
            Text(p.content.take(120) + if (p.content.length > 120) "…" else "", color = Color.White)
        }
    }
}
