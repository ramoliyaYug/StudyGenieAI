package yug.ramoliya.studygenieai.di

import android.app.Application
import yug.ramoliya.studygenieai.ai.GeminiService
import yug.ramoliya.studygenieai.data.db.AppDatabase
import yug.ramoliya.studygenieai.repo.NotesRepository
import yug.ramoliya.studygenieai.repo.PlansRepository
import yug.ramoliya.studygenieai.repo.QuestionsRepository

class AppContainer(app: Application) {
    private val db = AppDatabase.get(app)
    val gemini = GeminiService(app)

    val notesRepository = NotesRepository(db.noteDao(), gemini)
    val questionsRepository = QuestionsRepository(db.questionDao(), gemini)
    val plansRepository = PlansRepository(db.studyPlanDao(), gemini)
}
