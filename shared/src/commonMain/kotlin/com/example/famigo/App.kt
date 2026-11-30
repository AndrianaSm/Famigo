package com.example.famigo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.famigo.model.AppState
import com.example.famigo.model.Screen
import com.example.famigo.ui.components.LocalResearcherMenu
import com.example.famigo.ui.screens.ChildHomeScreen
import com.example.famigo.ui.screens.CreateFamilyScreen
import com.example.famigo.ui.screens.ExtraTaskScreen
import com.example.famigo.ui.screens.FinalQuestionsScreen
import com.example.famigo.ui.screens.FreeTimeBanner
import com.example.famigo.ui.screens.HandToChildScreen
import com.example.famigo.ui.screens.JoinFamilyScreen
import com.example.famigo.ui.screens.MeetingScreen
import com.example.famigo.ui.screens.MyDayScreen
import com.example.famigo.ui.screens.NewTasksScreen
import com.example.famigo.ui.screens.ParentHomeScreen
import com.example.famigo.ui.screens.ParentReviewScreen
import com.example.famigo.ui.screens.PlannerScreen
import com.example.famigo.ui.screens.ProgressScreen
import com.example.famigo.ui.screens.RatingsScreen
import com.example.famigo.ui.screens.ResearcherLogScreen
import com.example.famigo.ui.screens.ResearcherMenu
import com.example.famigo.ui.screens.ResearcherNotesScreen
import com.example.famigo.ui.screens.ResearcherSetupScreen
import com.example.famigo.ui.screens.RoleScreen
import com.example.famigo.ui.screens.TaskDetailsScreen
import com.example.famigo.ui.screens.TaskDoneScreen
import com.example.famigo.ui.screens.WeekDoneScreen
import com.example.famigo.ui.screens.WelcomeScreen
import com.example.famigo.ui.theme.FamigoColors
import com.example.famigo.ui.theme.FamigoTheme

@Composable
@Preview
fun App(app: AppState = remember { AppState() }) {
    FamigoTheme {
        var menu by remember { mutableStateOf(false) }
        CompositionLocalProvider(LocalResearcherMenu provides (if (app.experiment != null) ({ menu = true }) else null)) {
            Column(Modifier.fillMaxSize().background(FamigoColors.Background)) {
                if (app.freeTime) Box(Modifier.statusBarsPadding()) { FreeTimeBanner(app) }
                // Keyed by screen so every screen starts at the top with fresh scroll state.
                // The banner already sits below the status bar, so screens under it must not pad again.
                val insets = if (app.freeTime) Modifier.consumeWindowInsets(WindowInsets.statusBars) else Modifier
                Box(Modifier.weight(1f).then(insets)) { key(app.screen, app.backStack.size) { ScreenContent(app) } }
            }
            if (menu) ResearcherMenu(app) { menu = false }
        }
    }
}

@Composable
private fun ScreenContent(app: AppState) {
    when (val s = app.screen) {
        Screen.Welcome -> WelcomeScreen(app)
        Screen.Role -> RoleScreen(app)
        Screen.CreateFamily -> CreateFamilyScreen(app)
        Screen.JoinFamily -> JoinFamilyScreen(app)
        Screen.ParentHome -> ParentHomeScreen(app)
        Screen.ParentReview -> ParentReviewScreen(app)
        is Screen.Meeting -> MeetingScreen(app, s.step)
        Screen.ChildHome -> ChildHomeScreen(app)
        Screen.MyDay -> MyDayScreen(app)
        is Screen.TaskDetails -> TaskDetailsScreen(app, s.taskId)
        is Screen.TaskDone -> TaskDoneScreen(app, s.taskId)
        Screen.Progress -> ProgressScreen(app)
        Screen.Planner -> PlannerScreen(app)
        Screen.ResearcherSetup -> ResearcherSetupScreen(app)
        Screen.ResearcherLog -> ResearcherLogScreen(app)
        Screen.HandToChild -> HandToChildScreen(app)
        Screen.NewTasks -> NewTasksScreen(app)
        Screen.WeekDone -> WeekDoneScreen(app)
        Screen.FreeTime -> WeekDoneScreen(app)
        Screen.Ratings -> RatingsScreen(app)
        Screen.ExtraTask -> ExtraTaskScreen(app)
        Screen.ResearcherNotes -> ResearcherNotesScreen(app)
        Screen.FinalQuestions -> FinalQuestionsScreen(app)
    }
}
