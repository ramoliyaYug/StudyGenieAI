package yug.ramoliya.studygenieai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import yug.ramoliya.studygenieai.ui.AppNav
import yug.ramoliya.studygenieai.ui.theme.StudyGenieAITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudyGenieAITheme(isFullScreen = true) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNav()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    StudyGenieAITheme(isFullScreen = true) {
        Surface(modifier = Modifier.fillMaxSize()) {
            AppNav()
        }
    }
}