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
            MyNotesScreen(vm = notesVm, onOpenNote = { /* could navigate to details if needed */ })
        }
        composable(NavRoutes.QUESTION_BANK) {
            QuestionBankScreen(vm = questionsVm)
        }
        composable(NavRoutes.STUDY_PLAN) {
            StudyPlanScreen(vm = planVm)
        }
    }
}
