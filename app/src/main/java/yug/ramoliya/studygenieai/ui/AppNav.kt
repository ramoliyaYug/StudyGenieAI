package yug.ramoliya.studygenieai.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import yug.ramoliya.studygenieai.StudyGenieApplication
import yug.ramoliya.studygenieai.navigation.NavRoutes
import yug.ramoliya.studygenieai.ui.screens.HomeScreen
import yug.ramoliya.studygenieai.ui.screens.MyNotesScreen
import yug.ramoliya.studygenieai.ui.screens.QuestionBankScreen
import yug.ramoliya.studygenieai.ui.screens.ScanNotesScreen
import yug.ramoliya.studygenieai.ui.screens.StudyPlanScreen
import yug.ramoliya.studygenieai.ui.screens.NoteDetailScreen
import yug.ramoliya.studygenieai.ui.screens.QuestionsByNoteScreen
import yug.ramoliya.studygenieai.ui.screens.QuestionDetailScreen
import yug.ramoliya.studygenieai.ui.screens.PastPlansScreen
import yug.ramoliya.studygenieai.ui.screens.PlanDetailScreen
import yug.ramoliya.studygenieai.ui.viewmodel.NotesViewModel
import yug.ramoliya.studygenieai.ui.viewmodel.PlanViewModel
import yug.ramoliya.studygenieai.ui.viewmodel.QuestionsViewModel
import yug.ramoliya.studygenieai.ui.viewmodel.ScanNotesViewModel

@Composable
fun AppNav() {
    val navController: NavHostController = rememberNavController()
    val app = LocalContext.current.applicationContext as StudyGenieApplication

    val notesVm: NotesViewModel = viewModel(factory = NotesViewModel.Factory(app.container.notesRepository))
    val questionsVm: QuestionsViewModel = viewModel(factory = QuestionsViewModel.Factory(app.container.questionsRepository, app.container.notesRepository))
    val planVm: PlanViewModel = viewModel(factory = PlanViewModel.Factory(app.container.plansRepository, app.container.notesRepository))
    val scanVm: ScanNotesViewModel = viewModel(factory = ScanNotesViewModel.Factory(app.container.notesRepository, app.container.questionsRepository))

    NavHost(navController = navController, startDestination = NavRoutes.HOME) {
        composable(NavRoutes.HOME) {
            HomeScreen(
                onScanNotes = { navController.navigate(NavRoutes.SCAN) },
                onAddSyllabus = { navController.navigate(NavRoutes.STUDY_PLAN) },
                onMyNotes = { navController.navigate(NavRoutes.MY_NOTES) },
                onStudyPlan = { navController.navigate(NavRoutes.STUDY_PLAN) },
                onQuestionBank = { navController.navigate(NavRoutes.QUESTION_BANK) }
            )
        }
        composable(NavRoutes.SCAN) {
            ScanNotesScreen(vm = scanVm, onNotesReady = { navController.navigate(NavRoutes.MY_NOTES) })
        }
        composable(NavRoutes.MY_NOTES) {
            MyNotesScreen(vm = notesVm, onOpenNote = { note ->
                navController.navigate("note_detail/${note.id}")
            })
        }
        composable(NavRoutes.QUESTION_BANK) {
            QuestionBankScreen(questionsVm = questionsVm, notesVm = notesVm, onOpenNote = { noteId ->
                navController.navigate("questions_by_note/$noteId")
            })
        }
        composable(NavRoutes.STUDY_PLAN) {
            StudyPlanScreen(vm = planVm, onViewPast = { navController.navigate(NavRoutes.PAST_PLANS) }, onOpenPlan = { planId ->
                navController.navigate("plan_detail/$planId")
            })
        }
        composable("note_detail/{noteId}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("noteId")?.toLongOrNull() ?: return@composable
            NoteDetailScreen(noteId = id, notesVm = notesVm, onBack = { navController.popBackStack() }, onGenerateQuestions = { note ->
                questionsVm.generateForNote(note.id, note.content)
                navController.navigate("questions_by_note/${note.id}")
            })
        }
        composable("questions_by_note/{noteId}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("noteId")?.toLongOrNull() ?: return@composable
            QuestionsByNoteScreen(noteId = id, questionsVm = questionsVm, notesVm = notesVm, onOpenQuestion = { index ->
                navController.navigate("question_detail/$id/$index")
            }, onBack = { navController.popBackStack() })
        }
        composable("question_detail/{noteId}/{index}") { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")?.toLongOrNull() ?: return@composable
            val index = backStackEntry.arguments?.getString("index")?.toIntOrNull() ?: 0
            QuestionDetailScreen(noteId = noteId, startIndex = index, questionsVm = questionsVm, onBack = { navController.popBackStack() }, onJumpTo = { newIndex ->
                navController.popBackStack()
                navController.navigate("question_detail/$noteId/$newIndex")
            })
        }
        composable(NavRoutes.PAST_PLANS) {
            PastPlansScreen(vm = planVm, onOpen = { planId -> navController.navigate("plan_detail/$planId") }, onBack = { navController.popBackStack() })
        }
        composable("plan_detail/{planId}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("planId")?.toLongOrNull() ?: return@composable
            PlanDetailScreen(planId = id, vm = planVm, onBack = { navController.popBackStack() })
        }
    }
}
