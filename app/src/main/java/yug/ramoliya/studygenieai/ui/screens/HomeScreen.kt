package yug.ramoliya.studygenieai.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import yug.ramoliya.studygenieai.R

@Composable
fun HomeScreen(
    onScanNotes: () -> Unit,
    onAddSyllabus: () -> Unit,
    onMyNotes: () -> Unit,
    onStudyPlan: () -> Unit,
    onQuestionBank: () -> Unit,
) {
    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF1E88E5), Color(0xFF42A5F5), Color(0xFF90CAF9))
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_studygenie_logo),
            contentDescription = "App Logo"
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "StudyGenie AI",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 36.sp
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Master more. Type less. Let AI prep your exams.",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge.copy(color = Color.White)
        )
        Spacer(modifier = Modifier.height(24.dp))
        HomeButton(text = "Scan Notes", onClick = onScanNotes)
//        HomeButton(text = "Add Syllabus", onClick = onAddSyllabus)
        HomeButton(text = "My Notes", onClick = onMyNotes)
        HomeButton(text = "Study Plan", onClick = onStudyPlan)
        HomeButton(text = "Question Bank", onClick = onQuestionBank)
    }
}

@Composable
private fun HomeButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D47A1))
    ) {
        Text(text = text, color = Color.White, fontSize = 18.sp, textAlign = TextAlign.Center)
    }
}
