package yug.ramoliya.studygenieai.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import yug.ramoliya.studygenieai.data.entity.QuestionEntity
import yug.ramoliya.studygenieai.ui.viewmodel.QuestionsViewModel

@Composable
fun QuestionBankScreen(vm: QuestionsViewModel) {
    val list by vm.allQuestions.collectAsState()

    yug.ramoliya.studygenieai.ui.components.StudyGenieScaffold(title = "Question Bank") { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            items(list) { q ->
                QuestionCard(q)
            }
        }
    }
}

@Composable
private fun QuestionCard(q: QuestionEntity) {
    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text("${q.type}", style = MaterialTheme.typography.labelLarge)
            Text(q.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (q.type == "MCQ" && !q.options.isNullOrBlank()) {
                Divider(Modifier.padding(vertical = 6.dp))
                val opts = q.options.split("|")
                opts.forEachIndexed { idx, s ->
                    val label = listOf("A", "B", "C", "D").getOrNull(idx) ?: ""
                    Text("$label) $s")
                }
            }
            Divider(Modifier.padding(vertical = 6.dp))
            Text("Answer: ${q.answer}")
            if (!q.explanation.isNullOrBlank()) Text("Explanation: ${q.explanation}")
        }
    }
}
