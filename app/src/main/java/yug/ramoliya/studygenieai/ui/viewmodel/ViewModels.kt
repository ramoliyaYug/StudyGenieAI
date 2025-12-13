package yug.ramoliya.studygenieai.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import yug.ramoliya.studygenieai.repo.NotesRepository
import yug.ramoliya.studygenieai.repo.PlansRepository
import yug.ramoliya.studygenieai.repo.QuestionsRepository

class ScanNotesViewModel(private val notesRepository: NotesRepository, private val questionsRepository: QuestionsRepository) : ViewModel() {
    private val _imagePreview = MutableStateFlow<Bitmap?>(null)
    val imagePreview: StateFlow<Bitmap?> = _imagePreview

    private val _generatedNotes = MutableStateFlow("")
    val generatedNotes: StateFlow<String> = _generatedNotes

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    fun setImage(bitmap: Bitmap?) {
        _imagePreview.value = bitmap
    }

    fun generateNotesFromImage() {
        val bmp = _imagePreview.value ?: return
        viewModelScope.launch {
            _loading.value = true
            try {
                _generatedNotes.value = notesRepository.generateNotesFromImage(bmp)
            } finally {
                _loading.value = false
            }
        }
    }

    fun generateNotesFromText(input: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                _generatedNotes.value = notesRepository.generateNotesFromText(input)
            } finally {
                _loading.value = false
            }
        }
    }

    fun saveNotes(title: String, onSaved: (Long) -> Unit) {
        viewModelScope.launch {
            val id = notesRepository.saveNote(title, _generatedNotes.value)
            onSaved(id)
        }
    }

    fun generateQuestionsForCurrent(noteId: Long?) {
        viewModelScope.launch {
            val content = _generatedNotes.value
            if (content.isNotBlank()) {
                questionsRepository.generateAndStoreQuestions(noteId, content)
            }
        }
    }

    class Factory(private val notesRepository: NotesRepository, private val questionsRepository: QuestionsRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ScanNotesViewModel(notesRepository, questionsRepository) as T
        }
    }
}

class NotesViewModel(private val notesRepository: NotesRepository) : ViewModel() {
    val notes = notesRepository.getNotes().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun getNote(id: Long) = notesRepository.getNote(id)

    fun deleteNote(id: Long) {
        viewModelScope.launch { notesRepository.deleteNote(id) }
    }

    class Factory(private val notesRepository: NotesRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NotesViewModel(notesRepository) as T
        }
    }
}

class QuestionsViewModel(private val questionsRepository: QuestionsRepository, private val notesRepository: NotesRepository) : ViewModel() {
    val allQuestions = questionsRepository.getAllQuestions().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun mcqs(noteId: Long) = questionsRepository.getMcqsForNote(noteId)
    fun shorts(noteId: Long) = questionsRepository.getShortForNote(noteId)

    suspend fun getNote(noteId: Long) = notesRepository.getNote(noteId)

    fun generateForNote(noteId: Long?, notes: String) {
        viewModelScope.launch { questionsRepository.generateAndStoreQuestions(noteId, notes) }
    }

    class Factory(private val questionsRepository: QuestionsRepository, private val notesRepository: NotesRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return QuestionsViewModel(questionsRepository, notesRepository) as T
        }
    }
}

class PlanViewModel(private val plansRepository: PlansRepository, private val notesRepository: NotesRepository) : ViewModel() {
    val plans = plansRepository.getPlans().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _syllabusInput = MutableStateFlow("")
    private val _examDate = MutableStateFlow<String?>(null)

    val inputState = combine(_syllabusInput, _examDate) { s, d -> s to d }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "" to null)

    fun setSyllabus(text: String) { _syllabusInput.value = text }
    fun setExamDate(text: String?) { _examDate.value = text }

    fun createPlan(title: String) {
        viewModelScope.launch {
            plansRepository.createPlan(title, _syllabusInput.value, _examDate.value)
        }
    }

    fun createWeeklyRevision(title: String, topics: String) {
        viewModelScope.launch { plansRepository.createWeeklyRevision(title, topics) }
    }

    suspend fun getPlan(id: Long) = plansRepository.getPlan(id)

    fun deletePlan(id: Long) {
        viewModelScope.launch { plansRepository.deletePlan(id) }
    }

    class Factory(private val plansRepository: PlansRepository, private val notesRepository: NotesRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PlanViewModel(plansRepository, notesRepository) as T
        }
    }
}
