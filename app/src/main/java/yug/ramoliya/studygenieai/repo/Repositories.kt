package yug.ramoliya.studygenieai.repo

import android.graphics.Bitmap
import kotlinx.coroutines.flow.Flow
import yug.ramoliya.studygenieai.ai.GeminiService
import yug.ramoliya.studygenieai.data.dao.NoteDao
import yug.ramoliya.studygenieai.data.dao.QuestionDao
import yug.ramoliya.studygenieai.data.dao.StudyPlanDao
import yug.ramoliya.studygenieai.data.entity.NoteEntity
import yug.ramoliya.studygenieai.data.entity.QuestionEntity
import yug.ramoliya.studygenieai.data.entity.StudyPlanEntity

class NotesRepository(private val noteDao: NoteDao, private val gemini: GeminiService) {
    fun getNotes(): Flow<List<NoteEntity>> = noteDao.getAll()

    suspend fun getNote(id: Long) = noteDao.getById(id)

    suspend fun saveNote(title: String, content: String): Long =
        noteDao.insert(NoteEntity(title = title.ifBlank { "Untitled" }, content = content))

    suspend fun deleteNote(id: Long) {
        val n = noteDao.getById(id) ?: return
        noteDao.delete(n)
    }

    suspend fun generateNotesFromText(input: String): String {
        val prompt = gemini.buildTextSummarizationPrompt(input)
        return gemini.generateText(prompt)
    }

    suspend fun generateNotesFromImage(bitmap: Bitmap): String {
        val instruction = gemini.buildOcrSummaryPrompt()
        return gemini.analyzeImage(bitmap, instruction)
    }
}

class QuestionsRepository(private val questionDao: QuestionDao, private val gemini: GeminiService) {
    fun getAllQuestions(): Flow<List<QuestionEntity>> = questionDao.getAll()

    fun getMcqsForNote(noteId: Long): Flow<List<QuestionEntity>> = questionDao.getByNoteAndType(noteId, "MCQ")
    fun getShortForNote(noteId: Long): Flow<List<QuestionEntity>> = questionDao.getByNoteAndType(noteId, "SHORT")

    suspend fun generateAndStoreQuestions(noteId: Long?, notes: String) {
        val prompt = gemini.buildQuestionGenerationPrompt(notes)
        val output = gemini.generateText(prompt)
        parseAndStoreQuestions(noteId, output)
    }

    private suspend fun parseAndStoreQuestions(noteId: Long?, text: String) {
        var section = ""
        var currentQ = StringBuilder()
        var currentOptions = mutableListOf<String>()
        var answer: String? = null
        var explanation: String? = null
        suspend fun flushMcq() {
            if (currentQ.isNotEmpty() && currentOptions.size == 4 && answer != null) {
                val optionsStr = currentOptions.joinToString("|")
                questionDao.insert(
                    QuestionEntity(
                        noteId = noteId,
                        type = "MCQ",
                        question = currentQ.toString().trim(),
                        options = optionsStr,
                        answer = answer!!,
                        explanation = explanation
                    )
                )
            }
            currentQ = StringBuilder()
            currentOptions = mutableListOf()
            answer = null
            explanation = null
        }
        suspend fun flushShort() {
            if (currentQ.isNotEmpty() && answer != null) {
                questionDao.insert(
                    QuestionEntity(
                        noteId = noteId,
                        type = "SHORT",
                        question = currentQ.toString().trim(),
                        options = null,
                        answer = answer!!,
                        explanation = explanation
                    )
                )
            }
            currentQ = StringBuilder()
            answer = null
            explanation = null
        }
        for (raw in text.lines()) {
            val line = raw.trim()
            when {
                line.startsWith("## ") -> {
                    // switch section
                    if (section == "MCQs") flushMcq() else if (section == "Short") flushShort()
                    section = if (line.contains("MCQ", ignoreCase = true)) "MCQs" else "Short"
                }
                section == "MCQs" && line.matches(Regex("[0-9]+\\) .+")) -> {
                    flushMcq()
                    currentQ.append(line.substringAfter(") "))
                }
                section == "MCQs" && line.matches(Regex("[ABCD]\\) .+")) -> {
                    currentOptions.add(line.substring(3).trim())
                }
                section == "MCQs" && line.startsWith("Answer:") -> {
                    answer = line.substringAfter(":").trim()
                }
                section == "MCQs" && line.startsWith("Explanation:") -> {
                    explanation = line.substringAfter(":").trim()
                }
                section == "Short" && line.matches(Regex("[0-9]+\\) .+")) -> {
                    flushShort()
                    currentQ.append(line.substringAfter(") "))
                }
                section == "Short" && line.startsWith("Answer:") -> {
                    answer = line.substringAfter(":").trim()
                }
            }
        }
        if (section == "MCQs") flushMcq() else flushShort()
    }
}

class PlansRepository(private val planDao: StudyPlanDao, private val gemini: GeminiService) {
    fun getPlans(): Flow<List<StudyPlanEntity>> = planDao.getAll()

    suspend fun getPlan(id: Long) = planDao.getById(id)

    suspend fun deletePlan(id: Long) {
        val p = planDao.getById(id) ?: return
        planDao.delete(p)
    }

    suspend fun createPlan(title: String, syllabus: String, examDate: String?): Long {
        val prompt = gemini.buildStudyPlanPrompt(syllabus, examDate)
        val content = gemini.generateText(prompt)
        return planDao.insert(StudyPlanEntity(title = title.ifBlank { "Study Plan" }, content = content))
    }

    suspend fun createWeeklyRevision(title: String, topics: String): Long {
        val prompt = gemini.buildWeeklyRevisionPrompt(topics)
        val content = gemini.generateText(prompt)
        return planDao.insert(StudyPlanEntity(title = title.ifBlank { "Weekly Revision" }, content = content))
    }
}
