package com.example.famigo.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.famigo.platform.Storage

enum class Perspective { Parent, Child }
enum class Approach { Points, NoPoints }
enum class TaskStatus { Pending, Done, Later }
enum class MeetingStep { Intro, Discuss, Approach, Points, Goal, Confirm }

sealed interface Screen {
    data object Welcome : Screen
    data object Role : Screen
    data object CreateFamily : Screen
    data object JoinFamily : Screen
    data object ParentHome : Screen
    data object ParentReview : Screen
    data class Meeting(val step: MeetingStep) : Screen
    data object ChildHome : Screen
    data object MyDay : Screen
    data class TaskDetails(val taskId: String) : Screen
    data class TaskDone(val taskId: String) : Screen
    data object Progress : Screen
    data object Planner : Screen

    // Experiment mode
    data object ResearcherSetup : Screen
    data object ResearcherLog : Screen
    data object HandToChild : Screen
    data object NewTasks : Screen
    data object WeekDone : Screen
    data object FreeTime : Screen
    data object Ratings : Screen
    data object ExtraTask : Screen
    data object ResearcherNotes : Screen
    data object FinalQuestions : Screen
}

/** All UI state for the prototype. Plain Compose state, no persistence except the experiment log. */
class AppState {
    // ---------- navigation ----------
    val backStack = mutableStateListOf<Screen>(Screen.Welcome)
    val screen: Screen get() = backStack.last()

    fun go(s: Screen) {
        experiment?.onNavigate(s)
        backStack.add(s)
    }

    /** Replace the whole stack (used for tab switches and flow resets). */
    fun reset(s: Screen) {
        experiment?.onNavigate(s)
        backStack.clear(); backStack.add(s)
    }

    /** Returns false when there is nothing to go back to (the activity may then close). */
    fun back(): Boolean {
        if (backStack.size <= 1) return false
        backStack.removeAt(backStack.lastIndex)
        experiment?.onNavigate(screen)
        return true
    }

    // ---------- family / plan ----------
    var perspective by mutableStateOf(Perspective.Child)
    var familyName by mutableStateOf("Our Famigo Family")
    var childName by mutableStateOf("Nefeli")
    var approach by mutableStateOf(Approach.NoPoints)
    val selectedTopics = mutableStateListOf("household", "routines", "school", "pets")
    val topicPoints = mutableStateMapOf<String, Int>().apply { Topics.forEach { put(it.id, it.points) } }
    var activity by mutableStateOf<Activity?>(Activities[0])
    var stars by mutableStateOf(12)
    val starGoal = 20

    /** Tasks the child sees this week and their day-by-day schedule. */
    var tasks by mutableStateOf(DemoPlan.all)
    var schedule by mutableStateOf(DemoPlan.childSchedule)
    var today by mutableStateOf(1) // Tuesday in the Figma demo
    val status = mutableStateMapOf<Pair<Int, String>, TaskStatus>()

    fun task(id: String): TaskDef = tasks.first { it.id == id }
    fun todays(): List<String> = schedule.getOrElse(today) { emptyList() }
    fun statusOf(day: Int, id: String) = status[day to id] ?: TaskStatus.Pending
    fun doneToday() = todays().count { statusOf(today, it) == TaskStatus.Done }
    val weekTotal get() = schedule.sumOf { it.size }
    fun doneInWeek() = schedule.withIndex().sumOf { (d, ids) -> ids.count { statusOf(d, it) == TaskStatus.Done } }

    fun setStatus(id: String, s: TaskStatus) {
        val before = statusOf(today, id)
        status[today to id] = s
        if (s == TaskStatus.Done && before != TaskStatus.Done && approach == Approach.Points) stars = (stars + task(id).points).coerceAtMost(starGoal)
        experiment?.onStatus(today, id, s)
    }

    /** Reset the demo plan to the Figma state (Tuesday, Monday + Tuesday's school routine done). */
    fun loadDemo() {
        tasks = DemoPlan.all
        schedule = DemoPlan.childSchedule
        today = 1
        status.clear()
        status[0 to "school"] = TaskStatus.Done
        status[1 to "school"] = TaskStatus.Done
        stars = 12
        childName = "Nefeli"
        activity = Activities[0]
        selectedTopics.clear()
        selectedTopics.addAll(listOf("household", "routines", "school", "pets"))
    }

    init { loadDemo() }

    // ---------- experiment ----------
    var experiment by mutableStateOf<ExperimentSession?>(null)
    val log = ExperimentLog(Storage)

    fun startExperiment(session: ExperimentSession) {
        experiment = session
        startCondition()
    }

    /** Prepare the plan for the current condition and hand the phone to the right person. */
    fun startCondition() {
        val s = experiment ?: return
        val c = s.current
        approach = Approach.NoPoints
        childName = s.displayName.ifBlank { "there" }
        status.clear()
        today = 0
        tasks = ExperimentTasks.tasks(c.set)
        c.record.startMeeting()
        if (c.condition == Condition.A) {
            selectedTopics.clear()
            activity = null
            perspective = Perspective.Parent
            reset(Screen.Meeting(MeetingStep.Intro))
        } else {
            // Condition B: the first four tasks of the set are simply assigned.
            val ids = tasks.take(4).map { it.id }
            c.record.chosen = ids
            schedule = ExperimentTasks.schedule(ids)
            activity = null
            perspective = Perspective.Child
            reset(Screen.HandToChild)
        }
    }

    /** Called when the meeting (condition A) is confirmed. */
    fun finishMeeting() {
        val s = experiment ?: return
        val ids = selectedTopics.toList()
        s.current.record.chosen = ids
        schedule = ExperimentTasks.schedule(ids)
        perspective = Perspective.Child
        reset(Screen.HandToChild)
    }

    /** After the hand-over: B first sees the "new tasks" notice; the timed week starts on the dashboard. */
    fun beginChildWeek() {
        val s = experiment ?: return
        if (s.current.condition == Condition.B) reset(Screen.NewTasks) else startWeek()
    }

    fun startWeek() {
        reset(Screen.ChildHome) // landing on the dashboard is not counted as a step
        experiment?.current?.record?.startWeek()
    }

    fun nextDay() {
        experiment?.current?.record?.endDay(today)
        if (today < 4) {
            today += 1
            reset(Screen.MyDay)
        } else {
            experiment?.current?.record?.endWeek()
            reset(Screen.WeekDone)
        }
    }

    // ---------- free exploration (2 minutes) ----------
    var freeTime by mutableStateOf(false)
        private set

    fun startFreeTime() {
        experiment?.current?.record?.startFree()
        freeTime = true
        reset(Screen.ChildHome)
    }

    fun endFreeTime() {
        if (!freeTime) return
        experiment?.current?.record?.endFree()
        freeTime = false
        reset(Screen.Ratings)
    }

    fun finishCondition() {
        val s = experiment ?: return
        log.save(s.current.record)
        if (s.index == 0) {
            s.index = 1
            startCondition()
        } else {
            reset(Screen.FinalQuestions)
        }
    }

    fun finishSession(final: FinalAnswers) {
        val s = experiment ?: return
        log.saveFinal(s.participant, s.order, final)
        experiment = null
        loadDemo()
        perspective = Perspective.Child
        reset(Screen.ResearcherLog)
    }

    fun abortExperiment() {
        freeTime = false
        experiment = null
        loadDemo()
        reset(Screen.ResearcherSetup)
    }
}
