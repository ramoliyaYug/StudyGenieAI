package yug.ramoliya.studygenieai.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiService(context: Context) {

    private val model: GenerativeModel = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel("gemini-2.5-flash")

    suspend fun generateText(prompt: String): String = withContext(Dispatchers.IO) {
        val response = model.generateContent(prompt)
        response.text ?: ""
    }

    suspend fun analyzeImage(bitmap: Bitmap, instruction: String): String = withContext(Dispatchers.IO) {
        val prompt = content {
            image(bitmap)
            text(instruction)
        }
        val response = model.generateContent(prompt)
        response.text ?: ""
    }

    // Prompt templates
    fun buildOcrSummaryPrompt(): String =
        """
        You are an OCR and study-notes assistant. Extract the text accurately from the provided image and then output structured study notes with the following sections:
        # Title
        # Headings
        - Bullet points
        # Key Definitions
        - Term: Short explanation
        Output must be clean, compact, and suitable for revision. No preface.
        """.trimIndent()

    fun buildTextSummarizationPrompt(input: String): String =
        """
        Summarize the following notes into exam-focused revision notes. Use:
        - Short bullet points
        - Key terms with 1-line explanations
        - Keep only what is important for exams
        Text:
        $input
        Output only the summary, no extra commentary.
        """.trimIndent()

    fun buildQuestionGenerationPrompt(notes: String): String =
        """
        Generate practice questions from the notes below.
        Output two sections in clear, structured text:
        ## MCQs
        For each MCQ: provide the question, exactly 4 options labeled A-D, then the correct answer letter, and a 1-2 line explanation.
        ## Short Answers
        Provide concise questions with a 1-2 line ideal answer.
        Notes:
        $notes
        Format exactly like:
        ## MCQs
        1) Question text
           A) Option 1
           B) Option 2
           C) Option 3
           D) Option 4
           Answer: B
           Explanation: ...
        ## Short Answers
        1) Question text
           Answer: ...
        """.trimIndent()

    fun buildStudyPlanPrompt(syllabus: String, examDate: String?): String {
        val dateLine = examDate?.let { "Exam Date: $it" } ?: ""
        return """
            You are a study planner. Create a topic-wise plan with daily/weekly breakdown and suggested revision days. Keep it practical and compact.
            $dateLine
            Syllabus:
            $syllabus
            Output format:
            # Plan Title
            ## Week 1
            - Day 1: Topics ...
            - Day 2: Topics ...
            ...
            ## Week 2
            ...
            ## Revisions
            - Suggested revision checkpoints
        """.trimIndent()
    }

    fun buildWeeklyRevisionPrompt(existingTopics: String): String =
        """
        Create a week-wise revision checklist based on the following topics and study plans. Keep it simple and actionable:
        $existingTopics
        Output format:
        ## Week 1
        - Day 1: ...
        - Day 2: ...
        ## Week 2
        - Day 1: ...
        """.trimIndent()
}
