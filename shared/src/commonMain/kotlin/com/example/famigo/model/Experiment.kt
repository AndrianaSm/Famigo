package com.example.famigo.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.famigo.platform.KeyValueStore
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.TimeSource

/** A = Family Meeting + Famigo, B = simple assignment. */
enum class Condition(val label: String) { A("Meeting"), B("Assigned") }
enum class Order(val label: String, val first: Condition) { AB("A → B", Condition.A), BA("B → A", Condition.B) }

class ConditionPlan(val condition: Condition, val set: TaskSet, val position: Int, val participant: String, val order: Order) {
    val record = ConditionRecord(participant, order, condition, set, position)
}

class ExperimentSession(
    val participant: String,
    val displayName: String,
    val order: Order,
    firstSet: TaskSet,
) {
    val plans = run {
        val second = if (order.first == Condition.A) Condition.B else Condition.A
        val otherSet = if (firstSet == TaskSet.Set1) TaskSet.Set2 else TaskSet.Set1
        listOf(
            ConditionPlan(order.first, firstSet, 1, participant, order),
            ConditionPlan(second, otherSet, 2, participant, order),
        )
    }
    var index by mutableStateOf(0)
    val current get() = plans[index]

    fun onNavigate(s: Screen) = current.record.onNavigate(s)
    fun onStatus(day: Int, id: String, st: TaskStatus) = current.record.onStatus(day, id, st)
}

/** Everything measured in one condition. Timing uses a monotonic clock. */
class ConditionRecord(
    val participant: String,
    val order: Order,
    val condition: Condition,
    val set: TaskSet,
    val position: Int,
) {
    var startedAt: String = ""
        private set

    var chosen: List<String> = emptyList()
    var suggestions = 0            // custom tasks the child suggested in the meeting (A only)
    var planningSeconds = 0.0      // meeting (A) or assignment hand-over (B)
    var secondsToMyDay: Double? = null
    var stepsToMyDay = 0           // screen changes before first reaching My Day
    var wrongTurns = 0             // of those, screens that were not Home / My Day
    var hintsOpened = 0
    var laterThenDone = 0
    val finalStatus = mutableMapOf<Pair<Int, String>, TaskStatus>()
    var freeSeconds = 0.0
    val freeScreens = mutableListOf<String>()
    var ratings = IntArray(5)
    var extraTask: Boolean? = null
    var recall = 0
    var helpRequests = 0
    var notes = ""

    private var planStart: TimeSource.Monotonic.ValueTimeMark? = null
    private var weekStart: TimeSource.Monotonic.ValueTimeMark? = null
    private var freeStart: TimeSource.Monotonic.ValueTimeMark? = null
    var inWeek = false
        private set
    var inFreeTime = false
        private set

    /** Called when this condition begins (meeting for A, hand-over for B). */
    @OptIn(ExperimentalTime::class)
    fun startMeeting() {
        startedAt = Clock.System.now().toString()
        planStart = TimeSource.Monotonic.markNow()
    }

    fun startWeek() {
        planningSeconds = planStart?.elapsedNow()?.inWholeMilliseconds?.div(1000.0) ?: 0.0
        weekStart = TimeSource.Monotonic.markNow()
        inWeek = true
    }

    fun onNavigate(s: Screen) {
        if (s is Screen.TaskDetails && (inWeek || inFreeTime)) hintsOpened++
        if (inFreeTime) freeScreens += s.name()
        if (!inWeek || secondsToMyDay != null) return
        if (s == Screen.MyDay) {
            secondsToMyDay = weekStart?.elapsedNow()?.inWholeMilliseconds?.div(1000.0)
        } else if (s != Screen.NewTasks) {
            stepsToMyDay++
            if (s != Screen.ChildHome) wrongTurns++
        }
    }

    fun onStatus(day: Int, id: String, st: TaskStatus) {
        if (!inWeek) return // changes during free exploration are not part of the week
        val before = finalStatus[day to id]
        if (before == TaskStatus.Later && st == TaskStatus.Done) laterThenDone++
        finalStatus[day to id] = st
    }

    fun endDay(@Suppress("UNUSED_PARAMETER") day: Int) {}

    fun endWeek() { inWeek = false }

    fun startFree() { freeStart = TimeSource.Monotonic.markNow(); inFreeTime = true }
    fun endFree() {
        if (!inFreeTime) return
        freeSeconds = freeStart?.elapsedNow()?.inWholeMilliseconds?.div(1000.0) ?: 0.0
        inFreeTime = false
    }

    val done get() = finalStatus.values.count { it == TaskStatus.Done }
    val later get() = finalStatus.values.count { it == TaskStatus.Later }

    fun csvRow(): List<String> = listOf(
        participant, order.name, position.toString(), condition.name, set.name, startedAt,
        chosen.joinToString("|"), suggestions.toString(), fmt(planningSeconds),
        secondsToMyDay?.let(::fmt) ?: "", stepsToMyDay.toString(), wrongTurns.toString(),
        done.toString(), later.toString(), (8 - done - later).toString(), laterThenDone.toString(), hintsOpened.toString(),
        fmt(freeSeconds), freeScreens.distinct().size.toString(), freeScreens.joinToString(">"),
        ratings[0].toString(), ratings[1].toString(), ratings[2].toString(), ratings[3].toString(), ratings[4].toString(),
        when (extraTask) { true -> "yes"; false -> "no"; null -> "" },
        recall.toString(), helpRequests.toString(), notes,
    )

    companion object {
        val header = listOf(
            "participant", "order", "position", "condition", "task_set", "started_at",
            "tasks", "child_suggestions", "planning_s",
            "time_to_my_day_s", "steps_to_my_day", "wrong_turns",
            "done_of_8", "later", "untouched", "later_then_done", "hints_opened",
            "free_time_s", "free_screens_count", "free_screens",
            "r_enjoyed", "r_opinion_counted", "r_own_tasks", "r_want_to_do", "r_app_easy",
            "extra_task", "recall_0_4", "help_requests", "notes",
        )
    }
}

class FinalAnswers(
    val preferred: String,
    val moreMotivated: String,
    val why: String,
    val moreFun: String,
)

/** Saved rows survive app restarts (SharedPreferences / NSUserDefaults). */
class ExperimentLog(private val store: KeyValueStore) {
    var conditionRows by mutableStateOf(store.get(KEY_ROWS)?.lines()?.filter { it.isNotBlank() } ?: emptyList())
        private set
    var finalRows by mutableStateOf(store.get(KEY_FINAL)?.lines()?.filter { it.isNotBlank() } ?: emptyList())
        private set

    fun save(r: ConditionRecord) {
        conditionRows = conditionRows + csvLine(r.csvRow())
        store.put(KEY_ROWS, conditionRows.joinToString("\n"))
    }

    fun saveFinal(participant: String, order: Order, a: FinalAnswers) {
        finalRows = finalRows + csvLine(listOf(participant, order.name, a.preferred, a.moreMotivated, a.why, a.moreFun))
        store.put(KEY_FINAL, finalRows.joinToString("\n"))
    }

    fun clear() {
        conditionRows = emptyList(); finalRows = emptyList()
        store.put(KEY_ROWS, ""); store.put(KEY_FINAL, "")
    }

    fun exportCsv(): String = buildString {
        appendLine("# Famigo experiment · one row per child per condition")
        appendLine(csvLine(ConditionRecord.header))
        conditionRows.forEach { appendLine(it) }
        appendLine()
        appendLine("# Final questions · one row per child (first/second = order of conditions)")
        appendLine(csvLine(listOf("participant", "order", "preferred", "more_motivated", "why", "more_fun")))
        finalRows.forEach { appendLine(it) }
    }

    private companion object {
        const val KEY_ROWS = "famigo_condition_rows"
        const val KEY_FINAL = "famigo_final_rows"
    }
}

private fun csvLine(cells: List<String>) = cells.joinToString(",") { c ->
    val v = c.replace("\n", " ")
    if (v.any { it == ',' || it == '"' }) "\"" + v.replace("\"", "\"\"") + "\"" else v
}

private fun fmt(d: Double): String {
    val r = kotlin.math.round(d * 10) / 10
    return r.toString()
}

private fun Screen.name(): String = when (this) {
    is Screen.TaskDetails -> "TaskDetails"
    is Screen.TaskDone -> "TaskDone"
    is Screen.Meeting -> "Meeting"
    else -> this::class.simpleName ?: "?"
}
