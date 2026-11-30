package com.example.famigo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.famigo.model.ExperimentTasks
import com.example.famigo.model.Activities
import com.example.famigo.model.Activity
import com.example.famigo.model.Approach
import com.example.famigo.model.AppState
import com.example.famigo.model.DemoPlan
import com.example.famigo.model.Hint
import com.example.famigo.model.MeetingStep
import com.example.famigo.model.Perspective
import com.example.famigo.model.Screen
import com.example.famigo.model.TaskDef
import com.example.famigo.model.Topics
import com.example.famigo.model.WeekDays
import com.example.famigo.ui.components.ActivityCard
import com.example.famigo.ui.components.BackLink
import com.example.famigo.ui.components.ConsentCard
import com.example.famigo.ui.components.FamigoScreen
import com.example.famigo.ui.components.Icon
import com.example.famigo.ui.components.IconTile
import com.example.famigo.ui.components.InfoCard
import com.example.famigo.ui.components.NavTab
import com.example.famigo.ui.components.Overline
import com.example.famigo.ui.components.PillButton
import com.example.famigo.ui.components.PointsStepper
import com.example.famigo.ui.components.Portrait
import com.example.famigo.ui.components.PrimaryButton
import com.example.famigo.ui.components.ProgressSummary
import com.example.famigo.ui.components.ResponsibilityCard
import com.example.famigo.ui.components.SecondaryButton
import com.example.famigo.ui.components.SelectableCard
import com.example.famigo.ui.components.StarsCard
import com.example.famigo.ui.components.StepIndicator
import com.example.famigo.ui.components.TableProps
import com.example.famigo.ui.components.TableScene
import com.example.famigo.ui.components.TitleBlock
import com.example.famigo.ui.components.WeekAtGlance
import com.example.famigo.ui.theme.FamigoColors
import com.example.famigo.ui.theme.FamigoType
import famigo.shared.generated.resources.Res
import famigo.shared.generated.resources.ic_edit
import famigo.shared.generated.resources.ic_heart_handshake
import famigo.shared.generated.resources.ic_leaf
import famigo.shared.generated.resources.ic_plus
import famigo.shared.generated.resources.ic_sun
import famigo.shared.generated.resources.melina_portrait

private val AppState.inExperiment get() = experiment != null

@Composable
fun ParentFrame(app: AppState, tab: NavTab?, content: @Composable ColumnScope.() -> Unit) = FamigoScreen(
    perspective = "Melina · parent",
    onSwitchPerspective = if (app.inExperiment) null else ({ app.perspective = Perspective.Child; app.reset(Screen.ChildHome) }),
    navSelected = tab,
    onNav = {
        when (it) {
            NavTab.Home -> app.reset(Screen.ParentHome)
            NavTab.MyDay -> app.reset(Screen.Planner)
            NavTab.Plan -> app.reset(Screen.Meeting(MeetingStep.Intro))
        }
    },
    content = content,
)

@Composable
fun ParentHomeScreen(app: AppState) = ParentFrame(app, NavTab.Home) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Hi, Melina!", style = FamigoType.Title)
            Text("Our family week · 2–8 Nov", style = FamigoType.SmallMuted)
        }
        Portrait(Res.drawable.melina_portrait, FamigoColors.Peach)
    }
    TableScene(height = 190.dp, melinaTop = 8f, nefeliTop = 10f, props = TableProps.Cooking)
    InfoCard {
        Text(if (app.approach == Approach.Points) "Our jointly agreed responsibilities" else "Our agreed responsibilities", style = FamigoType.CardTitle)
        Text(
            app.tasks.joinToString("\n") { t -> "${t.title} · ${t.schedule}" },
            style = FamigoType.Small,
        )
    }
    if (app.approach == Approach.Points) StarsCard(app.childName, app.stars, app.starGoal)
    else app.activity?.let { ActivityCard(it) }
    Text("Next meeting · Sunday 8 Nov · 18:00\nReview this week, then plan 9–15 Nov together.", style = FamigoType.Overline)
    PrimaryButton("Start Next Weekly Meeting") { app.go(Screen.Meeting(MeetingStep.Intro)) }
    SecondaryButton("Review Week") { app.go(Screen.ParentReview) }
}

@Composable
fun ParentReviewScreen(app: AppState) = ParentFrame(app, NavTab.Home) {
    BackLink("Family overview", { app.back() })
    TitleBlock("A week of growing.\nLet's look back.", "End of week · Sunday 8 Nov · 18:00\nReviewing 2–8 Nov, not Tuesday's snapshot.")
    TableScene(height = 190.dp, melinaTop = 8f, nefeliTop = 10f)
    InfoCard(color = FamigoColors.GreenLight) {
        ProgressSummary("Our family week · 10 of 12", 10 / 12f)
        Text("Completed · 10 occasions", style = FamigoType.CardTitle)
        Text("School routine 5/5 · Table setup 1/2\nDinner 3/3 · Pet care together 1/2", style = FamigoType.Small)
        Text("Unfinished · 2 occasions", style = FamigoType.CardTitle)
        Text("Thursday table setup and Sunday pet care. Busy days happen. Let's adjust, not blame.", style = FamigoType.SmallMuted)
    }
    if (app.approach == Approach.Points) StarsCard(app.childName, app.stars, app.starGoal, goalTitle = null, note = null)
    else app.activity?.let { ActivityCard(it, when_ = "Enjoyed together · Saturday 7 Nov", overline = "TIME WE ENJOYED") }
}

// ---------------------------------------------------------------- Weekly Family Meeting

@Composable
private fun MeetingHeader(back: String, step: Int, onBack: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BackLink(back, onBack, step = "Meeting · $step of 5")
        StepIndicator(step)
    }
}

@Composable
fun MeetingScreen(app: AppState, step: MeetingStep) = ParentFrame(app, if (app.inExperiment) null else NavTab.Plan) {
    when (step) {
        MeetingStep.Intro -> MeetingIntro(app)
        MeetingStep.Discuss -> MeetingDiscuss(app)
        MeetingStep.Approach -> MeetingApproach(app)
        MeetingStep.Points -> MeetingPoints(app)
        MeetingStep.Goal -> MeetingGoal(app)
        MeetingStep.Confirm -> MeetingConfirm(app)
    }
}

@Composable
private fun MeetingIntro(app: AppState) {
    if (app.inExperiment) StepIndicator(1) else MeetingHeader("Family home", 1) { app.reset(Screen.ParentHome) }
    TitleBlock("Let's plan our\nweek together!", "Planning Monday 2 – Sunday 8 Nov")
    TableScene(height = 260.dp, melinaTop = 66f, nefeliTop = 76f)
    InfoCard(color = FamigoColors.Yellow) {
        Text("Two voices. One shared plan.", style = FamigoType.CardTitle)
        Text("Everyone shares ideas and makes decisions. Famigo never chooses or assigns responsibilities for you.", style = FamigoType.Body)
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("${app.childName} + Melina, side by side", style = FamigoType.CardTitle)
        Text("Talk about what feels manageable. Leave room for play, rest and changing your mind.", style = FamigoType.Lead)
    }
    PrimaryButton("Start Meeting") { app.go(Screen.Meeting(MeetingStep.Discuss)) }
}

@Composable
private fun MeetingDiscuss(app: AppState) {
    var adding by remember { mutableStateOf(false) }
    var custom by remember { mutableStateOf("") }
    MeetingHeader("Meeting", 2) { app.back() }
    TitleBlock(
        "What would we like to take care of this week?",
        if (app.inExperiment) "Pick 4 tasks together. Your child can choose or suggest their own."
        else "Pick a few topics to talk about. These are suggestions, not assigned tasks.",
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // "Add a custom task" input
        val shape = RoundedCornerShape(18.dp)
        Column(
            Modifier.fillMaxWidth().heightIn(min = 66.dp).clip(shape).background(FamigoColors.White)
                .border(1.5.dp, FamigoColors.Border, shape).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconTile(Res.drawable.ic_plus, FamigoColors.Yellow)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Add a custom task", style = FamigoType.CardTitle)
                    Text("Suggest something else to talk about together", style = FamigoType.SmallMuted)
                }
                PillButton("Add Task") { adding = !adding }
            }
            if (adding) {
                BasicTextField(
                    custom, { custom = it }, singleLine = true, textStyle = FamigoType.Body,
                    decorationBox = { inner -> if (custom.isEmpty()) Text("e.g. Help with the shopping", style = FamigoType.Body.copy(color = FamigoColors.Muted)); inner() },
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(FamigoColors.Background)
                        .border(1.dp, FamigoColors.Border, RoundedCornerShape(12.dp)).padding(12.dp),
                )
                PrimaryButton("Add", enabled = custom.isNotBlank()) {
                    app.addCustomTask(custom.trim()); custom = ""; adding = false
                }
            }
        }
        if (app.inExperiment) {
            app.tasks.forEach { t ->
                val sel = t.id in app.selectedTopics
                SelectableCard(sel, onClick = { app.toggleTopic(t.id, limit = 4) }, leading = { IconTile(t.icon, if (sel) FamigoColors.White else FamigoColors.Yellow) }) {
                    Text(t.title, style = FamigoType.CardTitle)
                    Text(t.purpose, style = FamigoType.SmallMuted)
                }
            }
        } else {
            Topics.forEach { t ->
                val sel = t.id in app.selectedTopics
                SelectableCard(sel, onClick = { app.toggleTopic(t.id) }, leading = { IconTile(t.icon, if (sel) FamigoColors.White else FamigoColors.Yellow) }) {
                    Text(t.title, style = FamigoType.CardTitle)
                    Text(t.subtitle, style = FamigoType.SmallMuted)
                }
            }
        }
    }
    InfoCard(color = FamigoColors.Yellow) {
        Overline("Selected through discussion")
        Text(
            if (app.inExperiment) "${app.selectedTopics.size} of 4 chosen together." else "${app.childName} and Melina picked these topics together.",
            style = FamigoType.Small,
        )
    }
    val ok = if (app.inExperiment) app.selectedTopics.size == 4 else app.selectedTopics.isNotEmpty()
    PrimaryButton("Continue", enabled = ok) {
        app.go(Screen.Meeting(if (app.inExperiment) MeetingStep.Goal else MeetingStep.Approach))
    }
}

private fun AppState.toggleTopic(id: String, limit: Int = Int.MAX_VALUE) {
    if (id in selectedTopics) selectedTopics.remove(id)
    else if (selectedTopics.size < limit) selectedTopics.add(id)
}

/** A task suggested during the meeting; counted as a child suggestion in the experiment. */
private fun AppState.addCustomTask(title: String) {
    val id = "custom_${tasks.size}"
    tasks = tasks + TaskDef(
        id, title, "An idea you suggested together.", Res.drawable.ic_sun,
        listOf(Hint("Start small", "What is the first little step?"), Hint("Ask if you need help", "Doing it together is fine too.")),
        "Your own idea, done!", schedule = "${childName} · Your idea",
    )
    experiment?.current?.record?.let { it.suggestions++ }
    if (experiment == null) return
    if (selectedTopics.size < 4) selectedTopics.add(id)
}

@Composable
private fun MeetingApproach(app: AppState) {
    MeetingHeader("Responsibilities", 3) { app.back() }
    TitleBlock("Connection first.\nPoints? Up to you.", "Optional · Decide together what feels encouraging for your family.")
    val points = app.approach == Approach.Points
    SelectableCard(points, onClick = { app.approach = Approach.Points }, leading = { IconTile(Res.drawable.ic_leaf, if (points) FamigoColors.White else FamigoColors.Yellow) }) {
        Text("Use Points", style = FamigoType.CardTitle)
        Text("Personal points for each child.", style = FamigoType.SmallMuted)
    }
    SelectableCard(!points, onClick = { app.approach = Approach.NoPoints }, leading = { IconTile(Res.drawable.ic_heart_handshake, if (!points) FamigoColors.White else FamigoColors.Yellow) }) {
        Text("Skip Points / Use Family Goal Instead", style = FamigoType.CardTitle)
        Text("Focus on shared activities, encouragement and family bonding.", style = FamigoType.SmallMuted)
    }
    PrimaryButton("Continue") { app.go(Screen.Meeting(if (points) MeetingStep.Points else MeetingStep.Goal)) }
}

@Composable
private fun MeetingPoints(app: AppState) {
    MeetingHeader("Use Shared Points", 4) { app.back() }
    TitleBlock("Let’s agree on our tasks and points", "Discuss each task and decide how many points it is worth.")
    TableScene(height = 190.dp, melinaTop = 8f, nefeliTop = 10f, props = TableProps.GameBoard)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Topics.filter { it.id in app.selectedTopics }.forEach { t ->
            SelectableCard(false, onClick = {}, leading = { IconTile(t.icon, FamigoColors.Yellow) },
                trailing = { PointsStepper(app.topicPoints[t.id] ?: 1) { app.topicPoints[t.id] = it } }) {
                Text(t.title, style = FamigoType.CardTitle)
                Text(t.subtitle, style = FamigoType.SmallMuted)
            }
        }
    }
    PrimaryButton("Continue") { app.stars = 0; app.go(Screen.Meeting(MeetingStep.Confirm)) }
}

@Composable
private fun MeetingGoal(app: AppState) {
    var customAdding by remember { mutableStateOf(false) }
    var custom by remember { mutableStateOf("") }
    MeetingHeader(if (app.inExperiment) "Responsibilities" else "Points are optional", 4) { app.back() }
    TitleBlock("More time\nbeing a family.", "Choose one activity everyone would enjoy. It isn't tied to finishing tasks.")
    TableScene(height = 190.dp, melinaTop = 8f, nefeliTop = 10f, props = TableProps.GameBoard)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val options = Activities + listOfNotNull(app.activity?.takeIf { a -> Activities.none { it.id == a.id } })
        options.forEach { a ->
            val sel = app.activity?.id == a.id
            SelectableCard(sel, onClick = { app.activity = a }, leading = { IconTile(a.icon, if (sel) FamigoColors.White else FamigoColors.Yellow) }) {
                Text(a.title, style = FamigoType.CardTitle)
                val sub = when {
                    a.id != "games" -> a.subtitle
                    app.inExperiment -> "Games together at home"
                    else -> "${app.childName} + Melina's choice"
                }
                Text(sub, style = FamigoType.SmallMuted)
            }
        }
        val shape = RoundedCornerShape(18.dp)
        Column(
            Modifier.fillMaxWidth().heightIn(min = 66.dp).clip(shape).background(FamigoColors.White)
                .border(1.5.dp, FamigoColors.Border, shape).clickable { customAdding = true }.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconTile(Res.drawable.ic_plus, FamigoColors.Yellow)
                Text("Add a custom activity", style = FamigoType.CardTitle)
            }
            if (customAdding) {
                BasicTextField(
                    custom, { custom = it }, singleLine = true, textStyle = FamigoType.Body,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(FamigoColors.Background)
                        .border(1.dp, FamigoColors.Border, RoundedCornerShape(12.dp)).padding(12.dp),
                )
                PrimaryButton("Add", enabled = custom.isNotBlank()) {
                    app.activity = Activity("custom", custom.trim(), "Our own idea", Res.drawable.ic_sun); custom = ""; customAdding = false
                }
            }
        }
    }
    app.activity?.let { a ->
        InfoCard(color = FamigoColors.Yellow) {
            Text(if (app.inExperiment) "Friday evening together" else "Saturday evening together", style = FamigoType.CardTitle)
            Text("${if (app.inExperiment) "6" else "7"} Nov · 18:30 · ${a.title} at home", style = FamigoType.Small)
            Icon(Res.drawable.ic_edit, 24.dp)
        }
    }
    PrimaryButton("Continue", enabled = app.activity != null) { app.go(Screen.Meeting(MeetingStep.Confirm)) }
}

@Composable
private fun MeetingConfirm(app: AppState) {
    MeetingHeader("Our shared goal", 5) { app.back() }
    TitleBlock("Our week.\nOur agreement.", "Monday 2 – ${if (app.inExperiment) "Friday 6" else "Sunday 8"} Nov 2026\nRead it together before confirming.")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (app.inExperiment) {
            val sched = ExperimentTasks.schedule(app.selectedTopics.toList())
            app.selectedTopics.forEach { id ->
                val days = sched.indices.filter { id in sched[it] }.joinToString(" & ") { WeekDays[it].take(3) }
                ResponsibilityCard(app.task(id), "${app.childName} · $days")
            }
        } else {
            DemoPlan.all.forEach { ResponsibilityCard(it) }
        }
    }
    if (app.inExperiment) {
        val ids = app.selectedTopics.toList()
        val sched = ExperimentTasks.schedule(ids)
        WeekAtGlance(
            sched.mapIndexed { d, day -> Triple("MTWTF"[d].toString(), (2 + d).toString(), day.joinToString(" ") { (ids.indexOf(it) + 1).toString() }) },
            ids.mapIndexed { i, id -> "${i + 1} · ${app.task(id).title}" }.joinToString("\n"),
        )
    } else {
        WeekAtGlance(
            listOf("M" to "S D", "T" to "S T", "W" to "S D", "T" to "S T", "F" to "S D", "S" to "P G", "S" to "P")
                .mapIndexed { i, (l, c) -> Triple(l, (2 + i).toString(), c) },
            "S · School  T · Table  D · Dinner\nP · Pet care  G · Game night",
        )
    }
    if (app.approach == Approach.Points) StarsCard(app.childName, 0, app.starGoal, goalTitle = null)
    else app.activity?.let { ActivityCard(it, when_ = if (app.inExperiment) "Friday 6 Nov · 18:30 · Everyone joins" else "Saturday 7 Nov · 18:30 · Everyone joins") }
    ConsentCard(app.childName)
    PrimaryButton("Confirm Together") {
        if (app.inExperiment) app.finishMeeting() else app.reset(Screen.ParentHome)
    }
    SecondaryButton("Edit Plan") { app.go(Screen.Meeting(MeetingStep.Discuss)) }
}
