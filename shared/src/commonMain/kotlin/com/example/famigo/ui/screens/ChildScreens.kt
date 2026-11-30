package com.example.famigo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.famigo.model.Approach
import com.example.famigo.model.AppState
import com.example.famigo.model.Condition
import com.example.famigo.model.Perspective
import com.example.famigo.model.Screen
import com.example.famigo.model.TaskStatus
import com.example.famigo.model.WeekDates
import com.example.famigo.model.WeekDays
import com.example.famigo.model.daySituation
import com.example.famigo.ui.components.ActivityCard
import com.example.famigo.ui.components.BackLink
import com.example.famigo.ui.components.CheerScene
import com.example.famigo.ui.components.FamigoScreen
import com.example.famigo.ui.components.HintArtTile
import com.example.famigo.ui.components.Icon
import com.example.famigo.ui.components.InfoCard
import com.example.famigo.ui.components.NavTab
import com.example.famigo.ui.components.OutdoorScene
import com.example.famigo.ui.components.Overline
import com.example.famigo.ui.components.Portrait
import com.example.famigo.ui.components.PrimaryButton
import com.example.famigo.ui.components.ProgressBar
import com.example.famigo.ui.components.ProgressSummary
import com.example.famigo.ui.components.ResponsibilityCard
import com.example.famigo.ui.components.SecondaryButton
import com.example.famigo.ui.components.StarsCard
import com.example.famigo.ui.components.TableProps
import com.example.famigo.ui.components.TableScene
import com.example.famigo.ui.components.TitleBlock
import com.example.famigo.ui.theme.FamigoColors
import com.example.famigo.ui.theme.FamigoType
import famigo.shared.generated.resources.Res
import famigo.shared.generated.resources.ic_circle_check
import famigo.shared.generated.resources.ic_utensils
import famigo.shared.generated.resources.nefeli_portrait

/** Is the child in condition B (tasks simply assigned) of an experiment session? */
private val AppState.assigned get() = experiment?.current?.condition == Condition.B
private val AppState.inExperiment get() = experiment != null
private val AppState.activityWhen get() =
    if (inExperiment) "Friday 6 Nov · 18:30 · Everyone joins" else "Saturday 7 Nov · 18:30 · Everyone joins"
private val AppState.dayLabel get() = if (inExperiment) "${WeekDays[today]} ${WeekDates[today]}" else "Tuesday 3 Nov"

/** Shared frame for child screens: perspective row + bottom navigation. */
@Composable
fun ChildFrame(app: AppState, tab: NavTab?, scrollKey: Any? = null, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) =
    FamigoScreen(
        perspective = "${app.childName} · child",
        onSwitchPerspective = if (app.inExperiment) null else ({ app.perspective = Perspective.Parent; app.reset(Screen.ParentHome) }),
        navSelected = tab,
        onNav = { app.childTab(it) },
        scrollKey = scrollKey,
        content = content,
    )

fun AppState.childTab(tab: NavTab) = when (tab) {
    NavTab.Home -> reset(Screen.ChildHome)
    NavTab.MyDay -> reset(Screen.MyDay)
    NavTab.Plan -> reset(Screen.Planner)
}

@Composable
fun ChildHomeScreen(app: AppState) = ChildFrame(app, NavTab.Home) {
    TitleBlock("Hello, team Famigo!", "${app.dayLabel} · ${app.familyName}")
    OutdoorScene()
    Row(Modifier.fillMaxWidth()) {
        Text("${app.childName} · ${if (app.inExperiment) "child" else "10 · child"}", style = FamigoType.Overline, modifier = Modifier.weight(1f))
        Text("Melina · 41 · parent", style = FamigoType.Overline, modifier = Modifier.weight(1f))
    }
    InfoCard {
        if (app.assigned) {
            Overline("This week's tasks · 2–6 Nov", FamigoColors.Green)
            Text("Your tasks for this week", style = FamigoType.CardTitle)
            Text("4 tasks assigned by your parent · Today: ${app.todays().joinToString(" and ") { app.task(it).title.lowercase() }}.", style = FamigoType.Small)
        } else {
            Overline("Current agreed plan · 2–8 Nov", FamigoColors.Green)
            Text("A week we chose together", style = FamigoType.CardTitle)
            val desc = if (app.inExperiment) {
                "4 responsibilities you chose · Today: ${app.todays().joinToString(" and ") { app.task(it).title.lowercase() }}."
            } else "4 broad responsibilities · Today: school routine and table setup for ${app.childName}."
            Text(desc, style = FamigoType.Small)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton("View Planner", Modifier.weight(1f)) { app.go(Screen.Planner) }
            SecondaryButton("My Day", Modifier.weight(1f)) { app.go(Screen.MyDay) }
        }
    }
    if (app.approach == Approach.Points) {
        StarsCard(app.childName, app.stars, app.starGoal, detail = "Set the table · +4 stars\n12 → 16 / 20 · A step towards her goal", controls = true)
    } else {
        app.activity?.let { ActivityCard(it, app.activityWhen) }
    }
    if (!app.assigned) {
        InfoCard(color = FamigoColors.Lavender) {
            Overline("Upcoming planning session")
            Text("Sunday 8 Nov · 18:00", style = FamigoType.CardTitle)
            Text("Look back, then plan 9–15 Nov. The current plan stays as agreed until you both change it.", style = FamigoType.Small)
        }
    }
}

@Composable
fun MyDayScreen(app: AppState) = ChildFrame(app, NavTab.MyDay, scrollKey = app.today) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Hi, ${app.childName}!", style = FamigoType.Title)
            Text("${app.dayLabel} · Before dinner\n${if (app.assigned) "Your tasks for today" else "Your choices for today"}", style = FamigoType.SmallMuted)
        }
        Portrait(Res.drawable.nefeli_portrait, FamigoColors.Lavender)
    }
    if (app.inExperiment) {
        DayStrip(app)
        InfoCard(color = FamigoColors.Sky) {
            Overline("Today · ${WeekDays[app.today]}")
            Text(daySituation(app.today, app.activity), style = FamigoType.Body)
        }
    }
    TableScene(height = 200.dp, background = FamigoColors.Peach, melinaTop = 8f, nefeliTop = 16f, props = TableProps.Dinner)
    val ids = app.todays()
    ProgressSummary("${app.doneToday()} of ${ids.size} done today", if (ids.isEmpty()) 0f else app.doneToday() / ids.size.toFloat())
    var firstPending = true
    ids.forEach { id ->
        val task = app.task(id)
        when (app.statusOf(app.today, id)) {
            TaskStatus.Done -> InfoCard(color = FamigoColors.GreenLight) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Res.drawable.ic_circle_check, 30.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(task.title, style = FamigoType.CardTitle)
                        Text(if (id == "school") "Completed · This morning" else "Completed · Today", style = FamigoType.SmallMuted)
                    }
                }
            }
            TaskStatus.Later -> InfoCard {
                Overline("Later · your choice")
                Text(task.title, style = FamigoType.CardTitle.copy(color = FamigoColors.Muted))
                Text("That's okay. You can still do it today if you like.", style = FamigoType.SmallMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SecondaryButton("See hints", Modifier.weight(1f)) { app.go(Screen.TaskDetails(id)) }
                    PrimaryButton("Done", Modifier.weight(1f)) { app.setStatus(id, TaskStatus.Done); app.go(Screen.TaskDone(id)) }
                }
            }
            TaskStatus.Pending -> {
                val overline = when {
                    !firstPending -> "Also today"
                    app.assigned -> "Next · Your task"
                    else -> "Next · Your agreed choice"
                }
                firstPending = false
                InfoCard(color = FamigoColors.Peach) {
                    Overline(overline)
                    Text(task.title, style = FamigoType.CardTitle)
                    val whenText = if (app.inExperiment) "${WeekDays[app.today]} · Before dinner" else "Tuesday & Thursday · Before dinner"
                    Text("$whenText\nOptional hints are here if you'd like them.", style = FamigoType.Small)
                    SecondaryButton(if (id == "table") "See my table hints" else "See my hints") { app.go(Screen.TaskDetails(id)) }
                    if (app.inExperiment) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PrimaryButton("Done ✓", Modifier.weight(1f)) { app.setStatus(id, TaskStatus.Done); app.go(Screen.TaskDone(id)) }
                            SecondaryButton("Later", Modifier.weight(1f)) { app.setStatus(id, TaskStatus.Later) }
                        }
                    }
                }
            }
        }
    }
    InfoCard {
        ProgressSummary("My week · ${app.doneInWeek()} of ${app.weekTotal} completed", app.doneInWeek() / app.weekTotal.toFloat())
        Text("${if (app.inExperiment) "2–6 Nov" else "2–8 Nov"} · One step at a time. You can always ask for help.", style = FamigoType.SmallMuted)
    }
    if (app.approach == Approach.Points) StarsCard(app.childName, app.stars, app.starGoal, note = null)
    else app.activity?.let { ActivityCard(it, app.activityWhen) }
    Text("A quick check-in, then back to your day. Your family time happens offline.", style = FamigoType.Small.copy(color = FamigoColors.Green))
    if (app.inExperiment && !app.freeTime) {
        PrimaryButton(if (app.today < 4) "Finish ${WeekDays[app.today]} → next day" else "Finish the week") { app.nextDay() }
    }
}

/** Monday–Friday strip shown during the simulated week. */
@Composable
private fun DayStrip(app: AppState) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        WeekDays.forEachIndexed { d, name ->
            val ids = app.schedule.getOrElse(d) { emptyList() }
            val done = ids.count { app.statusOf(d, it) == TaskStatus.Done }
            val current = d == app.today
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                    .background(if (current) FamigoColors.GreenLight else FamigoColors.White)
                    .border(if (current) 1.5.dp else 1.dp, if (current) FamigoColors.Green else FamigoColors.Border, RoundedCornerShape(12.dp))
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(name.take(3), style = FamigoType.Caption.copy(fontWeight = if (current) FontWeight.Black else FontWeight.Normal, color = if (current) FamigoColors.Green else FamigoColors.Muted))
                Text(if (d < app.today || current) "$done/${ids.size}" else "—", style = FamigoType.Caption.copy(fontWeight = FontWeight.Black, color = FamigoColors.Green))
            }
        }
    }
}

@Composable
fun TaskDetailsScreen(app: AppState, id: String) {
    val task = app.task(id)
    ChildFrame(app, NavTab.MyDay) {
        BackLink("My Day", { app.back() })
        TitleBlock(task.title, task.purpose)
        TableScene(height = 180.dp, background = FamigoColors.Peach, melinaTop = 8f, nefeliTop = 10f,
            props = if (task.icon == Res.drawable.ic_utensils) TableProps.Dinner else TableProps.Planner)
        Overline("Optional hints · Use what helps", FamigoColors.Green)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            task.hints.forEach { h ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(FamigoColors.White)
                        .border(1.dp, FamigoColors.Border, RoundedCornerShape(18.dp)).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    HintArtTile(h.art, task)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(h.title, style = FamigoType.CardTitle)
                        Text(h.text, style = FamigoType.SmallMuted)
                    }
                }
            }
        }
        val st = app.statusOf(app.today, id)
        if (st == TaskStatus.Done) {
            InfoCard(color = FamigoColors.GreenLight) { Text("Already completed today. Well done!", style = FamigoType.CardTitle) }
        } else {
            PrimaryButton("Mark as Completed") { app.setStatus(id, TaskStatus.Done); app.go(Screen.TaskDone(id)) }
            if (app.inExperiment && st != TaskStatus.Later) {
                SecondaryButton("Later") { app.setStatus(id, TaskStatus.Later); app.back() }
            }
        }
    }
}

@Composable
fun TaskDoneScreen(app: AppState, id: String) {
    val task = app.task(id)
    val ids = app.todays()
    ChildFrame(app, NavTab.MyDay) {
        BackLink(if (id == "table") "Table setup" else task.title, { app.reset(Screen.MyDay) })
        CheerScene()
        TitleBlock("You did it, ${app.childName}!", task.thanks)
        InfoCard(color = FamigoColors.GreenLight) {
            Overline("${if (id == "table") "Table setup" else task.title} · Completed", FamigoColors.Green)
            ProgressSummary("Today · ${app.doneToday()} of ${ids.size} done", app.doneToday() / ids.size.toFloat())
            val more = app.weekTotal - app.doneInWeek()
            val after = if (id == "table") "table setup" else task.title.lowercase()
            val cheer = when {
                more == 0 -> " The whole week is done!"
                app.inExperiment -> " One step at a time."
                else -> " One more contribution!" // Figma demo copy
            }
            Text(
                "${app.dayLabel} · After $after\nMy week: ${app.doneInWeek()} of ${app.weekTotal} completed.$cheer",
                style = FamigoType.SmallMuted,
            )
            if (app.approach == Approach.Points) Text("+${task.points} stars · ${app.stars} / ${app.starGoal}", style = FamigoType.CardTitle.copy(color = FamigoColors.Green))
        }
        Text("Trying, asking for help and working together all matter. Now put the phone down and enjoy dinner.", style = FamigoType.Body)
        PrimaryButton("Back to My Day") { app.reset(Screen.MyDay) }
        SecondaryButton("See My Progress") { app.go(Screen.Progress) }
    }
}

@Composable
fun ProgressScreen(app: AppState) = ChildFrame(app, NavTab.MyDay) {
    BackLink("My Day", { app.back() })
    TitleBlock("Look what we're\nlearning together.", "My week · 2–8 Nov\n${app.dayLabel} · After dinner setup")
    InfoCard(color = FamigoColors.GreenLight) {
        ProgressSummary("${app.doneInWeek()} of ${app.weekTotal} agreed contributions", app.doneInWeek() / app.weekTotal.toFloat())
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEachIndexed { d, letter ->
                val ids = app.schedule.getOrElse(d) { emptyList() }
                val done = ids.count { app.statusOf(d, it) == TaskStatus.Done }
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(FamigoColors.White).padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(letter, style = FamigoType.Caption)
                    Text(if (d <= app.today && ids.isNotEmpty()) "$done/${ids.size}" else "—", style = FamigoType.Caption.copy(fontWeight = FontWeight.Black, color = FamigoColors.Green))
                }
            }
        }
        Text("Today: ${app.doneToday()}/${app.todays().size} · Dashes mean days still ahead.", style = FamigoType.SmallMuted)
    }
    InfoCard {
        Text("What I've completed", style = FamigoType.CardTitle)
        val doneTasks = app.tasks.filter { t -> app.schedule.indices.any { app.statusOf(it, t.id) == TaskStatus.Done } }
        Text(
            if (doneTasks.isEmpty()) "Nothing yet, and that's okay." else doneTasks.joinToString("\n") { t ->
                val days = app.schedule.indices.filter { app.statusOf(it, t.id) == TaskStatus.Done }.joinToString(" + ") { WeekDays[it].take(3) }
                "✓ ${t.title} · $days"
            },
            style = FamigoType.Body,
        )
        Text("No need to rush the rest of the week.", style = FamigoType.SmallMuted)
    }
    if (app.approach == Approach.Points) StarsCard(app.childName, app.stars, app.starGoal, note = null)
    else app.activity?.let {
        ActivityCard(it, app.activityWhen)
        Text("${it.title} is for connection, not a prize to unlock. You're always part of the family.", style = FamigoType.Small.copy(color = FamigoColors.Green))
    }
    SecondaryButton("Back to My Day") { app.reset(Screen.MyDay) }
}

@Composable
fun PlannerScreen(app: AppState) = ChildFrame(app, NavTab.Plan) {
    Text("View Planner", style = FamigoType.Link.copy(fontSize = 16.sp))
    Text("My week.", style = FamigoType.Title)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (app.inExperiment) {
            val ids = app.schedule.flatten().distinct()
            ids.forEach { id ->
                val days = app.schedule.indices.filter { id in app.schedule[it] }.joinToString(" & ") { WeekDays[it].take(3) }
                ResponsibilityCard(app.task(id), "${app.childName} · $days")
            }
        } else {
            app.tasks.forEach { ResponsibilityCard(it) }
        }
    }
    app.activity?.let { ActivityCard(it, app.activityWhen) }
    if (app.approach == Approach.Points) StarsCard(app.childName, app.stars, app.starGoal, note = null)
}
