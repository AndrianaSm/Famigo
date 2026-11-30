package com.example.famigo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.famigo.model.AppState
import com.example.famigo.model.Condition
import com.example.famigo.model.ExperimentSession
import com.example.famigo.model.ExperimentTasks
import com.example.famigo.model.FinalAnswers
import com.example.famigo.model.Order
import com.example.famigo.model.Screen
import com.example.famigo.model.TaskSet
import com.example.famigo.ui.components.CheerScene
import com.example.famigo.ui.components.FamigoScreen
import com.example.famigo.ui.components.InfoCard
import com.example.famigo.ui.components.LabeledField
import com.example.famigo.ui.components.Overline
import com.example.famigo.ui.components.Portrait
import com.example.famigo.ui.components.PrimaryButton
import com.example.famigo.ui.components.ProgressSummary
import com.example.famigo.ui.components.ResponsibilityCard
import com.example.famigo.ui.components.SecondaryButton
import com.example.famigo.ui.components.TitleBlock
import com.example.famigo.platform.shareText
import com.example.famigo.ui.theme.FamigoColors
import com.example.famigo.ui.theme.FamigoType
import famigo.shared.generated.resources.Res
import famigo.shared.generated.resources.melina_portrait
import famigo.shared.generated.resources.nefeli_portrait
import kotlinx.coroutines.delay

private const val FREE_TIME_SECONDS = 120

private fun oneDecimal(d: Double): String = (kotlin.math.round(d * 10) / 10).toString()

// ---------------------------------------------------------------- researcher screens

@Composable
private fun Choice(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEachIndexed { i, label ->
            val sel = i == selected
            Box(
                Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(14.dp))
                    .background(if (sel) FamigoColors.GreenLight else FamigoColors.White)
                    .border(if (sel) 1.5.dp else 1.dp, if (sel) FamigoColors.Green else FamigoColors.Border, RoundedCornerShape(14.dp))
                    .clickable { onSelect(i) }.padding(8.dp),
                contentAlignment = Alignment.Center,
            ) { Text(label, style = FamigoType.Small.copy(fontWeight = FontWeight.ExtraBold, color = if (sel) FamigoColors.Green else FamigoColors.Ink), textAlign = TextAlign.Center) }
        }
    }
}

@Composable
private fun Counter(label: String, value: Int, max: Int, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = FamigoType.CardTitle, modifier = Modifier.weight(1f))
        SecondaryButton("−", Modifier.size(54.dp)) { onChange((value - 1).coerceAtLeast(0)) }
        Text(value.toString(), style = FamigoType.Title, modifier = Modifier.padding(horizontal = 16.dp))
        SecondaryButton("+", Modifier.size(54.dp)) { onChange((value + 1).coerceAtMost(max)) }
    }
}

@Composable
fun ResearcherSetupScreen(app: AppState) {
    val n = app.log.conditionRows.size / 2
    var code by remember { mutableStateOf("P" + (n + 1).toString().padStart(2, '0')) }
    var name by remember { mutableStateOf("") }
    // Counterbalancing suggestion: rotate through AB/Set1, BA/Set1, AB/Set2, BA/Set2.
    var order by remember { mutableIntStateOf(n % 2) }
    var set by remember { mutableIntStateOf((n / 2) % 2) }
    FamigoScreen {
        Text("‹ Demo app", style = FamigoType.Link, modifier = Modifier.clickable { app.reset(Screen.Welcome) })
        TitleBlock("Researcher mode", "Agreeing vs assigning · one child, both conditions, about 25 minutes.")
        InfoCard(color = FamigoColors.Yellow) {
            Text("A · Meeting: you play the parent, plan the week with the child (pick 4 tasks + a family activity), then hand over the phone.", style = FamigoType.Small)
            Text("B · Assigned: the 4 tasks simply appear in the app (\"You have 4 new tasks\"). No family activity.", style = FamigoType.Small)
            Text("Both: simulated week Mon–Fri (Done / Later), 2 min free time, smiley questions, extra task, then recall after your distraction task.", style = FamigoType.SmallMuted)
        }
        LabeledField("Participant code (saved)", code) { code = it }
        LabeledField("Child's first name (shown in the app, not saved)", name) { name = it }
        Text("Order of conditions", style = FamigoType.Overline)
        Choice(Order.entries.map { it.label }, order) { order = it }
        Text("Task set for the first condition", style = FamigoType.Overline)
        Choice(TaskSet.entries.map { it.label }, set) { set = it }
        Text("Suggested for participant ${n + 1} to keep order and task sets balanced.", style = FamigoType.SmallMuted)
        PrimaryButton("Start session", enabled = code.isNotBlank()) {
            app.startExperiment(ExperimentSession(code.trim(), name.trim(), Order.entries[order], TaskSet.entries[set]))
        }
        SecondaryButton("Saved data (${app.log.conditionRows.size} rows)") { app.go(Screen.ResearcherLog) }
    }
}

@Composable
fun ResearcherLogScreen(app: AppState) {
    var confirmClear by remember { mutableStateOf(false) }
    FamigoScreen {
        Text("‹ Researcher mode", style = FamigoType.Link, modifier = Modifier.clickable { app.reset(Screen.ResearcherSetup) })
        TitleBlock("Saved data", "${app.log.conditionRows.size} condition rows · ${app.log.finalRows.size} final answers. Stored on this device only.")
        PrimaryButton("Export CSV", enabled = app.log.conditionRows.isNotEmpty()) { shareText("Famigo experiment data", app.log.exportCsv()) }
        app.log.conditionRows.reversed().forEach { row ->
            val c = row.split(",")
            InfoCard {
                Text("${c.getOrNull(0)} · ${c.getOrNull(2)}. condition ${c.getOrNull(3)} (${c.getOrNull(4)})", style = FamigoType.CardTitle)
                Text(
                    "Done ${c.getOrNull(12)}/8 · Later ${c.getOrNull(13)} · Hints ${c.getOrNull(16)} · Extra task ${c.getOrNull(25)} · Recall ${c.getOrNull(26)}/4\n" +
                        "Time to My Day ${c.getOrNull(9)} s · Free time ${c.getOrNull(17)} s",
                    style = FamigoType.SmallMuted,
                )
            }
        }
        if (app.log.conditionRows.isNotEmpty()) SecondaryButton("Delete all saved data") { confirmClear = true }
    }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Delete all saved data?") },
            text = { Text("This removes every saved session from this phone. Export the CSV first if you still need it. This cannot be undone.") },
            confirmButton = { TextButton({ app.log.clear(); confirmClear = false }) { Text("Delete") } },
            dismissButton = { TextButton({ confirmClear = false }) { Text("Cancel") } },
        )
    }
}

/** Long-press menu on the "name · child" label while a session runs. */
@Composable
fun ResearcherMenu(app: AppState, onDismiss: () -> Unit) {
    val s = app.experiment ?: return onDismiss()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Researcher · ${s.participant}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Condition ${s.current.condition.name} (${s.current.condition.label}) · ${s.current.set.label} · ${s.index + 1} of 2")
                TextButton({ s.current.record.helpRequests++; onDismiss() }) { Text("+1 help request (now ${s.current.record.helpRequests})") }
                TextButton({ app.nextDay(); onDismiss() }) { Text("Skip to next day") }
                TextButton({ app.abortExperiment(); onDismiss() }) { Text("Abort session (nothing saved)") }
            }
        },
        confirmButton = { TextButton(onDismiss) { Text("Close") } },
    )
}

@Composable
fun HandToChildScreen(app: AppState) {
    val s = app.experiment ?: return
    FamigoScreen {
        Overline("Researcher · condition ${s.current.condition.name} · ${s.current.set.label}", FamigoColors.Muted)
        TitleBlock("Hand the phone to ${app.childName}", if (s.current.condition == Condition.A) "The plan you made together is ready." else "The week's tasks are ready.")
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Portrait(Res.drawable.melina_portrait, FamigoColors.Peach)
            Text("→", style = FamigoType.Title)
            Portrait(Res.drawable.nefeli_portrait, FamigoColors.Lavender)
        }
        InfoCard(color = FamigoColors.Yellow) {
            Text("Say to the child:", style = FamigoType.Overline)
            Text("\"This is your week in Famigo. Each day, look at your tasks and decide: Done or Later. There are no wrong answers.\"", style = FamigoType.Body)
        }
        PrimaryButton("Start the week") { app.beginChildWeek() }
    }
}

/** Condition B: tasks arrive already assigned. */
@Composable
fun NewTasksScreen(app: AppState) = FamigoScreen(perspective = "${app.childName} · child") {
    TitleBlock("🔔 You have 4 new tasks", "Your parent added tasks for you this week.")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        app.schedule.flatten().distinct().forEach { id -> ResponsibilityCard(app.task(id), "Assigned to you") }
    }
    PrimaryButton("OK") { app.startWeek() }
}

@Composable
fun WeekDoneScreen(app: AppState) = FamigoScreen(perspective = "${app.childName} · child") {
    CheerScene()
    TitleBlock("That was your week, ${app.childName}!", "Thank you for trying Famigo.")
    InfoCard(color = FamigoColors.GreenLight) {
        ProgressSummary("My week · ${app.doneInWeek()} of ${app.weekTotal} completed", app.doneInWeek() / app.weekTotal.toFloat())
        Text("Every step counts, and so does asking for help.", style = FamigoType.SmallMuted)
    }
    InfoCard(color = FamigoColors.Yellow) {
        Text("Free time!", style = FamigoType.CardTitle)
        Text("For 2 minutes you can look at anything you like in the app. Or tap \"I'm done\" whenever you want.", style = FamigoType.Body)
    }
    PrimaryButton("Start free time") { app.startFreeTime() }
}

/** Banner shown on top of every screen during the 2-minute free exploration. */
@Composable
fun FreeTimeBanner(app: AppState) {
    var left by remember { mutableIntStateOf(FREE_TIME_SECONDS) }
    LaunchedEffect(Unit) {
        while (left > 0) { delay(1000); left-- }
        app.endFreeTime()
    }
    Row(
        Modifier.fillMaxWidth().background(FamigoColors.Yellow).padding(horizontal = 24.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Free time · ${left / 60}:${(left % 60).toString().padStart(2, '0')}", style = FamigoType.CardTitle, modifier = Modifier.weight(1f))
        Text(
            "I'm done", style = FamigoType.Link,
            modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(FamigoColors.White).clickable { app.endFreeTime() }.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

private val RatingItems = listOf(
    "I enjoyed planning my tasks this way.",
    "I felt that my opinion counted.",
    "These feel like my own tasks.",
    "I want to do these tasks.",
    "Using the app was easy.",
)
private val Faces = listOf("😞" to "Not at all", "😕" to "A little", "😐" to "Somewhat", "🙂" to "A lot", "😄" to "Very much")

@Composable
fun RatingsScreen(app: AppState) {
    val ratings = remember { mutableStateListOf(0, 0, 0, 0, 0) }
    FamigoScreen(perspective = "${app.childName} · child") {
        TitleBlock("How was it?", "Tap the face that fits best. There are no wrong answers.")
        RatingItems.forEachIndexed { i, q ->
            InfoCard {
                Text("${i + 1}. $q", style = FamigoType.CardTitle)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Faces.forEachIndexed { f, (face, label) ->
                        val sel = ratings[i] == f + 1
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                                .background(if (sel) FamigoColors.GreenLight else FamigoColors.Background)
                                .border(if (sel) 2.dp else 1.dp, if (sel) FamigoColors.Green else FamigoColors.Border, RoundedCornerShape(14.dp))
                                .clickable { ratings[i] = f + 1 }.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(face, fontSize = 26.sp)
                            Text(label, style = FamigoType.Caption.copy(fontSize = 9.sp), textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
        PrimaryButton("Next", enabled = ratings.all { it > 0 }) {
            app.experiment?.current?.record?.ratings = ratings.toIntArray()
            app.reset(Screen.ExtraTask)
        }
    }
}

@Composable
fun ExtraTaskScreen(app: AppState) {
    val s = app.experiment ?: return
    FamigoScreen(perspective = "${app.childName} · child") {
        TitleBlock("One more question", "Would you also like to help with one extra task this week?")
        InfoCard(color = FamigoColors.Peach) {
            Overline("Extra task · optional")
            Text(ExperimentTasks.extraTask(s.current.set), style = FamigoType.Headline)
        }
        // Both answers look identical so the design does not nudge the child towards "yes".
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SecondaryButton("Yes, I'd help", Modifier.weight(1f)) { s.current.record.extraTask = true; app.reset(Screen.ResearcherNotes) }
            SecondaryButton("No, thanks", Modifier.weight(1f)) { s.current.record.extraTask = false; app.reset(Screen.ResearcherNotes) }
        }
        Text("Both answers are completely okay.", style = FamigoType.SmallMuted)
    }
}

@Composable
fun ResearcherNotesScreen(app: AppState) {
    val s = app.experiment ?: return
    val r = s.current.record
    var recall by remember { mutableIntStateOf(0) }
    var help by remember { mutableIntStateOf(r.helpRequests) }
    var notes by remember { mutableStateOf("") }
    FamigoScreen {
        Overline("Researcher · ${s.participant} · condition ${s.current.condition.name}", FamigoColors.Muted)
        TitleBlock("Please give the phone back", "Researcher only.")
        InfoCard(color = FamigoColors.Yellow) {
            Text("1. Do the 4-minute distraction task (spot-the-difference).", style = FamigoType.Small)
            Text("2. Ask: \"Which tasks do you have this week?\" (no app, no paper).", style = FamigoType.Small)
            Text("3. Count the tasks recalled correctly.", style = FamigoType.Small)
        }
        Text("Correct answers: " + r.chosen.joinToString(" · ") { id -> app.tasks.firstOrNull { it.id == id }?.title ?: id }, style = FamigoType.SmallMuted)
        Counter("Tasks recalled (0–4)", recall, 4) { recall = it }
        Counter("Help requests", help, 99) { help = it }
        LabeledField("Observation notes", notes) { notes = it }
        InfoCard {
            Text("Recorded automatically", style = FamigoType.Overline)
            Text(
                "Done ${r.done}/8 · Later ${r.later} · Hints ${r.hintsOpened}\nTime to My Day ${r.secondsToMyDay?.let(::oneDecimal) ?: "–"} s · Wrong turns ${r.wrongTurns}\n" +
                    "Free time ${oneDecimal(r.freeSeconds)} s · Extra task ${if (r.extraTask == true) "yes" else "no"}" +
                    if (s.current.condition == Condition.A) " · Child suggestions ${r.suggestions}" else "",
                style = FamigoType.SmallMuted,
            )
        }
        PrimaryButton(if (s.index == 0) "Save · start second condition" else "Save · final questions") {
            r.recall = recall; r.helpRequests = help; r.notes = notes
            app.finishCondition()
        }
    }
}

@Composable
fun FinalQuestionsScreen(app: AppState) {
    val s = app.experiment ?: return
    val opts = listOf("First way", "Second way", "Both the same", "Neither")
    var pref by remember { mutableIntStateOf(-1) }
    var motivated by remember { mutableIntStateOf(-1) }
    var why by remember { mutableStateOf("") }
    var fun_ by remember { mutableStateOf("") }
    FamigoScreen {
        Overline("Final questions · ${s.participant}", FamigoColors.Muted)
        TitleBlock("Which way did you like more?", "First way = ${s.plans[0].condition.label} · Second way = ${s.plans[1].condition.label}")
        Choice(opts.take(2), pref.coerceAtMost(1).takeIf { pref in 0..1 } ?: -1) { pref = it }
        Choice(opts.drop(2), if (pref >= 2) pref - 2 else -1) { pref = it + 2 }
        Text("Which way made you want to do your tasks more?", style = FamigoType.CardTitle)
        Choice(opts.take(2), if (motivated in 0..1) motivated else -1) { motivated = it }
        Choice(opts.drop(2), if (motivated >= 2) motivated - 2 else -1) { motivated = it + 2 }
        LabeledField("Why? (child's words)", why) { why = it }
        LabeledField("What would make tasks at home more fun?", fun_) { fun_ = it }
        PrimaryButton("Save and finish", enabled = pref >= 0 && motivated >= 0) {
            fun answer(i: Int) = when (i) {
                0 -> "first:${s.plans[0].condition.name}"; 1 -> "second:${s.plans[1].condition.name}"; 2 -> "both"; else -> "neither"
            }
            app.finishSession(FinalAnswers(answer(pref), answer(motivated), why, fun_))
        }
    }
}
